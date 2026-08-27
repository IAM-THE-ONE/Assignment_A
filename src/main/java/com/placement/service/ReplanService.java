package com.placement.service;

import com.placement.model.*;
import com.placement.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional
public class ReplanService {

    private final StudentRepository studentRepo;
    private final CompanyRepository companyRepo;
    private final RoomRepository roomRepo;
    private final InterviewRepository interviewRepo;

    private static final String[] DAYS = { "Day-1", "Day-2", "Day-3", "Day-4" };
    private static final int SLOTS_PER_DAY = 6;

    public ReplanService(StudentRepository studentRepo, CompanyRepository companyRepo,
            RoomRepository roomRepo, InterviewRepository interviewRepo) {
        this.studentRepo = studentRepo;
        this.companyRepo = companyRepo;
        this.roomRepo = roomRepo;
        this.interviewRepo = interviewRepo;
    }

    public ReplanResult replan(String type, Long entityId) {
        ReplanResult result = new ReplanResult();
        List<Interview> current = interviewRepo.findAll();

        switch (type.toLowerCase()) {
            case "delay":
                result = handleDelay(entityId, current);
                break;
            case "panel_dropout":
                result = handlePanelDropout(entityId, current);
                break;
            case "student_withdraw":
                result = handleStudentWithdraw(entityId, current);
                break;
            case "room_unavailable":
                result = handleRoomUnavailable(entityId, current);
                break;
            default:
                result.getReasons().add("Unknown replan type: " + type);
        }

        return result;
    }

    private ReplanResult handleDelay(Long companyId, List<Interview> current) {
        ReplanResult result = new ReplanResult();
        Company company = companyRepo.findById(companyId).orElse(null);
        if (company == null) {
            result.getReasons().add("Company not found");
            return result;
        }

        company.setDelayHours(company.getDelayHours() + 2);
        companyRepo.save(company);

        List<Interview> affected = new ArrayList<>();
        List<Interview> unaffected = new ArrayList<>();

        for (Interview iv : current) {
            if (iv.getCompanyId().equals(companyId)) {
                affected.add(iv);
            } else {
                unaffected.add(iv);
            }
        }

        List<Room> rooms = roomRepo.findAll();

        Set<String> studentTimeSlots = new HashSet<>();
        Map<String, Integer> roomSlotCount = new HashMap<>();
        Map<String, Integer> panelSlotCount = new HashMap<>();

        for (Interview iv : unaffected) {
            if ("CANCELLED".equals(iv.getStatus()))
                continue;
            studentTimeSlots.add(iv.getStudentId() + "-" + iv.getDay() + "-" + iv.getTimeSlot());
            roomSlotCount.merge(iv.getRoomId() + "-" + iv.getDay() + "-" + iv.getTimeSlot(), 1, Integer::sum);
            panelSlotCount.put(
                    iv.getCompanyId() + "-P" + iv.getPanelNumber() + "-" + iv.getDay() + "-" + iv.getTimeSlot(), 1);
        }

        int moved = 0;
        int cancelled = 0;

        for (Interview iv : affected) {
            boolean placed = false;
            for (String day : DAYS) {
                if (placed)
                    break;
                for (int slot = company.getDelayHours(); slot < SLOTS_PER_DAY; slot++) {
                    if (placed)
                        break;
                    for (int panel = 1; panel <= company.getPanels(); panel++) {
                        if (placed)
                            break;
                        for (Room room : rooms) {
                            if (!room.isAvailable())
                                continue;

                            String studentKey = iv.getStudentId() + "-" + day + "-" + slot;
                            String roomKey = room.getId() + "-" + day + "-" + slot;
                            String panelKey = company.getId() + "-P" + panel + "-" + day + "-" + slot;

                            if (!studentTimeSlots.contains(studentKey) &&
                                    roomSlotCount.getOrDefault(roomKey, 0) < room.getCapacity() &&
                                    !panelSlotCount.containsKey(panelKey)) {

                                iv.setTimeSlot(slot);
                                iv.setDay(day);
                                iv.setPanelNumber(panel);
                                iv.setRoomId(room.getId());
                                iv.setRoomName(room.getName());
                                iv.setStatus("MOVED");

                                studentTimeSlots.add(studentKey);
                                roomSlotCount.merge(roomKey, 1, Integer::sum);
                                panelSlotCount.put(panelKey, 1);
                                moved++;
                                result.getMoved().add(iv.getStudentName() + " -> " + iv.getCompanyName() + " (" + day
                                        + " slot " + slot + ", " + room.getName() + ")");
                                placed = true;
                            }
                        }
                    }
                }
            }

            if (!placed) {
                iv.setStatus("CANCELLED");
                cancelled++;
                result.getCancelled()
                        .add(iv.getStudentName() + " - " + iv.getCompanyName() + " (No slot after 2h delay)");
            }
        }

        interviewRepo.saveAll(affected);

        for (Interview iv : unaffected) {
            result.getUnchanged().add(iv.getStudentName() + " - " + iv.getCompanyName());
        }

        result.getReasons().add(
                "Company " + company.getName() + " delayed by 2 hours (Total delay: " + company.getDelayHours() + "h)");
        result.getReasons().add("Moved: " + moved + ", Cancelled: " + cancelled + ", Unchanged: " + unaffected.size());
        return result;
    }

