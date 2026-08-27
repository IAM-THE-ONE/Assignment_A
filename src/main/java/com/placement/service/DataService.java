package com.placement.service;

import com.placement.model.*;
import com.placement.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional
public class DataService {

    private final StudentRepository studentRepo;
    private final CompanyRepository companyRepo;
    private final RoomRepository roomRepo;
    private final InterviewRepository interviewRepo;

    private static final String[] BRANCHES = {"CSE", "IT", "ECE", "EEE", "ME", "CE"};
    private static final String[] COMPANY_NAMES = {
        "TCS", "Infosys", "Wipro", "HCL", "Tech Mahindra", "Cognizant",
        "Amazon", "Microsoft", "Google", "Flipkart", "Byju's", "Zoho",
        "Accenture", "Capgemini", "Mindtree", "L&T Tech", "Mphasis",
        "Hexaware", "Birla Soft", "Persistent"
    };
    private static final String[] FIRST_NAMES = {
        "Aarav", "Vivaan", "Aditya", "Arjun", "Sai", "Rohan", "Vihaan",
        "Krishna", "Diya", "Ananya", "Priya", "Neha", "Ishita", "Kavya",
        "Rahul", "Karan", "Nikhil", "Amit", "Sanjay", "Deepak",
        "Pooja", "Shreya", "Tanvi", "Riya", "Manish", "Suresh",
        "Raj", "Pankaj", "Gaurav", "Sachin"
    };

    public DataService(StudentRepository studentRepo, CompanyRepository companyRepo,
                       RoomRepository roomRepo, InterviewRepository interviewRepo) {
        this.studentRepo = studentRepo;
        this.companyRepo = companyRepo;
        this.roomRepo = roomRepo;
        this.interviewRepo = interviewRepo;
    }

    public void generateData(int numStudents, int numCompanies, int numRooms) {
        Random rand = new Random(42);

        List<Student> students = new ArrayList<>();
        for (int i = 1; i <= numStudents; i++) {
            String branch = BRANCHES[rand.nextInt(BRANCHES.length)];
            double cgpa = 5.0 + rand.nextDouble() * 5.0;
            cgpa = Math.round(cgpa * 10) / 10.0;
            String name = FIRST_NAMES[rand.nextInt(FIRST_NAMES.length)] + " " + (char)('A' + rand.nextInt(26));
            students.add(new Student(name, "ROLL" + String.format("%03d", i), cgpa, branch));
        }
        studentRepo.saveAll(students);

        List<Company> companies = new ArrayList<>();
        for (int i = 0; i < numCompanies && i < COMPANY_NAMES.length; i++) {
            double reqCgpa = 6.0 + rand.nextDouble() * 2.0;
            reqCgpa = Math.round(reqCgpa * 10) / 10.0;
            int panels = 2 + rand.nextInt(3);
            List<String> branches = new ArrayList<>();
            int numBranches = 2 + rand.nextInt(3);
            String[] shuffled = BRANCHES.clone();
            Collections.shuffle(Arrays.asList(shuffled), rand);
            for (int j = 0; j < numBranches; j++) {
                branches.add(shuffled[j]);
            }
            int priorityTier = 1 + (i % 4);
            int[] durations = {30, 45, 60};
            int duration = durations[rand.nextInt(durations.length)];
            companies.add(new Company(COMPANY_NAMES[i], reqCgpa, panels, branches, priorityTier, duration));
        }
        companyRepo.saveAll(companies);

        List<Room> rooms = new ArrayList<>();
        for (int i = 1; i <= numRooms; i++) {
            rooms.add(new Room("Room-" + i, 5 + rand.nextInt(10)));
        }
        roomRepo.saveAll(rooms);
    }

    public void clearAll() {
        interviewRepo.deleteAll();
        studentRepo.deleteAll();
        companyRepo.deleteAll();
        roomRepo.deleteAll();
    }

    public Map<String, Object> getDataSummary() {
        Map<String, Object> summary = new HashMap<>();
        summary.put("students", studentRepo.count());
        summary.put("companies", companyRepo.count());
        summary.put("rooms", roomRepo.count());
        summary.put("interviews", interviewRepo.count());
        return summary;
    }

    public List<Company> getCompanies() { return companyRepo.findAll(); }
    public List<Student> getStudents() { return studentRepo.findAll(); }
    public List<Room> getRooms() { return roomRepo.findAll(); }
}
