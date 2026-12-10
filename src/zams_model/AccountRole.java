package zams_model;

import java.sql.SQLException;

public enum AccountRole {
    ADMIN,
    STAFF;

    public static AccountRole fromDatabaseValue(String value) throws SQLException {
        if (value == null) {
            throw new SQLException("User role is missing.");
        }
        try {
            return AccountRole.valueOf(value.trim().toUpperCase(java.util.Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new SQLException("User role is invalid.", e);
        }
    }
}
