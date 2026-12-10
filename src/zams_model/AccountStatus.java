package zams_model;

import java.sql.SQLException;

public enum AccountStatus {
    PENDING,
    APPROVED,
    REJECTED,
    DISABLED;

    public static AccountStatus fromDatabaseValue(String value) throws SQLException {
        if (value == null) {
            throw new SQLException("Account status is missing.");
        }
        try {
            return AccountStatus.valueOf(value.trim().toUpperCase(java.util.Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new SQLException("Account status is invalid.", e);
        }
    }
}
