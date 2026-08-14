/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.bhotel.dao;

/**
 *
 * @author DeepinRyzen
 */

import com.bhotel.model.Room;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoomDAO {

    public boolean addRoom(Room r) {
        String sql = "INSERT INTO rooms (room_number, room_type_id, floor_number, status) " +
                     "VALUES (?, (SELECT room_type_id FROM room_types WHERE type_name = ?), ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, String.valueOf(r.getRoomNo()));
            ps.setString(2, r.getRoomType());
            ps.setInt(3, 1); // floor_number placeholder, see note below
            ps.setString(4, r.getStatus());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Room> getAllRooms() {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT r.room_id, r.room_number, rt.type_name, rt.base_price, r.status, rt.description " +
                     "FROM rooms r JOIN room_types rt ON r.room_type_id = rt.room_type_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rooms.add(new Room(
                    Integer.parseInt(rs.getString("room_number")),
                    rs.getString("type_name"),
                    rs.getString("type_name"),
                    rs.getDouble("base_price"),
                    rs.getString("status"),
                    rs.getString("description")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return rooms;
    }

    public Room searchRoom(String keyword) {
        String sql = "SELECT r.room_id, r.room_number, rt.type_name, rt.base_price, r.status, rt.description " +
                     "FROM rooms r JOIN room_types rt ON r.room_type_id = rt.room_type_id " +
                     "WHERE r.room_number = ? OR rt.type_name = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, keyword);
            ps.setString(2, keyword);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Room(
                    Integer.parseInt(rs.getString("room_number")),
                    rs.getString("type_name"),
                    rs.getString("type_name"),
                    rs.getDouble("base_price"),
                    rs.getString("status"),
                    rs.getString("description")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

  public boolean updateRoom(Room r) {
        String sql = "UPDATE rooms SET " +
                     "room_type_id = (SELECT room_type_id FROM room_types WHERE type_name = ?), " +
                     "status = ? WHERE room_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, r.getRoomType());
            ps.setString(2, r.getStatus());
            ps.setString(3, String.valueOf(r.getRoomNo()));
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    } 

    public boolean deleteRoom(int roomNo) {
        String sql = "DELETE FROM rooms WHERE room_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, String.valueOf(roomNo));
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}