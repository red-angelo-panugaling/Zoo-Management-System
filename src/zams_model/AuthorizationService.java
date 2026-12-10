package zams_model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class AuthorizationService {
    public enum Permission {
        REGISTER_ANIMAL,
        EDIT_ANIMAL,
        RECORD_LIFECYCLE_EVENT,
        MANAGE_USERS,
        MANAGE_PROFILES,
        VIEW_OWN_PROFILE
    }

    private AuthorizationService() {
    }

    public static void require(Connection connection, UserSession session,
            Permission permission) throws SQLException {
        if (connection == null || session == null || !session.isActive() || permission == null) {
            throw new SQLException("An active authenticated session is required.");
        }

        String sql = "SELECT username, role, account_status, active_status FROM users WHERE id = ? FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, session.getUserId());
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()
                        || !session.getUsername().equals(rows.getString("username"))
                        || !"APPROVED".equals(rows.getString("account_status"))
                        || rows.getInt("active_status") != 1) {
                    throw new SQLException("This account is no longer authorized.");
                }

                AccountRole currentRole = AccountRole.fromDatabaseValue(rows.getString("role"));
                if (currentRole != session.getRole() || !allows(currentRole, permission)) {
                    throw new SQLException("This account is not permitted to perform this action.");
                }
            }
        }
    }

    private static boolean allows(AccountRole role, Permission permission) {
        if (role == AccountRole.ADMIN) {
            return true;
        }
        return role == AccountRole.STAFF
                && (permission == Permission.REGISTER_ANIMAL
                || permission == Permission.VIEW_OWN_PROFILE);
    }
}
