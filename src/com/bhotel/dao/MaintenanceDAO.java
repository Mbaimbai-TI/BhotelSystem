/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.bhotel.dao;

/**
 *
 * @author DeepinRyzen
 */
import com.bhotel.model.Maintenance;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MaintenanceDAO {

    public boolean addMaintenance(Maintenance m) {
        String maintId = "MNT" + System.currentTimeMillis() % 100000;
        String sql = "INSERT INTO maintenance (maint_id, room_id, maint_type, description, reported_date, staff_assigned, status) " +
                     "VALUES (?, (SELECT room_id FROM rooms WHERE room_number = ?), ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maintId);
            ps.setString(2, String.valueOf(m.getRoomNo()));
            ps.setString(3, m.getType());
            ps.setString(4, m.getDescription());
            ps.setDate(5, Date.valueOf(m.getReportedDate()));
            ps.setString(6, m.getStaffAssigned());
            ps.setString(7, m.getStatus());
            ps.executeUpdate();
            m.setMaintId(maintId);
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Maintenance> getAllMaintenance() {
        List<Maintenance> list = new ArrayList<>();
        String sql = "SELECT mt.maint_id, mt.maint_type, mt.description, mt.reported_date, " +
                     "mt.staff_assigned, rm.room_number, mt.status " +
                     "FROM maintenance mt JOIN rooms rm ON mt.room_id = rm.room_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Maintenance(
                    rs.getString("maint_id"), rs.getString("maint_type"), rs.getString("description"),
                    rs.getDate("reported_date").toString(), rs.getString("staff_assigned"),
                    Integer.parseInt(rs.getString("room_number")), rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

public Maintenance searchMaintenance(String keyword) {
    String sql = "SELECT mt.maint_id, mt.maint_type, mt.description, mt.reported_date, " +
                 "mt.staff_assigned, rm.room_number, mt.status " +
                 "FROM maintenance mt JOIN rooms rm ON mt.room_id = rm.room_id " +
                 "WHERE mt.maint_id LIKE ? OR rm.room_number LIKE ? OR mt.staff_assigned LIKE ? OR mt.maint_type LIKE ?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        String like = "%" + keyword + "%";
        ps.setString(1, like);
        ps.setString(2, like);
        ps.setString(3, like);
        ps.setString(4, like);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            return new Maintenance(rs.getString("maint_id"), rs.getString("maint_type"), rs.getString("description"),
                    rs.getDate("reported_date").toString(), rs.getString("staff_assigned"),
                    Integer.parseInt(rs.getString("room_number")), rs.getString("status"));
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return null;
}

    public boolean updateMaintenance(Maintenance m) {
        String sql = "UPDATE maintenance SET maint_type = ?, description = ?, reported_date = ?, " +
                     "staff_assigned = ?, room_id = (SELECT room_id FROM rooms WHERE room_number = ?), status = ? " +
                     "WHERE maint_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getType());
            ps.setString(2, m.getDescription());
            ps.setDate(3, Date.valueOf(m.getReportedDate()));
            ps.setString(4, m.getStaffAssigned());
            ps.setString(5, String.valueOf(m.getRoomNo()));
            ps.setString(6, m.getStatus());
            ps.setString(7, m.getMaintId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteMaintenance(String maintId) {
        String sql = "DELETE FROM maintenance WHERE maint_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maintId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}