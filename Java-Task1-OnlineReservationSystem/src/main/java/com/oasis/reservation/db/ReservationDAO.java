package com.oasis.reservation.db;

import com.oasis.reservation.model.Reservation;

import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ReservationDAO {
    private static final SecureRandom RANDOM = new SecureRandom();

    public Reservation createReservation(String passengerName, int trainNumber, String trainName,
                                         String classType, String journeyDate, String sourceStation,
                                         String destinationStation, String bookedBy) throws SQLException {
        String pnr = generateUniquePnr();
        String sql = """
                INSERT INTO reservations
                    (pnr, passenger_name, train_number, train_name, class_type,
                     journey_date, source_station, destination_station, booked_by)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pnr);
            ps.setString(2, passengerName.trim());
            ps.setInt(3, trainNumber);
            ps.setString(4, trainName.trim());
            ps.setString(5, classType.trim());
            ps.setString(6, journeyDate.trim());
            ps.setString(7, sourceStation.trim());
            ps.setString(8, destinationStation.trim());
            ps.setString(9, bookedBy.trim());
            ps.executeUpdate();
        }
        return findByPnr(pnr).orElseThrow(() ->
                new SQLException("Reservation saved but could not be reloaded for PNR " + pnr));
    }

    public Optional<Reservation> findByPnr(String pnr) throws SQLException {
        String sql = """
                SELECT pnr, passenger_name, train_number, train_name, class_type,
                       journey_date, source_station, destination_station, booked_by, booked_at
                FROM reservations
                WHERE UPPER(pnr) = UPPER(?)
                """;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pnr.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public List<Reservation> findByUser(String username) throws SQLException {
        String sql = """
                SELECT pnr, passenger_name, train_number, train_name, class_type,
                       journey_date, source_station, destination_station, booked_by, booked_at
                FROM reservations
                WHERE LOWER(booked_by) = LOWER(?)
                ORDER BY booked_at DESC
                """;
        return queryList(sql, username.trim());
    }

    public List<Reservation> findAll() throws SQLException {
        String sql = """
                SELECT pnr, passenger_name, train_number, train_name, class_type,
                       journey_date, source_station, destination_station, booked_by, booked_at
                FROM reservations
                ORDER BY booked_at DESC
                """;
        return queryList(sql, null);
    }

    public boolean deleteByPnr(String pnr) throws SQLException {
        String sql = "DELETE FROM reservations WHERE UPPER(pnr) = UPPER(?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pnr.trim());
            return ps.executeUpdate() > 0;
        }
    }

    private String generateUniquePnr() throws SQLException {
        for (int attempt = 0; attempt < 20; attempt++) {
            int number = 1000000 + RANDOM.nextInt(9000000);
            String candidate = "PNR" + number;
            if (findByPnr(candidate).isEmpty()) {
                return candidate;
            }
        }
        throw new SQLException("Unable to generate a unique PNR number.");
    }

    private List<Reservation> queryList(String sql, String param) throws SQLException {
        List<Reservation> results = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (param != null) {
                ps.setString(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
        }
        return results;
    }

    private Reservation mapRow(ResultSet rs) throws SQLException {
        return new Reservation(
                rs.getString("pnr"),
                rs.getString("passenger_name"),
                rs.getInt("train_number"),
                rs.getString("train_name"),
                rs.getString("class_type"),
                rs.getString("journey_date"),
                rs.getString("source_station"),
                rs.getString("destination_station"),
                rs.getString("booked_by"),
                rs.getString("booked_at")
        );
    }
}
