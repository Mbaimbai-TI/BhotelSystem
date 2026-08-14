/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.bhotel.model;

/**
 *
 * @author DeepinRyzen
 */
public class Maintenance {
      private String maintId;
    private String type;
    private String description;
    private String reportedDate;
    private String staffAssigned;
    private int roomNo;
    private String status;

    public Maintenance() {}

    public Maintenance(String maintId, String type, String description, String reportedDate,
                        String staffAssigned, int roomNo, String status) {
        this.maintId = maintId;
        this.type = type;
        this.description = description;
        this.reportedDate = reportedDate;
        this.staffAssigned = staffAssigned;
        this.roomNo = roomNo;
        this.status = status;
    }

    public String getMaintId() { return maintId; }
    public void setMaintId(String maintId) { this.maintId = maintId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getReportedDate() { return reportedDate; }
    public void setReportedDate(String reportedDate) { this.reportedDate = reportedDate; }

    public String getStaffAssigned() { return staffAssigned; }
    public void setStaffAssigned(String staffAssigned) { this.staffAssigned = staffAssigned; }

    public int getRoomNo() { return roomNo; }
    public void setRoomNo(int roomNo) { this.roomNo = roomNo; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
}
