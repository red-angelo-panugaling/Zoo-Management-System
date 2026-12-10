package zams_model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserProfileDAO {
    private static final int NAME_LENGTH = 50;
    private static final int CONTACT_LENGTH = 20;
    private static final int EMAIL_LENGTH = 100;
    private static final int EMPLOYMENT_LENGTH = 100;

    public UserProfile getOwnProfile(UserSession session) throws SQLException {
        if (session == null || !session.isActive()) {
            throw new SQLException("An active authenticated session is required.");
        }
        try (Connection connection = DbConnection.getConnection()) {
            if (connection == null) {
                throw new SQLException("Database connection is unavailable.");
            }
            AuthorizationService.require(connection, session,
                    AuthorizationService.Permission.VIEW_OWN_PROFILE);
            return getProfileByUserId(connection, session.getUserId());
        }
    }

    public List<UserProfile> listProfiles(UserSession actor) throws SQLException {
        try (Connection connection = DbConnection.getConnection()) {
            if (connection == null) {
                throw new SQLException("Database connection is unavailable.");
            }
            AuthorizationService.require(connection, actor,
                    AuthorizationService.Permission.MANAGE_PROFILES);
            String sql = "SELECT u.id AS user_id, u.username, u.role, u.account_status, u.active_status, u.created_at, "
                    + "p.id, p.first_name, p.middle_name, p.last_name, p.contact_number, p.email, "
                    + "p.position, p.department, p.created_at AS profile_created_at, p.updated_at, "
                    + "u.status_changed_at, reviewer.username AS status_changed_by_username "
                    + "FROM users u LEFT JOIN user_profiles p ON p.user_id = u.id "
                    + "LEFT JOIN users reviewer ON reviewer.id = u.status_changed_by "
                    + "ORDER BY u.id";
            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet rows = statement.executeQuery()) {
                List<UserProfile> profiles = new ArrayList<>();
                while (rows.next()) {
                    profiles.add(mapProfile(rows));
                }
                return profiles;
            }
        }
    }

    public UserProfile getProfile(UserSession actor, int userId) throws SQLException {
        if (userId <= 0) {
            throw new IllegalArgumentException("A valid account must be selected.");
        }
        try (Connection connection = DbConnection.getConnection()) {
            if (connection == null) {
                throw new SQLException("Database connection is unavailable.");
            }
            AuthorizationService.require(connection, actor,
                    AuthorizationService.Permission.MANAGE_PROFILES);
            return getProfileByUserId(connection, userId);
        }
    }

    public void saveProfile(UserSession actor, int userId, UserProfile profile)
            throws SQLException {
        if (actor == null || !actor.isActive() || profile == null) {
            throw new SQLException("An active authenticated session is required.");
        }
        if (userId <= 0) {
            throw new IllegalArgumentException("A valid account must be selected.");
        }
        validateProfile(profile);

        try (Connection connection = DbConnection.getConnection()) {
            if (connection == null) {
                throw new SQLException("Database connection is unavailable.");
            }
            connection.setAutoCommit(false);
            try {
                AuthorizationService.require(connection, actor,
                        AuthorizationService.Permission.MANAGE_PROFILES);
                String sql = "INSERT INTO user_profiles "
                        + "(user_id, first_name, middle_name, last_name, contact_number, email, position, department) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?) "
                        + "ON DUPLICATE KEY UPDATE "
                        + "first_name = VALUES(first_name), middle_name = VALUES(middle_name), "
                        + "last_name = VALUES(last_name), contact_number = VALUES(contact_number), "
                        + "email = VALUES(email), position = VALUES(position), department = VALUES(department)";
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setInt(1, userId);
                    statement.setString(2, nullable(profile.getFirstName()));
                    statement.setString(3, nullable(profile.getMiddleName()));
                    statement.setString(4, nullable(profile.getLastName()));
                    statement.setString(5, nullable(profile.getContactNumber()));
                    statement.setString(6, nullable(profile.getEmail()));
                    statement.setString(7, nullable(profile.getPosition()));
                    statement.setString(8, nullable(profile.getDepartment()));
                    statement.executeUpdate();
                }
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE users SET firstname = ?, middlename = ?, lastname = ?, "
                        + "mobilenumber = ?, email = ? WHERE id = ?")) {
                    statement.setString(1, nullable(profile.getFirstName()));
                    statement.setString(2, nullable(profile.getMiddleName()));
                    statement.setString(3, nullable(profile.getLastName()));
                    statement.setString(4, nullable(profile.getContactNumber()));
                    statement.setString(5, nullable(profile.getEmail()));
                    statement.setInt(6, userId);
                    statement.executeUpdate();
                }
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                rollback(connection, e);
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public void saveOwnPersonalProfile(UserSession session, UserProfile profile)
            throws SQLException {
        if (session == null || !session.isActive() || profile == null) {
            throw new SQLException("An active authenticated session is required.");
        }
        UserProfile allowed = new UserProfile();
        allowed.setFirstName(profile.getFirstName());
        allowed.setMiddleName(profile.getMiddleName());
        allowed.setLastName(profile.getLastName());
        allowed.setContactNumber(profile.getContactNumber());
        allowed.setEmail(profile.getEmail());
        validateSelfProfile(allowed);

        try (Connection connection = DbConnection.getConnection()) {
            if (connection == null) {
                throw new SQLException("Database connection is unavailable.");
            }
            connection.setAutoCommit(false);
            try {
                AuthorizationService.require(connection, session,
                        AuthorizationService.Permission.VIEW_OWN_PROFILE);
                String sql = "INSERT INTO user_profiles "
                        + "(user_id, first_name, middle_name, last_name, contact_number, email) "
                        + "VALUES (?, ?, ?, ?, ?, ?) "
                        + "ON DUPLICATE KEY UPDATE "
                        + "first_name = VALUES(first_name), middle_name = VALUES(middle_name), "
                        + "last_name = VALUES(last_name), contact_number = VALUES(contact_number), "
                        + "email = VALUES(email)";
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setInt(1, session.getUserId());
                    statement.setString(2, nullable(allowed.getFirstName()));
                    statement.setString(3, nullable(allowed.getMiddleName()));
                    statement.setString(4, nullable(allowed.getLastName()));
                    statement.setString(5, nullable(allowed.getContactNumber()));
                    statement.setString(6, nullable(allowed.getEmail()));
                    statement.executeUpdate();
                }
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE users SET firstname = ?, middlename = ?, lastname = ?, "
                        + "mobilenumber = ?, email = ? WHERE id = ?")) {
                    statement.setString(1, nullable(allowed.getFirstName()));
                    statement.setString(2, nullable(allowed.getMiddleName()));
                    statement.setString(3, nullable(allowed.getLastName()));
                    statement.setString(4, nullable(allowed.getContactNumber()));
                    statement.setString(5, nullable(allowed.getEmail()));
                    statement.setInt(6, session.getUserId());
                    statement.executeUpdate();
                }
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                rollback(connection, e);
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    private UserProfile getProfileByUserId(Connection connection, int userId)
            throws SQLException {
        String sql = "SELECT u.id AS user_id, u.username, u.role, u.account_status, u.active_status, u.created_at, "
                + "p.id, p.first_name, p.middle_name, p.last_name, p.contact_number, p.email, "
                + "p.position, p.department, p.created_at AS profile_created_at, p.updated_at, "
                + "u.status_changed_at, reviewer.username AS status_changed_by_username "
                + "FROM users u LEFT JOIN user_profiles p ON p.user_id = u.id "
                + "LEFT JOIN users reviewer ON reviewer.id = u.status_changed_by "
                + "WHERE u.id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    return null;
                }
                return mapProfile(rows);
            }
        }
    }

    private UserProfile mapProfile(ResultSet rows) throws SQLException {
        UserProfile profile = new UserProfile();
        profile.setUserId(rows.getInt("user_id"));
        profile.setUsername(rows.getString("username"));
        profile.setRole(AccountRole.fromDatabaseValue(rows.getString("role")));
        profile.setAccountStatus(AccountStatus.fromDatabaseValue(
                rows.getString("account_status")));
        profile.setActiveStatus(rows.getInt("active_status"));
        profile.setStatusChangedAt(rows.getTimestamp("status_changed_at"));
        profile.setStatusChangedByUsername(rows.getString("status_changed_by_username"));
        profile.setAccountCreatedAt(rows.getTimestamp("created_at"));
        profile.setId(rows.getInt("id"));
        profile.setFirstName(rows.getString("first_name"));
        profile.setMiddleName(rows.getString("middle_name"));
        profile.setLastName(rows.getString("last_name"));
        profile.setContactNumber(rows.getString("contact_number"));
        profile.setEmail(rows.getString("email"));
        profile.setPosition(rows.getString("position"));
        profile.setDepartment(rows.getString("department"));
        profile.setCreatedAt(rows.getTimestamp("profile_created_at"));
        profile.setUpdatedAt(rows.getTimestamp("updated_at"));
        return profile;
    }

    private void validateProfile(UserProfile profile) {
        validateLength("First name", profile.getFirstName(), NAME_LENGTH, false);
        validateLength("Middle name", profile.getMiddleName(), NAME_LENGTH, true);
        validateLength("Last name", profile.getLastName(), NAME_LENGTH, false);
        validateLength("Contact number", profile.getContactNumber(), CONTACT_LENGTH, true);
        validateLength("Email", profile.getEmail(), EMAIL_LENGTH, true);
        validateLength("Position", profile.getPosition(), EMPLOYMENT_LENGTH, true);
        validateLength("Department", profile.getDepartment(), EMPLOYMENT_LENGTH, true);
        validateEmailAndContact(profile);
    }

    private void validateSelfProfile(UserProfile profile) {
        validateLength("First name", profile.getFirstName(), NAME_LENGTH, false);
        validateLength("Middle name", profile.getMiddleName(), NAME_LENGTH, true);
        validateLength("Last name", profile.getLastName(), NAME_LENGTH, false);
        validateLength("Contact number", profile.getContactNumber(), CONTACT_LENGTH, true);
        validateLength("Email", profile.getEmail(), EMAIL_LENGTH, true);
        validateEmailAndContact(profile);
    }

    private void validateEmailAndContact(UserProfile profile) {
        String email = trim(profile.getEmail());
        if (!email.isEmpty()
                && !email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }
        String contact = trim(profile.getContactNumber());
        if (!contact.isEmpty()
                && !contact.matches("^[0-9+()\\- ]{7,20}$")) {
            throw new IllegalArgumentException("Enter a valid contact number.");
        }
    }

    private void validateLength(String label, String value, int maxLength,
            boolean optional) {
        String trimmed = trim(value);
        if (!optional && trimmed.isEmpty()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        if (trimmed.length() > maxLength) {
            throw new IllegalArgumentException(label + " must be "
                    + maxLength + " characters or fewer.");
        }
    }

    private void rollback(Connection connection, Exception failure) {
        try {
            connection.rollback();
        } catch (SQLException rollbackFailure) {
            failure.addSuppressed(rollbackFailure);
        }
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private static String nullable(String value) {
        String trimmed = trim(value);
        return trimmed.isEmpty() ? null : trimmed;
    }
}
