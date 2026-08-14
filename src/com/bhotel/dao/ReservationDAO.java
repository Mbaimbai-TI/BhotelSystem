/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.bhotel.dao;

/**
 *
 * @author DeepinRyzen
 */
import com.bhotel.model.Reservation;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReservationDAO {

    public boolean addReservation(Reservation r) {
        String sql = "INSERT INTO reservations (guest_id, room_id, check_in_date, check_out_date, num_guests, status, total_amount) " +
                     "VALUES (?, (SELECT room_id FROM rooms WHERE room_number = ?), ?, ?, 1, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, r.getGuestId());
            ps.setString(2, String.valueOf(r.getRoomNo()));
            ps.setDate(3, Date.valueOf(r.getCheckIn()));
            ps.setDate(4, Date.valueOf(r.getCheckOut()));
            ps.setString(5, r.getStatus());
            ps.setDouble(6, r.getTotalAmount());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean updateReservation(int resId, int roomNo, String checkIn, String checkOut, double totalAmount) {
    String sql = "UPDATE reservations SET room_id = (SELECT room_id FROM rooms WHERE room_number = ?), " +
                 "check_in_date = ?, check_out_date = ?, total_amount = ? WHERE reservation_id = ?";
             try (Connection conn = DBConnection.getConnection();
                        PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setString(1, String.valueOf(roomNo));
                        ps.setDate(2, Date.valueOf(checkIn));
                        ps.setDate(3, Date.valueOf(checkOut));
                        ps.setDouble(4, totalAmount);
                        ps.setInt(5, resId);
                        return ps.executeUpdate() > 0;
            } catch (SQLException e) {
                         e.printStackTrace();
                 return false;
         }
    }

    public List<Reservation> getAllReservations() {
        List<Reservation> list = new ArrayList<>();
        String sql = "SELECT res.reservation_id, res.guest_id, g.first_name, g.last_name, " +
                     "rm.room_number, rt.type_name, res.check_in_date, res.check_out_date, " +
                     "res.status, res.total_amount " +
                     "FROM reservations res " +
                     "JOIN guests g ON res.guest_id = g.guest_id " +
                     "JOIN rooms rm ON res.room_id = rm.room_id " +
                     "JOIN room_types rt ON rm.room_type_id = rt.room_type_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String guestName = rs.getString("first_name") + " " + rs.getString("last_name");
                long nights = java.time.temporal.ChronoUnit.DAYS.between(
                        rs.getDate("check_in_date").toLocalDate(),
                        rs.getDate("check_out_date").toLocalDate());
                list.add(new Reservation(
                    rs.getInt("reservation_id"), rs.getInt("guest_id"), guestName,
                    Integer.parseInt(rs.getString("room_number")), rs.getString("type_name"),
                    rs.getDate("check_in_date").toString(), rs.getDate("check_out_date").toString(),
                    (int) nights, rs.getDouble("total_amount"), rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Reservation> searchReservation(String keyword) {
        List<Reservation> results = new ArrayList<>();
        String sql = "SELECT res.reservation_id, res.guest_id, g.first_name, g.last_name, " +
                     "rm.room_number, rt.type_name, res.check_in_date, res.check_out_date, " +
                     "res.status, res.total_amount " +
                     "FROM reservations res " +
                     "JOIN guests g ON res.guest_id = g.guest_id " +
                     "JOIN rooms rm ON res.room_id = rm.room_id " +
                     "JOIN room_types rt ON rm.room_type_id = rt.room_type_id " +
                     "WHERE g.first_name = ? OR g.last_name = ? OR rm.room_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, keyword);
            ps.setString(2, keyword);
            ps.setString(3, keyword);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String guestName = rs.getString("first_name") + " " + rs.getString("last_name");
                long nights = java.time.temporal.ChronoUnit.DAYS.between(
                        rs.getDate("check_in_date").toLocalDate(),
                        rs.getDate("check_out_date").toLocalDate());
                results.add(new Reservation(
                    rs.getInt("reservation_id"), rs.getInt("guest_id"), guestName,
                    Integer.parseInt(rs.getString("room_number")), rs.getString("type_name"),
                    rs.getDate("check_in_date").toString(), rs.getDate("check_out_date").toString(),
                    (int) nights, rs.getDouble("total_amount"), rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return results;
    }

    public boolean hasOverlap(int roomNo, String checkIn, String checkOut) {
        String sql = "SELECT COUNT(*) FROM reservations res " +
                     "JOIN rooms rm ON res.room_id = rm.room_id " +
                     "WHERE rm.room_number = ? AND res.status <> 'Cancelled' " +
                     "AND ? < res.check_out_date AND ? > res.check_in_date";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, String.valueOf(roomNo));
            ps.setDate(2, Date.valueOf(checkIn));
            ps.setDate(3, Date.valueOf(checkOut));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    public boolean hasOverlapExcluding(int resId, int roomNo, String checkIn, String checkOut) {
        String sql = "SELECT COUNT(*) FROM reservations res " +
                     "JOIN rooms rm ON res.room_id = rm.room_id " +
                     "WHERE rm.room_number = ? AND res.reservation_id <> ? " +
                     "AND res.status <> 'Cancelled' " +
                     "AND ? < res.check_out_date AND ? > res.check_in_date";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, String.valueOf(roomNo));
            ps.setInt(2, resId);
            ps.setDate(3, Date.valueOf(checkIn));
            ps.setDate(4, Date.valueOf(checkOut));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean isRoomUnderMaintenance(int roomNo) {
        String sql = "SELECT status FROM rooms WHERE room_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, String.valueOf(roomNo));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return "Maintenance".equalsIgnoreCase(rs.getString("status"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean cancelReservation(int resId) {
        String sql = "UPDATE reservations SET status = 'Cancelled' WHERE reservation_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, resId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
