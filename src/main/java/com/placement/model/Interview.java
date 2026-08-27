package com.placement.model;

import jakarta.persistence.*;

@Entity
@Table(name = "interviews")
public class Interview {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long studentId;
    private String studentName;
    private Long companyId;
    private String companyName;
    private Long roomId;
    private String roomName;
    private int panelNumber;
    private int timeSlot;
    @Column(name = "interview_day")
    private String day;
    private String status;

    public Interview() {}

    public Interview(Long studentId, String studentName, Long companyId, String companyName,
                     Long roomId, String roomName, int panelNumber, int timeSlot, String day) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.companyId = companyId;
        this.companyName = companyName;
        this.roomId = roomId;
        this.roomName = roomName;
        this.panelNumber = panelNumber;
        this.timeSlot = timeSlot;
        this.day = day;
        this.status = "SCHEDULED";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public Long getCompanyId() { return companyId; }
    public void setCompanyId(Long companyId) { this.companyId = companyId; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public Long getRoomId() { return roomId; }
    public void setRoomId(Long roomId) { this.roomId = roomId; }
    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }
    public int getPanelNumber() { return panelNumber; }
    public void setPanelNumber(int panelNumber) { this.panelNumber = panelNumber; }
    public int getTimeSlot() { return timeSlot; }
    public void setTimeSlot(int timeSlot) { this.timeSlot = timeSlot; }
    public String getDay() { return day; }
    public void setDay(String day) { this.day = day; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
