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

    public boolean addAnimal(UserSession session, Animal animal) throws SQLException {
        return addAnimalRecord(session, animal);
    }

    public boolean addAnimalRecord(UserSession session, Animal animal) throws SQLException {
        if (animal == null || animal.getAnimalTypeId() <= 0) {
            throw new IllegalArgumentException("A valid animal type is required.");
        }
        if (animal.getName() == null || animal.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Animal name is required.");
        }
        if (animal.getName().trim().length() > 100) {
            throw new IllegalArgumentException("Animal name must not exceed 100 characters.");
        }
        if (animal.getDateArrived() == null) {
            throw new IllegalArgumentException("Arrival date is required.");
        }
        if (animal.getDetails() != null && animal.getDetails().trim().length() > 45) {
            throw new IllegalArgumentException("Animal details must not exceed 45 characters.");
        }

        String sql = "INSERT INTO animals (type_id, name, arrival_date, status, details) "
                + "VALUES (?, ?, ?, 'alive', ?)";
        Connection connection = DbConnection.getConnectionQuietly();
        if (connection == null) {
            throw new SQLException("Database connection unavailable.");
        }

        try (Connection conn = connection) {
            conn.setAutoCommit(false);
            try {
                AuthorizationService.require(conn, session, AuthorizationService.Permission.REGISTER_ANIMAL);
                try (PreparedStatement statement = conn.prepareStatement(sql)) {
                    statement.setInt(1, animal.getAnimalTypeId());
                    statement.setString(2, animal.getName().trim());
                    statement.setDate(3, new Date(animal.getDateArrived().getTime()));
                    if (animal.getDetails() == null || animal.getDetails().trim().isEmpty()) {
                        statement.setNull(4, Types.VARCHAR);
                    } else {
                        statement.setString(4, animal.getDetails().trim());
                    }
                    boolean inserted = statement.executeUpdate() == 1;
                    if (inserted) {
                        conn.commit();
                    } else {
                        conn.rollback();
                    }
                    return inserted;
                }
            } catch (SQLException | RuntimeException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackFailure) {
                    e.addSuppressed(rollbackFailure);
                }
                throw e;
            }
        }
    }

    public boolean addAnimalWithType(UserSession session, String typeName, String name,
            Date arrivalDate, String details) throws SQLException {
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
            AuthorizationService.require(conn, session, AuthorizationService.Permission.REGISTER_ANIMAL);
            AuthorizationService.require(conn, session, AuthorizationService.Permission.EDIT_ANIMAL);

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

    public Animal getAnimalByIdOrThrow(int id) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("A valid animal ID is required.");
        }
        String sql = "SELECT a.id, a.type_id, t.type_name, a.name, a.arrival_date, "
                + "a.created_at, a.details, a.status "
                + "FROM animals a LEFT JOIN animal_types t ON a.type_id = t.id WHERE a.id = ?";
        Connection connection = DbConnection.getConnectionQuietly();
        if (connection == null) {
            throw new SQLException("Database connection unavailable.");
        }
        try (Connection conn = connection;
             PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    return null;
                }
                Animal animal = mapRow(rows);
                animal.setCreatedAt(rows.getTimestamp("created_at"));
                return animal;
            }
        }
    }

    public boolean recordDeath(UserSession session, int animalId, Date deathDate, String cause) throws SQLException {
        Connection conn = DbConnection.getConnection();
        if (conn == null) {
            throw new SQLException("Unable to connect to database.");
        }

        try {
            conn.setAutoCommit(false);
            AuthorizationService.require(
                    conn, session, AuthorizationService.Permission.RECORD_LIFECYCLE_EVENT);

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

    public boolean recordTransfer(UserSession session, int animalId, Date transferDate,
            String destination, String reason) throws SQLException {
        Connection conn = DbConnection.getConnection();
        if (conn == null) {
            throw new SQLException("Unable to connect to database.");
        }

        try {
            conn.setAutoCommit(false);
            AuthorizationService.require(
                    conn, session, AuthorizationService.Permission.RECORD_LIFECYCLE_EVENT);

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

    public boolean updateAnimal(UserSession session, int animalId, int typeId, String name,
            java.util.Date arrivalDate, String details) throws SQLException {
        return updateAnimalRecord(session, animalId, typeId, name, arrivalDate, details);
    }

    public boolean updateAnimalRecord(UserSession session, int animalId, int typeId, String name,
            java.util.Date arrivalDate, String details) throws SQLException {
        if (animalId <= 0) {
            throw new IllegalArgumentException("A valid animal ID is required.");
        }
        if (typeId <= 0) {
            throw new IllegalArgumentException("A valid animal type is required.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Animal name is required.");
        }
        if (name.trim().length() > 100) {
            throw new IllegalArgumentException("Animal name must not exceed 100 characters.");
        }
        if (arrivalDate == null) {
            throw new IllegalArgumentException("Arrival date is required.");
        }
        if (details != null && details.trim().length() > 45) {
            throw new IllegalArgumentException("Animal details must not exceed 45 characters.");
        }

        String sql = "UPDATE animals SET type_id = ?, name = ?, arrival_date = ?, details = ? WHERE id = ?";
        Connection connection = DbConnection.getConnectionQuietly();
        if (connection == null) {
            throw new SQLException("Database connection unavailable.");
        }
        try (Connection conn = connection) {
            conn.setAutoCommit(false);
            try {
                AuthorizationService.require(conn, session, AuthorizationService.Permission.EDIT_ANIMAL);
                try (PreparedStatement statement = conn.prepareStatement(sql)) {
                    statement.setInt(1, typeId);
                    statement.setString(2, name.trim());
                    statement.setDate(3, new Date(arrivalDate.getTime()));
                    if (details == null || details.trim().isEmpty()) {
                        statement.setNull(4, Types.VARCHAR);
                    } else {
                        statement.setString(4, details.trim());
                    }
                    statement.setInt(5, animalId);
                    int updated = statement.executeUpdate();
                    if (updated > 0) {
                        conn.commit();
                        return true;
                    }
                }

                try (PreparedStatement statement = conn.prepareStatement(
                        "SELECT id FROM animals WHERE id = ?")) {
                    statement.setInt(1, animalId);
                    try (ResultSet rows = statement.executeQuery()) {
                        boolean exists = rows.next();
                        conn.commit();
                        return exists;
                    }
                }
            } catch (SQLException | RuntimeException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackFailure) {
                    e.addSuppressed(rollbackFailure);
                }
                throw e;
            }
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
