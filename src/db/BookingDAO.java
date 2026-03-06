package db;

import model.Booking;
import model.Taxi;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {
    private Connection conn;

    public BookingDAO() {
        this.conn = DBConnection.getConnection();
    }

    // Save a booking to DB after it's made
    public void saveBooking(Booking booking) {
        if (conn == null) {                          // ← ADD THIS CHECK
            System.out.println("DB not connected. Skipping save.");
            return;
        }
        String sql = "INSERT INTO booking (customer_id, pickup_point, drop_point, " +
                "booking_time, release_time, assigned_taxi_id, fare, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, booking.getCustomerId());
            stmt.setString(2, booking.getPickupPoint());
            stmt.setString(3, booking.getDropPoint());
            stmt.setInt(4, booking.getBookingTime());
            stmt.setInt(5, booking.getReleaseTime());

            if (booking.getAssignedTaxi() != null)
                stmt.setInt(6, booking.getAssignedTaxi().getId());
            else
                stmt.setNull(6, Types.INTEGER);

            stmt.setDouble(7, booking.getFare());
            stmt.setString(8, booking.getStatus());

            stmt.executeUpdate();
            System.out.println("Booking saved to database.");
        } catch (SQLException e) {
            System.out.println("Error saving booking: " + e.getMessage());
        }
    }

    // Save or update taxi state in DB
    public void saveTaxi(Taxi taxi) {
        if (conn == null) {                          // ← ADD THIS CHECK
            System.out.println("DB not connected. Skipping save.");
            return;
        }
        String sql = "INSERT INTO taxi (id, current_point, is_free, total_earnings) " +
                "VALUES (?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE current_point=?, is_free=?, total_earnings=?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, taxi.getId());
            stmt.setString(2, taxi.getCurrentPoint());
            stmt.setBoolean(3, taxi.isFree());
            stmt.setDouble(4, taxi.getTotalEarnings());
            // for ON DUPLICATE KEY UPDATE
            stmt.setString(5, taxi.getCurrentPoint());
            stmt.setBoolean(6, taxi.isFree());
            stmt.setDouble(7, taxi.getTotalEarnings());

            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error saving taxi: " + e.getMessage());
        }
    }

    // Fetch all bookings from DB
    public List<String> getAllBookings() {
        List<String> results = new ArrayList<>();
        String sql = "SELECT * FROM booking";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                results.add(String.format(
                        "Booking #%d | Customer-%d | %s -> %s | Time: %dhr | Taxi-%s | Fare: Rs.%.0f | %s",
                        rs.getInt("booking_id"),
                        rs.getInt("customer_id"),
                        rs.getString("pickup_point"),
                        rs.getString("drop_point"),
                        rs.getInt("booking_time"),
                        rs.getString("assigned_taxi_id"),
                        rs.getDouble("fare"),
                        rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error fetching bookings: " + e.getMessage());
        }
        return results;
    }
}