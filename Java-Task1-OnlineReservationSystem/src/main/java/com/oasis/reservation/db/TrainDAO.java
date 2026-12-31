package com.oasis.reservation.db;

import com.oasis.reservation.model.Train;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TrainDAO {

    public Optional<Train> findByNumber(int trainNumber) throws SQLException {
        String sql = "SELECT train_number, train_name, source_station, destination_station "
                + "FROM trains WHERE train_number = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, trainNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Train(
                            rs.getInt("train_number"),
                            rs.getString("train_name"),
                            rs.getString("source_station"),
                            rs.getString("destination_station")
                    ));
                }
            }
        }
        return Optional.empty();
    }

    public List<Train> findAll() throws SQLException {
        String sql = "SELECT train_number, train_name, source_station, destination_station "
                + "FROM trains ORDER BY train_number";
        List<Train> trains = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                trains.add(new Train(
                        rs.getInt("train_number"),
                        rs.getString("train_name"),
                        rs.getString("source_station"),
                        rs.getString("destination_station")
                ));
            }
        }
        return trains;
    }
}
