package com.placement.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "companies")
public class Company {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private double requiredCgpa;
    private int panels;
    private int delayHours;
    private int priorityTier;
    private int interviewDurationMinutes;

    @ElementCollection(fetch = FetchType.EAGER)
    private List<String> eligibleBranches = new ArrayList<>();

    public Company() {}

    public Company(String name, double requiredCgpa, int panels, List<String> eligibleBranches) {
        this(name, requiredCgpa, panels, eligibleBranches, 1, 30);
    }

    public Company(String name, double requiredCgpa, int panels, List<String> eligibleBranches, int priorityTier, int interviewDurationMinutes) {
        this.name = name;
        this.requiredCgpa = requiredCgpa;
        this.panels = panels;
        this.eligibleBranches = eligibleBranches;
        this.delayHours = 0;
        this.priorityTier = priorityTier;
        this.interviewDurationMinutes = interviewDurationMinutes;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getRequiredCgpa() { return requiredCgpa; }
    public void setRequiredCgpa(double requiredCgpa) { this.requiredCgpa = requiredCgpa; }
    public int getPanels() { return panels; }
    public void setPanels(int panels) { this.panels = panels; }
    public List<String> getEligibleBranches() { return eligibleBranches; }
    public void setEligibleBranches(List<String> eligibleBranches) { this.eligibleBranches = eligibleBranches; }
    public int getDelayHours() { return delayHours; }
    public void setDelayHours(int delayHours) { this.delayHours = delayHours; }
    public int getPriorityTier() { return priorityTier; }
    public void setPriorityTier(int priorityTier) { this.priorityTier = priorityTier; }
    public int getInterviewDurationMinutes() { return interviewDurationMinutes; }
    public void setInterviewDurationMinutes(int interviewDurationMinutes) { this.interviewDurationMinutes = interviewDurationMinutes; }
}