    private ReplanResult handlePanelDropout(Long companyId, List<Interview> current) {
        ReplanResult result = new ReplanResult();
        Company company = companyRepo.findById(companyId).orElse(null);
        if (company == null || company.getPanels() <= 1) {
            result.getReasons()
                    .add("Cannot reduce panels further for company " + (company != null ? company.getName() : ""));
            return result;
        }

        int droppedPanelNumber = company.getPanels();
        company.setPanels(company.getPanels() - 1);
        companyRepo.save(company);

        List<Interview> affected = new ArrayList<>();
        List<Interview> unaffected = new ArrayList<>();

        for (Interview iv : current) {
            if (iv.getCompanyId().equals(companyId) && iv.getPanelNumber() == droppedPanelNumber) {
                affected.add(iv);
            } else {
                unaffected.add(iv);
            }
        }

        List<Room> rooms = roomRepo.findAll();

        Set<String> studentTimeSlots = new HashSet<>();
        Map<String, Integer> roomSlotCount = new HashMap<>();
        Map<String, Integer> panelSlotCount = new HashMap<>();

        for (Interview iv : unaffected) {
            if ("CANCELLED".equals(iv.getStatus()))
                continue;
            studentTimeSlots.add(iv.getStudentId() + "-" + iv.getDay() + "-" + iv.getTimeSlot());
            roomSlotCount.merge(iv.getRoomId() + "-" + iv.getDay() + "-" + iv.getTimeSlot(), 1, Integer::sum);
            panelSlotCount.put(
                    iv.getCompanyId() + "-P" + iv.getPanelNumber() + "-" + iv.getDay() + "-" + iv.getTimeSlot(), 1);
        }

        int moved = 0;
        int cancelled = 0;

        for (Interview iv : affected) {
            boolean placed = false;
            for (String day : DAYS) {
                if (placed)
                    break;
                for (int slot = company.getDelayHours(); slot < SLOTS_PER_DAY; slot++) {
                    if (placed)
                        break;
                    for (int panel = 1; panel <= company.getPanels(); panel++) {
                        if (placed)
                            break;
                        for (Room room : rooms) {
                            if (!room.isAvailable())
                                continue;

                            String studentKey = iv.getStudentId() + "-" + day + "-" + slot;
                            String roomKey = room.getId() + "-" + day + "-" + slot;
                            String panelKey = company.getId() + "-P" + panel + "-" + day + "-" + slot;

                            if (!studentTimeSlots.contains(studentKey) &&
                                    roomSlotCount.getOrDefault(roomKey, 0) < room.getCapacity() &&
                                    !panelSlotCount.containsKey(panelKey)) {

                                iv.setTimeSlot(slot);
                                iv.setDay(day);
                                iv.setPanelNumber(panel);
                                iv.setRoomId(room.getId());
                                iv.setRoomName(room.getName());
                                iv.setStatus("MOVED");

                                studentTimeSlots.add(studentKey);
                                roomSlotCount.merge(roomKey, 1, Integer::sum);
                                panelSlotCount.put(panelKey, 1);
                                moved++;
                                result.getMoved().add(iv.getStudentName() + " -> " + iv.getCompanyName()
                                        + " (Reassigned to Panel " + panel + " at " + day + " slot " + slot + ")");
                                placed = true;
                            }
                        }
                    }
                }
            }

            if (!placed) {
                iv.setStatus("CANCELLED");
                cancelled++;
                result.getCancelled().add(iv.getStudentName() + " - " + iv.getCompanyName() + " (Panel "
                        + droppedPanelNumber + " dropped)");
            }
        }

        interviewRepo.saveAll(affected);

        for (Interview iv : unaffected) {
            result.getUnchanged().add(iv.getStudentName() + " - " + iv.getCompanyName());
        }

        result.getReasons().add("Company " + company.getName() + " panel " + droppedPanelNumber
                + " dropped (Panels remaining: " + company.getPanels() + ")");
        result.getReasons()
                .add("Re-assigned: " + moved + ", Cancelled: " + cancelled + ", Unchanged: " + unaffected.size());
        return result;
    }

