/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.bhotel.dao;

/**
 *
 * @author DeepinRyzen
 */
import java.sql.*;

public class DashboardDAO {

    public int getTotalRooms() {
        String sql = "SELECT COUNT(*) FROM rooms";
        return runCount(sql);
    }

    public int getAvailableRooms() {
        String sql = "SELECT COUNT(*) FROM rooms WHERE status = 'Available'";
        return runCount(sql);
    }

    public int getTotalReservations() {
        String sql = "SELECT COUNT(*) FROM reservations";
        return runCount(sql);
    }

    public double getTotalRevenue() {
        String sql = "SELECT COALESCE(SUM(total_amount), 0) FROM reservations WHERE status <> 'Cancelled'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private int runCount(String sql) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}