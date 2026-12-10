package zams_model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AnimalTypeDAO {

    public List<AnimalType> getAllAnimalTypes() {
        try {
            return getAllAnimalTypesOrThrow();
        } catch (SQLException e) {
            System.err.println("Error loading animal types: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<AnimalType> getAllAnimalTypesOrThrow() throws SQLException {
        List<AnimalType> types = new ArrayList<>();
        String sql = "SELECT id, type_name FROM animal_types ORDER BY type_name";
        Connection connection = DbConnection.getConnectionQuietly();
        if (connection == null) {
            throw new SQLException("Database connection unavailable.");
        }
        try (Connection conn = connection;
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                AnimalType type = new AnimalType();
                type.setId(rs.getInt("id"));
                type.setTypeName(rs.getString("type_name"));
                types.add(type);
            }
        }
        return types;
    }

    public List<String> getAllTypeNames() {
        List<String> names = new ArrayList<>();
        for (AnimalType type : getAllAnimalTypes()) {
            names.add(type.getTypeName());
        }
        return names;
    }

    public int getAnimalTypeByName(String typeName) {
        String sql = "SELECT id FROM animal_types WHERE type_name = ?";

        try (Connection conn = DbConnection.getConnection()) {
            if (conn == null) {
                return -1;
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, typeName);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt("id");
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading animal type by name: " + e.getMessage());
        }
        return -1;
    }

    public AnimalType getAnimalTypeById(int id) {
        String sql = "SELECT id, type_name FROM animal_types WHERE id = ?";

        try (Connection conn = DbConnection.getConnection()) {
            if (conn == null) {
                return null;
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        AnimalType type = new AnimalType();
                        type.setId(rs.getInt("id"));
                        type.setTypeName(rs.getString("type_name"));
                        return type;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading animal type by ID: " + e.getMessage());
        }
        return null;
    }
}
