package com.placement.service;

import com.placement.model.*;
import com.placement.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional
public class SchedulerService {

    private final StudentRepository studentRepo;
    private final CompanyRepository companyRepo;
    private final RoomRepository roomRepo;
    private final InterviewRepository interviewRepo;

    private static final String[] DAYS = { "Day-1", "Day-2", "Day-3", "Day-4" };
    private static final int SLOTS_PER_DAY = 6;

    public SchedulerService(StudentRepository studentRepo, CompanyRepository companyRepo,
            RoomRepository roomRepo, InterviewRepository interviewRepo) {
        this.studentRepo = studentRepo;
        this.companyRepo = companyRepo;
        this.roomRepo = roomRepo;
        this.interviewRepo = interviewRepo;
    }

    public ScheduleResult generateSchedule() {
        interviewRepo.deleteAll();

        List<Student> students = studentRepo.findAll();
        List<Company> companies = companyRepo.findAll();
        companies.sort(Comparator.comparingInt(Company::getPriorityTier));
        List<Room> rooms = roomRepo.findAll();

        ScheduleResult result = new ScheduleResult();
        result.setTotalStudents(students.size());
        result.setTotalCompanies(companies.size());
        result.setTotalRooms(rooms.size());

        List<Interview> allInterviews = new ArrayList<>();

        for (Company company : companies) {
            List<Student> eligible = getEligibleStudents(students, company);
            for (Student student : eligible) {
                allInterviews.add(new Interview(
                        student.getId(), student.getName(),
                        company.getId(), company.getName(),
                        0L, "", 0, 0, ""));
            }
        }

        Set<String> studentTimeSlots = new HashSet<>();
        Map<String, Integer> roomSlotCount = new HashMap<>();
        Map<String, Integer> panelSlotCount = new HashMap<>();

        for (Interview interview : allInterviews) {
            boolean placed = false;
            Company company = findCompany(companies, interview.getCompanyId());

            for (String day : DAYS) {
                if (placed)
                    break;
                for (int slot = 0; slot < SLOTS_PER_DAY; slot++) {
                    if (placed)
                        break;
                    int adjustedSlot = slot + (company.getDelayHours());
                    if (adjustedSlot >= SLOTS_PER_DAY)
                        continue;

                    for (int panel = 1; panel <= company.getPanels(); panel++) {
                        if (placed)
                            break;
                        for (Room room : rooms) {
                            if (!room.isAvailable())
                                continue;

                            String studentKey = interview.getStudentId() + "-" + day + "-" + adjustedSlot;
                            String roomKey = room.getId() + "-" + day + "-" + adjustedSlot;
                            String panelKey = company.getId() + "-P" + panel + "-" + day + "-" + adjustedSlot;

                            if (!studentTimeSlots.contains(studentKey) &&
                                    roomSlotCount.getOrDefault(roomKey, 0) < room.getCapacity() &&
                                    !panelSlotCount.containsKey(panelKey)) {

                                interview.setRoomId(room.getId());
                                interview.setRoomName(room.getName());
                                interview.setPanelNumber(panel);
                                interview.setTimeSlot(adjustedSlot);
                                interview.setDay(day);
                                interview.setStatus("SCHEDULED");

                                studentTimeSlots.add(studentKey);
                                roomSlotCount.merge(roomKey, 1, Integer::sum);
                                panelSlotCount.put(panelKey, 1);

                                result.getScheduled().add(interview);
                                placed = true;
                            }
                        }
                    }
                }
            }

            if (!placed) {
                String reason = "Could not schedule " + interview.getStudentName() +
                        " at " + interview.getCompanyName() + " (Day-" + company.getPriorityTier()
                        + " Priority Tier) - Conflict on student time slot or room/panel capacity.";
                result.getUnscheduled().add(reason);
            }
        }

        interviewRepo.saveAll(result.getScheduled());
        return result;
    }

    private List<Student> getEligibleStudents(List<Student> students, Company company) {
        List<Student> eligible = new ArrayList<>();
        for (Student s : students) {
            if (s.getCgpa() >= company.getRequiredCgpa() &&
                    company.getEligibleBranches().contains(s.getBranch())) {
                eligible.add(s);
            }
        }
        return eligible;
    }

    private Company findCompany(List<Company> companies, Long id) {
        for (Company c : companies) {
            if (c.getId().equals(id))
                return c;
        }
        return null;
    }

    public List<Interview> getAllInterviews() {
        return interviewRepo.findAll();
    }
}
