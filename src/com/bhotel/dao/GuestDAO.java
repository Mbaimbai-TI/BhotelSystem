/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.bhotel.dao;

/**
 *
 * @author DeepinRyzen
 */


import com.bhotel.model.Guest;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GuestDAO {

    public boolean addGuest(Guest g) {
        String[] parts = g.getFullName().trim().split(" ", 2);
        String firstName = parts[0];
        String lastName = parts.length > 1 ? parts[1] : "";
        String autoIdNumber = "ID" + System.currentTimeMillis(); // placeholder unique value

        String sql = "INSERT INTO guests (first_name, last_name, email, phone, id_number, address) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, firstName);
            ps.setString(2, lastName);
            ps.setString(3, g.getEmail());
            ps.setString(4, g.getPhone());
            ps.setString(5, autoIdNumber);
            ps.setString(6, g.getAddress());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Guest> getAllGuests() {
        List<Guest> guests = new ArrayList<>();
        String sql = "SELECT guest_id, first_name, last_name, email, phone, id_number, address FROM guests";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String fullName = rs.getString("first_name") + " " + rs.getString("last_name");
                guests.add(new Guest(
                    rs.getInt("guest_id"), fullName, rs.getString("email"),
                    rs.getString("phone"), rs.getString("id_number"), rs.getString("address")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return guests;
    }

  public Guest searchGuest(String keyword) {
    String sql = "SELECT guest_id, first_name, last_name, email, phone, id_number, address FROM guests " +
                 "WHERE first_name LIKE ? OR last_name LIKE ? OR email LIKE ? OR phone LIKE ? " +
                 "OR CONCAT(first_name, ' ', last_name) LIKE ?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        String like = "%" + keyword + "%";
        ps.setString(1, like);
        ps.setString(2, like);
        ps.setString(3, like);
        ps.setString(4, like);
        ps.setString(5, like);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            String fullName = rs.getString("first_name") + " " + rs.getString("last_name");
            return new Guest(rs.getInt("guest_id"), fullName, rs.getString("email"),
                              rs.getString("phone"), rs.getString("id_number"), rs.getString("address"));
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return null;
}

    public boolean updateGuest(Guest g) {
        String[] parts = g.getFullName().trim().split(" ", 2);
        String firstName = parts[0];
        String lastName = parts.length > 1 ? parts[1] : "";

        String sql = "UPDATE guests SET first_name = ?, last_name = ?, email = ?, phone = ?, address = ? WHERE guest_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, firstName);
            ps.setString(2, lastName);
            ps.setString(3, g.getEmail());
            ps.setString(4, g.getPhone());
            ps.setString(5, g.getAddress());
            ps.setInt(6, g.getGuestId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteGuest(int guestId) {
        String sql = "DELETE FROM guests WHERE guest_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, guestId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}