package zams_model;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class DbConnection {
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/zams_db?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "root";

    private static final String URL = getConfig("ZAMS_DB_URL", DEFAULT_URL);
    private static final String USER = getConfig("ZAMS_DB_USER", DEFAULT_USER);
    private static final String PASSWORD = getConfig("ZAMS_DB_PASSWORD", DEFAULT_PASSWORD);

    private static String getConfig(String envKey, String fallback) {
        String value = System.getenv(envKey);
        return (value != null && !value.trim().isEmpty()) ? value.trim() : fallback;
    }

    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            showErrorMessage("MySQL Driver not found!\nAdd mysql-connector-j to your project libraries.");
        } catch (SQLException e) {
            handleSQLException(e);
        }
        return null;
    }

    private static void testDatabase(Connection conn) throws SQLException {
        DatabaseMetaData meta = conn.getMetaData();
        boolean dbExists = false;
        try (ResultSet rs = meta.getCatalogs()) {
            while (rs.next()) {
                if ("zams_db".equalsIgnoreCase(rs.getString(1))) {
                    dbExists = true;
                    break;
                }
            }
        }
        if (!dbExists) {
            System.err.println("Database 'zams_db' not found. Run: CREATE DATABASE zams_db;");
        }
    }

    private static void handleSQLException(SQLException e) {
        String error = e.getMessage() != null ? e.getMessage() : "Unknown SQL error";
        System.err.println("SQL Error: " + error);

        if (error.contains("Access denied")) {
            showErrorMessage(
                "MySQL Access Denied for user '" + USER + "'!\n\n" +
                "Check your MySQL credentials in DbConnection.java or ZAMS_DB_USER / ZAMS_DB_PASSWORD."
            );
        } else if (error.contains("Unknown database")) {
            showErrorMessage(
                "Database 'zams_db' not found!\n\n" +
                "Run: CREATE DATABASE zams_db; USE zams_db;\n" +
                "Then restart the application."
            );
        } else {
            showErrorMessage("Database Error: " + error);
        }
    }

    private static void showErrorMessage(String message) {
        System.err.println(message);
        JOptionPane.showMessageDialog(
            null,
            message,
            "Database Error",
            JOptionPane.ERROR_MESSAGE
        );
    }

    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            if (conn != null && !conn.isClosed()) {
                testDatabase(conn);
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Connection test failed: " + e.getMessage());
        }
        return false;
    }
}
