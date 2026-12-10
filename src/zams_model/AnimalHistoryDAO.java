package zams_model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AnimalHistoryDAO {

    public List<AnimalHistory> getDiedAnimals() {
        List<AnimalHistory> history = new ArrayList<>();
        String sql = "SELECT d.id, d.animal_id, t.type_name, a.name, a.arrival_date, d.death_date, d.cause " +
                     "FROM animal_died d " +
                     "JOIN animals a ON d.animal_id = a.id " +
                     "JOIN animal_types t ON a.type_id = t.id " +
                     "ORDER BY d.death_date DESC, d.id DESC";

        try (Connection conn = DbConnection.getConnection()) {
            if (conn == null) {
                return history;
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sql);
                 ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    AnimalHistory record = new AnimalHistory();
                    record.setId(rs.getInt("id"));
                    record.setAnimalId(rs.getInt("animal_id"));
                    record.setAnimalType(rs.getString("type_name"));
                    record.setAnimalName(rs.getString("name"));
                    record.setArriveDate(rs.getDate("arrival_date"));
                    record.setActionType("died");
                    record.setDate(rs.getDate("death_date"));
                    record.setReason(rs.getString("cause"));
                    history.add(record);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading death history: " + e.getMessage());
        }
        return history;
    }

    public List<AnimalHistory> getTransferredAnimals() {
        List<AnimalHistory> history = new ArrayList<>();
        String sql = "SELECT tr.id, tr.animal_id, t.type_name, a.name, a.arrival_date, tr.transfer_date, tr.destination, tr.reason " +
                     "FROM animal_transferred tr " +
                     "JOIN animals a ON tr.animal_id = a.id " +
                     "JOIN animal_types t ON a.type_id = t.id " +
                     "ORDER BY tr.transfer_date DESC, tr.id DESC";

        try (Connection conn = DbConnection.getConnection()) {
            if (conn == null) {
                return history;
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sql);
                 ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    AnimalHistory record = new AnimalHistory();
                    record.setId(rs.getInt("id"));
                    record.setAnimalId(rs.getInt("animal_id"));
                    record.setAnimalType(rs.getString("type_name"));
                    record.setAnimalName(rs.getString("name"));
                    record.setArriveDate(rs.getDate("arrival_date"));
                    record.setActionType("transferred");
                    record.setDate(rs.getDate("transfer_date"));
                    record.setPlace(rs.getString("destination"));
                    record.setReason(rs.getString("reason"));
                    history.add(record);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading transfer history: " + e.getMessage());
        }
        return history;
    }

    public List<AnimalHistory> getHistoryForAnimalIdOrThrow(int animalId) throws SQLException {
        if (animalId <= 0) {
            throw new IllegalArgumentException("A valid animal ID is required.");
        }

        String sql = "SELECT d.id AS record_id, d.animal_id, 'Death' AS event_type, "
                + "d.death_date AS event_date, NULL AS destination, d.cause AS reason, "
                + "d.notes AS notes "
                + "FROM animal_died d WHERE d.animal_id = ? "
                + "UNION ALL "
                + "SELECT tr.id AS record_id, tr.animal_id, 'Transfer' AS event_type, "
                + "tr.transfer_date AS event_date, tr.destination, tr.reason, NULL AS notes "
                + "FROM animal_transferred tr WHERE tr.animal_id = ? "
                + "ORDER BY event_date DESC, record_id DESC";

        Connection connection = DbConnection.getConnectionQuietly();
        if (connection == null) {
            throw new SQLException("Database connection unavailable.");
        }

        List<AnimalHistory> records = new ArrayList<>();
        try (Connection conn = connection;
             PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setInt(1, animalId);
            statement.setInt(2, animalId);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    AnimalHistory record = new AnimalHistory();
                    record.setId(rows.getInt("record_id"));
                    record.setAnimalId(rows.getInt("animal_id"));
                    record.setActionType(rows.getString("event_type"));
                    record.setDate(rows.getDate("event_date"));
                    record.setPlace(rows.getString("destination"));
                    record.setReason(rows.getString("reason"));
                    record.setNotes(rows.getString("notes"));
                    records.add(record);
                }
            }
        }
        return records;
    }

}
