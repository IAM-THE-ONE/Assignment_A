package com.placement.controller;

import com.placement.model.*;
import com.placement.service.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class ApiController {

    private final DataService dataService;
    private final SchedulerService schedulerService;
    private final ReplanService replanService;

    public ApiController(DataService dataService, SchedulerService schedulerService, ReplanService replanService) {
        this.dataService = dataService;
        this.schedulerService = schedulerService;
        this.replanService = replanService;
    }

    @PostMapping("/generate")
    public ResponseEntity<Map<String, Object>> generateData(@RequestBody Map<String, Integer> params) {
        dataService.clearAll();
        int students = params.getOrDefault("students", 50);
        int companies = params.getOrDefault("companies", 10);
        int rooms = params.getOrDefault("rooms", 5);
        dataService.generateData(students, companies, rooms);
        return ResponseEntity.ok(dataService.getDataSummary());
    }

    @PostMapping("/schedule")
    public ResponseEntity<ScheduleResult> schedule() {
        return ResponseEntity.ok(schedulerService.generateSchedule());
    }

    @GetMapping("/interviews")
    public ResponseEntity<List<Interview>> getInterviews() {
        return ResponseEntity.ok(schedulerService.getAllInterviews());
    }

    @PostMapping("/replan")
    public ResponseEntity<ReplanResult> replan(@RequestBody Map<String, Object> params) {
        String type = (String) params.get("type");
        Object idObj = params.get("entityId");
        Long entityId = 1L;
        if (idObj instanceof Number) {
            entityId = ((Number) idObj).longValue();
        } else if (idObj != null) {
            entityId = Long.valueOf(idObj.toString().split("\\.")[0]);
        }
        return ResponseEntity.ok(replanService.replan(type, entityId));
    }

    @GetMapping("/metrics")
    public ResponseEntity<Map<String, Object>> getMetrics() {
        return ResponseEntity.ok(replanService.getMetrics());
    }

    @GetMapping("/data")
    public ResponseEntity<Map<String, Object>> getDataSummary() {
        return ResponseEntity.ok(dataService.getDataSummary());
    }

    @GetMapping("/entities")
    public ResponseEntity<Map<String, Object>> getEntities() {
        Map<String, Object> map = new HashMap<>();
        map.put("companies", dataService.getCompanies());
        map.put("students", dataService.getStudents());
        map.put("rooms", dataService.getRooms());
        return ResponseEntity.ok(map);
    }
}
