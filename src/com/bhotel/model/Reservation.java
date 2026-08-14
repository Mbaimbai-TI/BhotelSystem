/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.bhotel.model;

/**
 *
 * @author DeepinRyzen
 */


public class Reservation {
    private int resId;
    private int guestId;
    private String guestName;
    private int roomNo;
    private String roomType;
    private String checkIn;
    private String checkOut;
    private int nights;
    private double totalAmount;
    private String status;

    public Reservation() {}

    public Reservation(int resId, int guestId, String guestName, int roomNo, String roomType,
                        String checkIn, String checkOut, int nights, double totalAmount, String status) {
        this.resId = resId;
        this.guestId = guestId;
        this.guestName = guestName;
        this.roomNo = roomNo;
        this.roomType = roomType;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.nights = nights;
        this.totalAmount = totalAmount;
        this.status = status;
    }

    public int getResId() { return resId; }
    public void setResId(int resId) { this.resId = resId; }

    public int getGuestId() { return guestId; }
    public void setGuestId(int guestId) { this.guestId = guestId; }

    public String getGuestName() { return guestName; }
    public void setGuestName(String guestName) { this.guestName = guestName; }

    public int getRoomNo() { return roomNo; }
    public void setRoomNo(int roomNo) { this.roomNo = roomNo; }

    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }

    public String getCheckIn() { return checkIn; }
    public void setCheckIn(String checkIn) { this.checkIn = checkIn; }

    public String getCheckOut() { return checkOut; }
    public void setCheckOut(String checkOut) { this.checkOut = checkOut; }

    public int getNights() { return nights; }
    public void setNights(int nights) { this.nights = nights; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
