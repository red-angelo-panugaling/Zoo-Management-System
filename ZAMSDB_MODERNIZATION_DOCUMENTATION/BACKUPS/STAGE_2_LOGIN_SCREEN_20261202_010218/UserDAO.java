package zams_model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

public class UserDAO {

    public User authenticate(String username, String password) {
        String sql = "SELECT id, firstname, lastname, middlename, mobilenumber, address, age, username, password " +
                     "FROM users WHERE username = ?";

        try (Connection conn = DbConnection.getConnection()) {
            if (conn == null) {
                return null;
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, username);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        String storedPassword = rs.getString("password");
                        if (!PasswordUtil.verifyPassword(password, storedPassword)) {
                            return null;
                        }

                        User user = new User();
                        user.setId(rs.getInt("id"));
                        user.setFirstName(rs.getString("firstname"));
                        user.setLastName(rs.getString("lastname"));
                        user.setMiddleName(rs.getString("middlename"));
                        user.setMobileNumber(rs.getString("mobilenumber"));
                        user.setAddress(rs.getString("address"));
                        user.setAge(rs.getInt("age"));
                        user.setUsername(rs.getString("username"));

                        if (PasswordUtil.needsRehash(storedPassword)) {
                            upgradePasswordHash(conn, user.getId(), password);
                        }
                        return user;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error authenticating user: " + e.getMessage());
        }
        return null;
    }

    private void upgradePasswordHash(Connection conn, int userId, String plainPassword) {
        String sql = "UPDATE users SET password = ? WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, PasswordUtil.hashPassword(plainPassword));
            pstmt.setInt(2, userId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Warning: could not upgrade password hash: " + e.getMessage());
        }
    }

    public boolean createUser(String firstname, String lastname, String middlename,
                              String mobilenumber, String address, int age,
                              String username, String password) {
        String sql = "INSERT INTO users (firstname, lastname, middlename, mobilenumber, address, age, username, password) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DbConnection.getConnection()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, firstname);
                pstmt.setString(2, lastname);
                if (middlename == null || middlename.trim().isEmpty()) {
                    pstmt.setNull(3, Types.VARCHAR);
                } else {
                    pstmt.setString(3, middlename.trim());
                }
                pstmt.setString(4, mobilenumber);
                pstmt.setString(5, address);
                pstmt.setInt(6, age);
                pstmt.setString(7, username);
                pstmt.setString(8, PasswordUtil.hashPassword(password));

                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error creating user: " + e.getMessage());
            return false;
        }
    }

    public boolean usernameExists(String username) {
        String sql = "SELECT id FROM users WHERE username = ?";

        try (Connection conn = DbConnection.getConnection()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, username);
                try (ResultSet rs = pstmt.executeQuery()) {
                    return rs.next();
                }
            }
        } catch (SQLException e) {
            System.err.println("Error checking username: " + e.getMessage());
            return false;
        }
    }
}
