package zams_model;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class AnimalDAO {

    private Animal mapRow(ResultSet rs) throws SQLException {
        Animal animal = new Animal();
        animal.setId(rs.getInt("id"));
        animal.setAnimalTypeId(rs.getInt("type_id"));
        animal.setAnimalTypeName(rs.getString("type_name"));
        animal.setName(rs.getString("name"));
        animal.setDateArrived(rs.getDate("arrival_date"));
        animal.setDetails(rs.getString("details"));
        animal.setStatus(rs.getString("status"));
        return animal;
    }

    public boolean addAnimal(Animal animal) {
        String sql = "INSERT INTO animals (type_id, name, arrival_date, status, details) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DbConnection.getConnection()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, animal.getAnimalTypeId());
                pstmt.setString(2, animal.getName());
                pstmt.setDate(3, new Date(animal.getDateArrived().getTime()));
                pstmt.setString(4, animal.getStatus() != null ? animal.getStatus() : "alive");
                if (animal.getDetails() == null || animal.getDetails().trim().isEmpty()) {
                    pstmt.setNull(5, Types.VARCHAR);
                } else {
                    pstmt.setString(5, animal.getDetails().trim());
                }
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error adding animal: " + e.getMessage());
            return false;
        }
    }

    public boolean addAnimalWithType(String typeName, String name, Date arrivalDate, String details) throws SQLException {
        Connection conn = DbConnection.getConnection();
        if (conn == null) {
            throw new SQLException("Unable to connect to database.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new SQLException("Animal name is required.");
        }
        if (name.trim().length() > 100) {
            throw new SQLException("Animal name must not exceed 100 characters.");
        }
        if (arrivalDate == null) {
            throw new SQLException("Arrival date is required.");
        }
        if (details != null && details.trim().length() > 45) {
            throw new SQLException("Animal details must not exceed 45 characters.");
        }

        try {
            conn.setAutoCommit(false);

            int typeId = getOrCreateTypeId(conn, typeName);
            String insertAnimalSql = "INSERT INTO animals (type_id, name, arrival_date, status, details) VALUES (?, ?, ?, 'alive', ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(insertAnimalSql)) {
                pstmt.setInt(1, typeId);
                pstmt.setString(2, name);
                pstmt.setDate(3, arrivalDate);
                if (details == null || details.trim().isEmpty()) {
                    pstmt.setNull(4, Types.VARCHAR);
                } else {
                    pstmt.setString(4, details.trim());
                }
                int rows = pstmt.executeUpdate();
                conn.commit();
                return rows > 0;
            }
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException rollbackEx) {
                System.err.println("Rollback error: " + rollbackEx.getMessage());
            }
            throw e;
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
            try {
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }

    private int getOrCreateTypeId(Connection conn, String typeName) throws SQLException {
        String normalizedTypeName = typeName == null ? "" : typeName.trim();
        if (normalizedTypeName.isEmpty()) {
            throw new SQLException("Animal type is required.");
        }
        if (normalizedTypeName.length() > 100) {
            throw new SQLException("Animal type must not exceed 100 characters.");
        }

        String selectSql = "SELECT id FROM animal_types WHERE LOWER(type_name) = LOWER(?) LIMIT 1";
        try (PreparedStatement pstmt = conn.prepareStatement(selectSql)) {
            pstmt.setString(1, normalizedTypeName);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }

        String insertSql = "INSERT INTO animal_types (type_name) VALUES (?)";
        try (PreparedStatement pstmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, normalizedTypeName);
            try {
                pstmt.executeUpdate();
                try (ResultSet keys = pstmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        return keys.getInt(1);
                    }
                }
            } catch (SQLException insertError) {
                if (insertError.getErrorCode() == 1062) {
                    try (PreparedStatement lookup = conn.prepareStatement(selectSql)) {
                        lookup.setString(1, normalizedTypeName);
                        try (ResultSet rs = lookup.executeQuery()) {
                            if (rs.next()) {
                                return rs.getInt("id");
                            }
                        }
                    }
                }
                throw insertError;
            }
        }
        throw new SQLException("Failed to obtain generated ID for animal type: " + normalizedTypeName);
    }

    public List<Animal> getAllAnimals() {
        List<Animal> animals = new ArrayList<>();
        String sql = "SELECT a.id, a.type_id, t.type_name, a.name, a.arrival_date, a.details, a.status " +
                     "FROM animals a " +
                     "JOIN animal_types t ON a.type_id = t.id " +
                     "WHERE a.status = 'alive' " +
                     "ORDER BY a.arrival_date DESC, a.id DESC";

        try (Connection conn = DbConnection.getConnection()) {
            if (conn == null) {
                return animals;
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sql);
                 ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    animals.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading animals: " + e.getMessage());
        }
        return animals;
    }

    public List<Animal> getAnimalsByTypeName(String typeName) {
        if (typeName == null || "All Animals".equals(typeName)) {
            return getAllAnimals();
        }
        List<Animal> animals = new ArrayList<>();
        String sql = "SELECT a.id, a.type_id, t.type_name, a.name, a.arrival_date, a.details, a.status " +
                     "FROM animals a " +
                     "JOIN animal_types t ON a.type_id = t.id " +
                     "WHERE t.type_name = ? AND a.status = 'alive' " +
                     "ORDER BY a.name";

        try (Connection conn = DbConnection.getConnection()) {
            if (conn == null) {
                return animals;
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, typeName);
                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        animals.add(mapRow(rs));
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error filtering animals by type name: " + e.getMessage());
        }
        return animals;
    }

    public List<Animal> getAnimalsByType(int typeId) {
        List<Animal> animals = new ArrayList<>();
        String sql = "SELECT a.id, a.type_id, t.type_name, a.name, a.arrival_date, a.details, a.status " +
                     "FROM animals a " +
                     "JOIN animal_types t ON a.type_id = t.id " +
                     "WHERE a.type_id = ? AND a.status = 'alive' " +
                     "ORDER BY a.name";

        try (Connection conn = DbConnection.getConnection()) {
            if (conn == null) {
                return animals;
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, typeId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        animals.add(mapRow(rs));
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading animals by type: " + e.getMessage());
        }
        return animals;
    }

    public Animal getAnimalById(int id) {
        String sql = "SELECT a.id, a.type_id, t.type_name, a.name, a.arrival_date, a.details, a.status " +
                     "FROM animals a " +
                     "JOIN animal_types t ON a.type_id = t.id " +
                     "WHERE a.id = ?";

        try (Connection conn = DbConnection.getConnection()) {
            if (conn == null) {
                return null;
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        return mapRow(rs);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching animal by ID: " + e.getMessage());
        }
        return null;
    }

    public boolean recordDeath(int animalId, Date deathDate, String cause) throws SQLException {
        Connection conn = DbConnection.getConnection();
        if (conn == null) {
            throw new SQLException("Unable to connect to database.");
        }

        try {
            conn.setAutoCommit(false);

            String updateSql = "UPDATE animals SET status = 'deceased' WHERE id = ? AND status = 'alive'";
            int updated;
            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                updateStmt.setInt(1, animalId);
                updated = updateStmt.executeUpdate();
            }
            if (updated == 0) {
                conn.rollback();
                return false;
            }

            String insertSql = "INSERT INTO animal_died (animal_id, death_date, cause) VALUES (?, ?, ?)";
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setInt(1, animalId);
                insertStmt.setDate(2, deathDate);
                insertStmt.setString(3, cause);
                insertStmt.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException rollbackEx) {
                System.err.println("Rollback error: " + rollbackEx.getMessage());
            }
            throw e;
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
            try {
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }

    public boolean recordTransfer(int animalId, Date transferDate, String destination, String reason) throws SQLException {
        Connection conn = DbConnection.getConnection();
        if (conn == null) {
            throw new SQLException("Unable to connect to database.");
        }

        try {
            conn.setAutoCommit(false);

            String updateSql = "UPDATE animals SET status = 'transferred' WHERE id = ? AND status = 'alive'";
            int updated;
            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                updateStmt.setInt(1, animalId);
                updated = updateStmt.executeUpdate();
            }
            if (updated == 0) {
                conn.rollback();
                return false;
            }

            String insertSql = "INSERT INTO animal_transferred (animal_id, transfer_date, destination, reason) VALUES (?, ?, ?, ?)";
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setInt(1, animalId);
                insertStmt.setDate(2, transferDate);
                insertStmt.setString(3, destination);
                insertStmt.setString(4, reason);
                insertStmt.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException rollbackEx) {
                System.err.println("Rollback error: " + rollbackEx.getMessage());
            }
            throw e;
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
            try {
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }

    public boolean updateAnimal(int animalId, int typeId, String name, java.util.Date arrivalDate, String details) {
        String sql = "UPDATE animals SET type_id = ?, name = ?, arrival_date = ?, details = ? WHERE id = ?";

        try (Connection conn = DbConnection.getConnection()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, typeId);
                pstmt.setString(2, name);
                pstmt.setDate(3, new java.sql.Date(arrivalDate.getTime()));
                if (details == null || details.trim().isEmpty()) {
                    pstmt.setNull(4, java.sql.Types.VARCHAR);
                } else {
                    pstmt.setString(4, details.trim());
                }
                pstmt.setInt(5, animalId);
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error updating animal: " + e.getMessage());
            return false;
        }
    }

    public int getTotalAnimals() {
        String sql = "SELECT COUNT(*) AS total FROM animals WHERE status = 'alive'";

        try (Connection conn = DbConnection.getConnection()) {
            if (conn == null) {
                return 0;
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sql);
                 ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting total animals: " + e.getMessage());
        }
        return 0;
    }

    public int getAnimalsCountByType(int typeId) {
        String sql = "SELECT COUNT(*) AS total FROM animals WHERE type_id = ? AND status = 'alive'";

        try (Connection conn = DbConnection.getConnection()) {
            if (conn == null) {
                return 0;
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, typeId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt("total");
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error counting animals by type: " + e.getMessage());
        }
        return 0;
    }
}
