package com.placement;

import com.placement.model.*;
import com.placement.repository.*;
import com.placement.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class SchedulerServiceTest {

    @Autowired
    private DataService dataService;

    @Autowired
    private SchedulerService schedulerService;

    @Autowired
    private ReplanService replanService;

    @Autowired
    private CompanyRepository companyRepo;

    @Autowired
    private StudentRepository studentRepo;

    @Autowired
    private RoomRepository roomRepo;

    @BeforeEach
    public void setup() {
        dataService.clearAll();
        dataService.generateData(50, 10, 5);
    }

    @Test
    public void testScheduleGeneration() {
        ScheduleResult result = schedulerService.generateSchedule();
        assertNotNull(result);
        assertTrue(result.getScheduled().size() > 0);
    }

    @Test
    public void testReplanCompanyDelay() {
        schedulerService.generateSchedule();
        List<Company> companies = companyRepo.findAll();
        assertFalse(companies.isEmpty());
        Company c = companies.get(0);

        ReplanResult replanResult = replanService.replan("delay", c.getId());
        assertNotNull(replanResult);
        assertFalse(replanResult.getReasons().isEmpty());
    }

    @Test
    public void testReplanPanelDropout() {
        schedulerService.generateSchedule();
        List<Company> companies = companyRepo.findAll();
        Company c = companies.stream().filter(comp -> comp.getPanels() > 1).findFirst().orElse(companies.get(0));

        ReplanResult replanResult = replanService.replan("panel_dropout", c.getId());
        assertNotNull(replanResult);
        assertFalse(replanResult.getReasons().isEmpty());
    }

    @Test
    public void testReplanStudentWithdraw() {
        schedulerService.generateSchedule();
        List<Student> students = studentRepo.findAll();
        assertFalse(students.isEmpty());
        Student s = students.get(0);

        ReplanResult replanResult = replanService.replan("student_withdraw", s.getId());
        assertNotNull(replanResult);
        assertFalse(replanResult.getReasons().isEmpty());
    }

    @Test
    public void testReplanRoomUnavailable() {
        schedulerService.generateSchedule();
        List<Room> rooms = roomRepo.findAll();
        assertFalse(rooms.isEmpty());
        Room r = rooms.get(0);

        ReplanResult replanResult = replanService.replan("room_unavailable", r.getId());
        assertNotNull(replanResult);
        assertFalse(replanResult.getReasons().isEmpty());
    }
}
