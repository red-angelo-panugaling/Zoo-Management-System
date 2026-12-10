package zams_model;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class UserDAO {
    private static final String USERNAME_PATTERN = "^[a-zA-Z0-9_]{3,20}$";
    private static final int MIN_PASSWORD_LENGTH = 6;

    public User authenticate(String username, String password) {
        char[] passwordChars = password == null ? null : password.toCharArray();
        try {
            LoginResult result = authenticateWithStatus(username, passwordChars);
            return result.getUser();
        } catch (SQLException e) {
            System.err.println("Error authenticating user: " + e.getMessage());
            return null;
        } finally {
            if (passwordChars != null) {
                Arrays.fill(passwordChars, '\0');
            }
        }
    }

    public User authenticateForLogin(String username, String password) throws SQLException {
        char[] passwordChars = password == null ? null : password.toCharArray();
        try {
            return authenticateWithStatus(username, passwordChars).getUser();
        } finally {
            if (passwordChars != null) {
                Arrays.fill(passwordChars, '\0');
            }
        }
    }

    public LoginResult authenticateWithStatus(String username, char[] password) throws SQLException {
        if (username == null || username.trim().isEmpty() || password == null) {
            return new LoginResult(LoginResult.Status.INVALID_CREDENTIALS, null);
        }
        try (Connection connection = openConnection()) {
            String sql = "SELECT id, firstname, lastname, middlename, mobilenumber, address, age, "
                    + "username, password, role, account_status, active_status FROM users WHERE username = ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, username.trim());
                try (ResultSet rows = statement.executeQuery()) {
                    if (!rows.next() || !PasswordUtil.verifyPassword(password, rows.getString("password"))) {
                        return new LoginResult(LoginResult.Status.INVALID_CREDENTIALS, null);
                    }

                    String storedHash = rows.getString("password");
                    User user = mapUser(rows);
                    if (PasswordUtil.needsRehash(storedHash)) {
                        upgradePasswordHash(connection, user.getId(), password);
                    }

                    if (user.getAccountStatus() == AccountStatus.PENDING) {
                        return new LoginResult(LoginResult.Status.PENDING_APPROVAL, null);
                    }
                    if (user.getAccountStatus() == AccountStatus.REJECTED) {
                        return new LoginResult(LoginResult.Status.REJECTED, null);
                    }
                    if (user.getAccountStatus() == AccountStatus.DISABLED) {
                        return new LoginResult(LoginResult.Status.DISABLED, null);
                    }
                    if (rows.getInt("active_status") != 1) {
                        return new LoginResult(LoginResult.Status.DISABLED, null);
                    }

                    user.setSession(new UserSession(user.getId(), user.getUsername(), user.getRole()));
                    return new LoginResult(LoginResult.Status.AUTHENTICATED, user);
                }
            }
        }
    }

    private User mapUser(ResultSet rows) throws SQLException {
        User user = new User();
        user.setId(rows.getInt("id"));
        user.setFirstName(rows.getString("firstname"));
        user.setLastName(rows.getString("lastname"));
        user.setMiddleName(rows.getString("middlename"));
        user.setMobileNumber(rows.getString("mobilenumber"));
        user.setAddress(rows.getString("address"));
        user.setAge(rows.getInt("age"));
        user.setUsername(rows.getString("username"));
        user.setRole(AccountRole.fromDatabaseValue(rows.getString("role")));
        user.setAccountStatus(AccountStatus.fromDatabaseValue(rows.getString("account_status")));
        return user;
    }

    private void upgradePasswordHash(Connection connection, int userId, char[] password) {
        String sql = "UPDATE users SET password = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, PasswordUtil.hashPassword(password));
            statement.setInt(2, userId);
            statement.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Warning: could not upgrade password hash: " + e.getMessage());
        }
    }

    public boolean usernameExists(String username) throws SQLException {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT id FROM users WHERE username = ?")) {
            statement.setString(1, username);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next();
            }
        }
    }

    public void registerStaff(String username, char[] password) throws SQLException {
        validateCredentials(username, password);
        String sql = "INSERT INTO users (username, password, role, account_status, active_status) "
                + "VALUES (?, ?, 'STAFF', 'PENDING', 0)";
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username.trim());
            statement.setString(2, PasswordUtil.hashPassword(password));
            statement.executeUpdate();
        }
    }

    public List<User> listUsers(UserSession actor) throws SQLException {
        List<User> users = new ArrayList<>();
        try (Connection connection = openConnection()) {
            AuthorizationService.require(connection, actor, AuthorizationService.Permission.MANAGE_USERS);
            String sql = "SELECT u.id, u.username, u.role, u.account_status, u.active_status, u.created_at, "
                    + "u.status_changed_at, reviewer.username AS status_changed_by_username "
                    + "FROM users u LEFT JOIN users reviewer ON reviewer.id = u.status_changed_by "
                    + "ORDER BY u.id";
            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    User user = new User();
                    user.setId(rows.getInt("id"));
                    user.setUsername(rows.getString("username"));
                    user.setRole(AccountRole.fromDatabaseValue(rows.getString("role")));
                    user.setAccountStatus(AccountStatus.fromDatabaseValue(rows.getString("account_status")));
                    user.setCreatedAt(rows.getTimestamp("created_at"));
                    user.setStatusChangedAt(rows.getTimestamp("status_changed_at"));
                    user.setStatusChangedByUsername(rows.getString("status_changed_by_username"));
                    users.add(user);
                }
            }
        }
        return users;
    }

    public void createManagedAccount(UserSession actor, String username, char[] password,
            AccountRole role) throws SQLException {
        validateCredentials(username, password);
        if (role == null) {
            throw new IllegalArgumentException("Select an account role.");
        }
        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);
            try {
                AuthorizationService.require(connection, actor, AuthorizationService.Permission.MANAGE_USERS);
                String sql = "INSERT INTO users "
                        + "(username, password, role, account_status, active_status, status_changed_by, status_changed_at) "
                        + "VALUES (?, ?, ?, 'APPROVED', 1, ?, CURRENT_TIMESTAMP)";
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setString(1, username.trim());
                    statement.setString(2, PasswordUtil.hashPassword(password));
                    statement.setString(3, role.name());
                    statement.setInt(4, actor.getUserId());
                    statement.executeUpdate();
                }
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                rollback(connection, e);
                throw e;
            }
        }
    }

    public void approvePendingUser(UserSession actor, int targetUserId) throws SQLException {
        updatePendingStatus(actor, targetUserId, AccountStatus.APPROVED);
    }

    public void rejectPendingUser(UserSession actor, int targetUserId) throws SQLException {
        updatePendingStatus(actor, targetUserId, AccountStatus.REJECTED);
    }

    private void updatePendingStatus(UserSession actor, int targetUserId,
            AccountStatus newStatus) throws SQLException {
        if (targetUserId <= 0) {
            throw new IllegalArgumentException("A valid account must be selected.");
        }
        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);
            try {
                AuthorizationService.require(connection, actor, AuthorizationService.Permission.MANAGE_USERS);
                String sql = "UPDATE users SET account_status = ?, active_status = ?, status_changed_by = ?, "
                        + "status_changed_at = CURRENT_TIMESTAMP "
                        + "WHERE id = ? AND account_status = 'PENDING'";
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setString(1, newStatus.name());
                    statement.setInt(2, newStatus == AccountStatus.APPROVED ? 1 : 0);
                    statement.setInt(3, actor.getUserId());
                    statement.setInt(4, targetUserId);
                    if (statement.executeUpdate() != 1) {
                        throw new SQLException("The selected account is no longer pending approval.");
                    }
                }
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                rollback(connection, e);
                throw e;
            }
        }
    }

    public void changeUserRole(UserSession actor, int targetUserId, AccountRole newRole)
            throws SQLException {
        if (targetUserId <= 0 || newRole == null
                || targetUserId == (actor == null ? 0 : actor.getUserId())) {
            throw new IllegalArgumentException("Select a valid account and role.");
        }
        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);
            try {
                AuthorizationService.require(connection, actor, AuthorizationService.Permission.MANAGE_USERS);
                AccountStatus status = getTargetStatus(connection, targetUserId);
                if (status != AccountStatus.APPROVED) {
                    throw new SQLException("Only approved accounts can be assigned a role.");
                }
                AccountRole currentRole = getTargetRole(connection, targetUserId);
                if (currentRole == AccountRole.ADMIN && newRole != AccountRole.ADMIN
                        && countApprovedAdmins(connection) <= 1) {
                    throw new SQLException("The last approved administrator cannot be demoted.");
                }
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE users SET role = ? WHERE id = ?")) {
                    statement.setString(1, newRole.name());
                    statement.setInt(2, targetUserId);
                    statement.executeUpdate();
                }
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                rollback(connection, e);
                throw e;
            }
        }
    }

    public void setUserDisabled(UserSession actor, int targetUserId, boolean disabled)
            throws SQLException {
        if (targetUserId <= 0 || targetUserId == (actor == null ? 0 : actor.getUserId())) {
            throw new IllegalArgumentException("You cannot change your own account status.");
        }
        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);
            try {
                AuthorizationService.require(connection, actor, AuthorizationService.Permission.MANAGE_USERS);
                AccountStatus currentStatus = getTargetStatus(connection, targetUserId);
                AccountRole targetRole = getTargetRole(connection, targetUserId);
                if (disabled && currentStatus != AccountStatus.APPROVED) {
                    throw new SQLException("Only approved accounts can be disabled.");
                }
                if (!disabled && currentStatus != AccountStatus.DISABLED) {
                    throw new SQLException("Only disabled accounts can be re-enabled.");
                }
                if (disabled && targetRole == AccountRole.ADMIN && countApprovedAdmins(connection) <= 1) {
                    throw new SQLException("The last approved administrator cannot be disabled.");
                }
                String sql = "UPDATE users SET account_status = ?, active_status = ?, status_changed_by = ?, "
                        + "status_changed_at = CURRENT_TIMESTAMP WHERE id = ?";
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setString(1, disabled ? AccountStatus.DISABLED.name() : AccountStatus.APPROVED.name());
                    statement.setInt(2, disabled ? 0 : 1);
                    statement.setInt(3, actor.getUserId());
                    statement.setInt(4, targetUserId);
                    statement.executeUpdate();
                }
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                rollback(connection, e);
                throw e;
            }
        }
    }

    public void renameUser(UserSession actor, int targetUserId, String username) throws SQLException {
        if (targetUserId <= 0 || targetUserId == (actor == null ? 0 : actor.getUserId())) {
            throw new IllegalArgumentException("You cannot rename your own account.");
        }
        validateUsername(username);
        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);
            try {
                AuthorizationService.require(connection, actor, AuthorizationService.Permission.MANAGE_USERS);
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE users SET username = ? WHERE id = ?")) {
                    statement.setString(1, username.trim());
                    statement.setInt(2, targetUserId);
                    if (statement.executeUpdate() != 1) {
                        throw new SQLException("The selected account no longer exists.");
                    }
                }
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                rollback(connection, e);
                throw e;
            }
        }
    }

    public void deleteUser(UserSession actor, int targetUserId) throws SQLException {
        if (targetUserId <= 0 || targetUserId == (actor == null ? 0 : actor.getUserId())) {
            throw new IllegalArgumentException("You cannot delete your own account.");
        }
        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);
            try {
                AuthorizationService.require(connection, actor, AuthorizationService.Permission.MANAGE_USERS);
                AccountRole targetRole = getTargetRole(connection, targetUserId);
                AccountStatus targetStatus = getTargetStatus(connection, targetUserId);
                if (targetRole == AccountRole.ADMIN && targetStatus == AccountStatus.APPROVED
                        && countApprovedAdmins(connection) <= 1) {
                    throw new SQLException("The last approved administrator cannot be deleted.");
                }
                ensureNoReferencingRows(connection, targetUserId);
                try (PreparedStatement statement = connection.prepareStatement(
                        "DELETE FROM users WHERE id = ?")) {
                    statement.setInt(1, targetUserId);
                    if (statement.executeUpdate() != 1) {
                        throw new SQLException("The selected account no longer exists.");
                    }
                }
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                rollback(connection, e);
                throw e;
            }
        }
    }

    void bootstrapInitialAdmin(String username, char[] password) throws SQLException {
        validateCredentials(username, password);
        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement lock = connection.prepareStatement(
                        "SELECT id FROM users ORDER BY id LIMIT 1 FOR UPDATE");
                     ResultSet ignored = lock.executeQuery()) {
                    if (ignored.next()) {
                        // Lock an existing row while checking that bootstrap has not already happened.
                    }
                }
                if (countApprovedAdmins(connection) != 0) {
                    throw new SQLException("An approved administrator already exists.");
                }
                String sql = "INSERT INTO users "
                        + "(username, password, role, account_status, active_status, status_changed_at) "
                        + "VALUES (?, ?, 'ADMIN', 'APPROVED', 1, CURRENT_TIMESTAMP)";
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setString(1, username.trim());
                    statement.setString(2, PasswordUtil.hashPassword(password));
                    statement.executeUpdate();
                }
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                rollback(connection, e);
                throw e;
            }
        }
    }

    private int countApprovedAdmins(Connection connection) throws SQLException {
        String sql = "SELECT id FROM users WHERE role = 'ADMIN' AND account_status = 'APPROVED' FOR UPDATE";
        int count = 0;
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                count++;
            }
        }
        return count;
    }

    private AccountRole getTargetRole(Connection connection, int userId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT role FROM users WHERE id = ? FOR UPDATE")) {
            statement.setInt(1, userId);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    throw new SQLException("The selected account no longer exists.");
                }
                return AccountRole.fromDatabaseValue(rows.getString("role"));
            }
        }
    }

    private AccountStatus getTargetStatus(Connection connection, int userId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT account_status FROM users WHERE id = ? FOR UPDATE")) {
            statement.setInt(1, userId);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    throw new SQLException("The selected account no longer exists.");
                }
                return AccountStatus.fromDatabaseValue(rows.getString("account_status"));
            }
        }
    }

    private void ensureNoReferencingRows(Connection connection, int userId) throws SQLException {
        DatabaseMetaData metadata = connection.getMetaData();
        Set<String> references = new HashSet<>();
        String quote = "`";
        try (ResultSet keys = metadata.getExportedKeys(connection.getCatalog(), null, "users")) {
            while (keys.next()) {
                String table = keys.getString("FKTABLE_NAME");
                String column = keys.getString("FKCOLUMN_NAME");
                if (table != null && column != null) {
                    references.add(table + "\u0000" + column);
                }
            }
        }
        for (String reference : references) {
            int split = reference.indexOf('\u0000');
            String table = reference.substring(0, split).replace(quote, quote + quote);
            String column = reference.substring(split + 1).replace(quote, quote + quote);
            String sql = "SELECT 1 FROM " + quote + table + quote + " WHERE "
                    + quote + column + quote + " = ? LIMIT 1";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, userId);
                try (ResultSet rows = statement.executeQuery()) {
                    if (rows.next()) {
                        throw new SQLException("This account is referenced by other records and cannot be deleted.");
                    }
                }
            }
        }
    }

    private Connection openConnection() throws SQLException {
        Connection connection = DbConnection.getConnectionQuietly();
        if (connection == null) {
            throw new SQLException("Database connection unavailable.");
        }
        return connection;
    }

    private static void validateCredentials(String username, char[] password) {
        validateUsername(username);
        if (password == null || password.length < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Password must be at least 6 characters long.");
        }
    }

    private static void validateUsername(String username) {
        if (username == null || !username.trim().matches(USERNAME_PATTERN)) {
            throw new IllegalArgumentException(
                    "Username must be 3-20 characters using letters, numbers, or underscore.");
        }
    }

    private static void rollback(Connection connection, Throwable failure) {
        try {
            connection.rollback();
        } catch (SQLException rollbackFailure) {
            failure.addSuppressed(rollbackFailure);
        }
    }
}
