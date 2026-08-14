/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.bhotel.model;

/**
 *
 * @author DeepinRyzen
 */

public class Room {
    private int roomNo;
    private String roomName;
    private String roomType;
    private double price;
    private String status;
    private String description;

    public Room() {}

    public Room(int roomNo, String roomName, String roomType, double price, String status, String description) {
        this.roomNo = roomNo;
        this.roomName = roomName;
        this.roomType = roomType;
        this.price = price;
        this.status = status;
        this.description = description;
    }

    public int getRoomNo() { return roomNo; }
    public void setRoomNo(int roomNo) { this.roomNo = roomNo; }

    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }

    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}