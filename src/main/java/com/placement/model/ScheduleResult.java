package com.placement.model;

import java.util.ArrayList;
import java.util.List;

public class ScheduleResult {
    private List<Interview> scheduled = new ArrayList<>();
    private List<String> unscheduled = new ArrayList<>();
    private int totalStudents;
    private int totalCompanies;
    private int totalRooms;

    public List<Interview> getScheduled() { return scheduled; }
    public void setScheduled(List<Interview> scheduled) { this.scheduled = scheduled; }
    public List<String> getUnscheduled() { return unscheduled; }
    public void setUnscheduled(List<String> unscheduled) { this.unscheduled = unscheduled; }
    public int getTotalStudents() { return totalStudents; }
    public void setTotalStudents(int totalStudents) { this.totalStudents = totalStudents; }
    public int getTotalCompanies() { return totalCompanies; }
    public void setTotalCompanies(int totalCompanies) { this.totalCompanies = totalCompanies; }
    public int getTotalRooms() { return totalRooms; }
    public void setTotalRooms(int totalRooms) { this.totalRooms = totalRooms; }
}