    private ReplanResult handleStudentWithdraw(Long studentId, List<Interview> current) {
        ReplanResult result = new ReplanResult();
        Student student = studentRepo.findById(studentId).orElse(null);
        if (student == null) {
            result.getReasons().add("Student not found");
            return result;
        }

        List<Interview> affected = new ArrayList<>();
        List<Interview> unaffected = new ArrayList<>();

        for (Interview iv : current) {
            if (iv.getStudentId().equals(studentId)) {
                affected.add(iv);
                iv.setStatus("CANCELLED");
                result.getCancelled().add(student.getName() + " withdrew from " + iv.getCompanyName());
            } else {
                unaffected.add(iv);
            }
        }

        interviewRepo.saveAll(affected);

        for (Interview iv : unaffected) {
            result.getUnchanged().add(iv.getStudentName() + " - " + iv.getCompanyName());
        }

        result.getReasons().add("Student " + student.getName() + " withdrew after offer");
        result.getReasons().add("Cancelled: " + affected.size() + ", Unchanged: " + unaffected.size());
        return result;
    }

    private ReplanResult handleRoomUnavailable(Long roomId, List<Interview> current) {
        ReplanResult result = new ReplanResult();
        Room room = roomRepo.findById(roomId).orElse(null);
        if (room == null) {
            result.getReasons().add("Room not found");
            return result;
        }

        room.setAvailable(false);
        roomRepo.save(room);

        List<Room> availableRooms = roomRepo.findAll().stream()
                .filter(Room::isAvailable).toList();

        List<Interview> affected = new ArrayList<>();
        List<Interview> unaffected = new ArrayList<>();

        for (Interview iv : current) {
            if (iv.getRoomId().equals(roomId)) {
                affected.add(iv);
            } else {
                unaffected.add(iv);
            }
        }

        Set<String> studentTimeSlots = new HashSet<>();
        Map<String, Integer> roomSlotCount = new HashMap<>();
        Map<String, Integer> panelSlotCount = new HashMap<>();

        for (Interview iv : unaffected) {
            if ("CANCELLED".equals(iv.getStatus()))
                continue;
            studentTimeSlots.add(iv.getStudentId() + "-" + iv.getDay() + "-" + iv.getTimeSlot());
            roomSlotCount.merge(iv.getRoomId() + "-" + iv.getDay() + "-" + iv.getTimeSlot(), 1, Integer::sum);
            panelSlotCount.put(
                    iv.getCompanyId() + "-P" + iv.getPanelNumber() + "-" + iv.getDay() + "-" + iv.getTimeSlot(), 1);
        }

        int moved = 0;
        int cancelled = 0;

        for (Interview iv : affected) {
            boolean placed = false;
            // 1st Priority (Zero Time Churn): Keep same day & time slot, just change room!
            for (Room r : availableRooms) {
                if (placed)
                    break;
                String roomKey = r.getId() + "-" + iv.getDay() + "-" + iv.getTimeSlot();
                String studentKey = iv.getStudentId() + "-" + iv.getDay() + "-" + iv.getTimeSlot();
                String panelKey = iv.getCompanyId() + "-P" + iv.getPanelNumber() + "-" + iv.getDay() + "-"
                        + iv.getTimeSlot();

                if (!studentTimeSlots.contains(studentKey) &&
                        roomSlotCount.getOrDefault(roomKey, 0) < r.getCapacity() &&
                        !panelSlotCount.containsKey(panelKey)) {

                    iv.setRoomId(r.getId());
                    iv.setRoomName(r.getName());
                    iv.setStatus("MOVED");

                    studentTimeSlots.add(studentKey);
                    roomSlotCount.merge(roomKey, 1, Integer::sum);
                    panelSlotCount.put(panelKey, 1);
                    moved++;
                    result.getMoved().add(iv.getStudentName() + " -> " + iv.getCompanyName() + " (Moved to "
                            + r.getName() + " at " + iv.getDay() + " slot " + iv.getTimeSlot() + ")");
                    placed = true;
                }
            }

            // 2nd Priority: If same slot room unavailable, search other slots
            if (!placed) {
                Company company = companyRepo.findById(iv.getCompanyId()).orElse(null);
                int minSlot = company != null ? company.getDelayHours() : 0;
                for (String day : DAYS) {
                    if (placed)
                        break;
                    for (int slot = minSlot; slot < SLOTS_PER_DAY; slot++) {
                        if (placed)
                            break;
                        for (Room r : availableRooms) {
                            if (placed)
                                break;
                            String roomKey = r.getId() + "-" + day + "-" + slot;
                            String studentKey = iv.getStudentId() + "-" + day + "-" + slot;
                            String panelKey = iv.getCompanyId() + "-P" + iv.getPanelNumber() + "-" + day + "-" + slot;

                            if (!studentTimeSlots.contains(studentKey) &&
                                    roomSlotCount.getOrDefault(roomKey, 0) < r.getCapacity() &&
                                    !panelSlotCount.containsKey(panelKey)) {

                                iv.setRoomId(r.getId());
                                iv.setRoomName(r.getName());
                                iv.setDay(day);
                                iv.setTimeSlot(slot);
                                iv.setStatus("MOVED");

                                studentTimeSlots.add(studentKey);
                                roomSlotCount.merge(roomKey, 1, Integer::sum);
                                panelSlotCount.put(panelKey, 1);
                                moved++;
                                result.getMoved().add(iv.getStudentName() + " -> " + iv.getCompanyName() + " (Moved to "
                                        + r.getName() + " at " + day + " slot " + slot + ")");
                                placed = true;
                            }
                        }
                    }
                }
            }

            if (!placed) {
                iv.setStatus("CANCELLED");
                cancelled++;
                result.getCancelled().add(iv.getStudentName() + " - " + iv.getCompanyName() + " (Room unavailable)");
            }
        }

        interviewRepo.saveAll(affected);

        for (Interview iv : unaffected) {
            result.getUnchanged().add(iv.getStudentName() + " - " + iv.getCompanyName());
        }

        result.getReasons().add("Room " + room.getName() + " marked unavailable");
        result.getReasons().add("Moved: " + moved + ", Cancelled: " + cancelled + ", Unchanged: " + unaffected.size());
        return result;
    }

