package zams_model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EnclosureDAO {

    public List<Object[]> getAvailableEnclosures() {
        List<Object[]> enclosures = new ArrayList<>();
        String sql = "SELECT enclosure_id, enclosure_code, enclosure_name, " +
                     "current_occupancy, capacity, " +
                     "(capacity - current_occupancy) AS available_space " +
                     "FROM enclosures " +
                     "WHERE status = 'OPERATIONAL' " +
                     "AND current_occupancy < capacity " +
                     "ORDER BY enclosure_name";

        try (Connection conn = DbConnection.getConnection()) {
            if (conn == null) {
                return enclosures;
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sql);
                 ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Object[] row = new Object[3];
                    row[0] = rs.getInt("enclosure_id");
                    row[1] = rs.getString("enclosure_code");
                    row[2] = rs.getString("enclosure_name") +
                             " (Available: " + rs.getInt("available_space") + ")";
                    enclosures.add(row);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting enclosures: " + e.getMessage());
        }

        return enclosures;
    }

    boolean updateOccupancy(int enclosureId, int change) {
        String sql = "UPDATE enclosures SET current_occupancy = current_occupancy + ? " +
                     "WHERE enclosure_id = ?";

        try (Connection conn = DbConnection.getConnection()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, change);
                pstmt.setInt(2, enclosureId);
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error updating occupancy: " + e.getMessage());
            return false;
        }
    }
}