    public Map<String, Object> getMetrics() {
        List<Interview> interviews = interviewRepo.findAll();
        List<Room> rooms = roomRepo.findAll();
        Map<String, Object> metrics = new HashMap<>();

        long total = interviews.size();
        long scheduled = interviews.stream().filter(i -> "SCHEDULED".equals(i.getStatus())).count();
        long moved = interviews.stream().filter(i -> "MOVED".equals(i.getStatus())).count();
        long cancelled = interviews.stream().filter(i -> "CANCELLED".equals(i.getStatus())).count();

        metrics.put("total", total);
        metrics.put("scheduled", scheduled);
        metrics.put("moved", moved);
        metrics.put("cancelled", cancelled);

        Set<Long> uniqueStudents = new HashSet<>();
        for (Interview iv : interviews) {
            if (!"CANCELLED".equals(iv.getStatus())) {
                uniqueStudents.add(iv.getStudentId());
            }
        }
        metrics.put("uniqueStudents", uniqueStudents.size());

        long availableRooms = rooms.stream().filter(Room::isAvailable).count();
        Set<String> usedRoomSlots = new HashSet<>();
        for (Interview iv : interviews) {
            if (!"CANCELLED".equals(iv.getStatus()) && iv.getRoomId() != null && iv.getRoomId() > 0) {
                usedRoomSlots.add(iv.getRoomId() + "-" + iv.getDay() + "-" + iv.getTimeSlot());
            }
        }
        long maxPossibleRoomSlots = availableRooms * DAYS.length * SLOTS_PER_DAY;
        double roomUtilization = maxPossibleRoomSlots > 0 ? (double) usedRoomSlots.size() / maxPossibleRoomSlots * 100.0
                : 0.0;
        metrics.put("roomUtilizationPercent", Math.round(roomUtilization * 10.0) / 10.0);

        double completionPercent = total > 0 ? (double) (scheduled + moved) / total * 100.0 : 0.0;
        metrics.put("completionPercent", Math.round(completionPercent * 10.0) / 10.0);

        return metrics;
    }
}
