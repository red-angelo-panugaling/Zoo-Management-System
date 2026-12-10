package zams_model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DashboardDAO {

    public DashboardData loadDashboardData(int recentLimit) throws SQLException {
        if (recentLimit < 1 || recentLimit > 100) {
            throw new IllegalArgumentException("Recent record limit must be between 1 and 100.");
        }

        Connection connection = DbConnection.getConnectionQuietly();
        if (connection == null) {
            throw new SQLException("Database connection unavailable.");
        }

        try (Connection conn = connection) {
            int[] counts = loadStatusCounts(conn);
            List<TypeCount> typeCounts = loadTypeCounts(conn);
            int distributedAnimals = 0;
            for (TypeCount typeCount : typeCounts) {
                distributedAnimals += typeCount.count;
            }
            if (counts[0] != counts[1] + counts[2] + counts[3]
                    || counts[0] != distributedAnimals) {
                throw new SQLException("Animal status or type totals are inconsistent.");
            }
            List<Animal> registrations = loadRecentRegistrations(conn, recentLimit);
            List<AnimalHistory> activities = loadRecentActivities(conn, recentLimit);
            return new DashboardData(counts[0], counts[1], counts[2], counts[3],
                    typeCounts, registrations, activities);
        }
    }

    private int[] loadStatusCounts(Connection connection) throws SQLException {
        String sql = "SELECT COUNT(*) AS total_animals, "
                + "COALESCE(SUM(CASE WHEN status = 'alive' THEN 1 ELSE 0 END), 0) AS alive_animals, "
                + "COALESCE(SUM(CASE WHEN status = 'deceased' THEN 1 ELSE 0 END), 0) AS deceased_animals, "
                + "COALESCE(SUM(CASE WHEN status = 'transferred' THEN 1 ELSE 0 END), 0) AS transferred_animals "
                + "FROM animals";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            if (!rows.next()) {
                throw new SQLException("Animal status counts were not returned.");
            }
            return new int[] {
                rows.getInt("total_animals"),
                rows.getInt("alive_animals"),
                rows.getInt("deceased_animals"),
                rows.getInt("transferred_animals")
            };
        }
    }

    private List<TypeCount> loadTypeCounts(Connection connection) throws SQLException {
        String sql = "SELECT t.type_name, COUNT(a.id) AS animal_count "
                + "FROM animal_types t "
                + "LEFT JOIN animals a ON a.type_id = t.id "
                + "GROUP BY t.id, t.type_name "
                + "ORDER BY animal_count DESC, t.type_name ASC";
        List<TypeCount> counts = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                counts.add(new TypeCount(rows.getString("type_name"), rows.getInt("animal_count")));
            }
        }
        return counts;
    }

    private List<Animal> loadRecentRegistrations(Connection connection, int limit) throws SQLException {
        String sql = "SELECT a.id, a.type_id, t.type_name, a.name, a.arrival_date, a.details, a.status "
                + "FROM animals a "
                + "JOIN animal_types t ON t.id = a.type_id "
                + "ORDER BY a.created_at DESC, a.id DESC "
                + "LIMIT ?";
        List<Animal> animals = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, limit);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    Animal animal = new Animal();
                    animal.setId(rows.getInt("id"));
                    animal.setAnimalTypeId(rows.getInt("type_id"));
                    animal.setAnimalTypeName(rows.getString("type_name"));
                    animal.setName(rows.getString("name"));
                    animal.setDateArrived(rows.getDate("arrival_date"));
                    animal.setDetails(rows.getString("details"));
                    animal.setStatus(rows.getString("status"));
                    animals.add(animal);
                }
            }
        }
        return animals;
    }

    private List<AnimalHistory> loadRecentActivities(Connection connection, int limit) throws SQLException {
        String sql = "SELECT event_id, animal_id, type_name, animal_name, arrival_date, "
                + "action_type, event_date, event_reason, event_place "
                + "FROM ("
                + "SELECT d.id AS event_id, d.animal_id, t.type_name, a.name AS animal_name, "
                + "a.arrival_date, 'died' AS action_type, d.death_date AS event_date, "
                + "d.cause AS event_reason, NULL AS event_place "
                + "FROM animal_died d "
                + "JOIN animals a ON a.id = d.animal_id "
                + "JOIN animal_types t ON t.id = a.type_id "
                + "UNION ALL "
                + "SELECT tr.id AS event_id, tr.animal_id, t.type_name, a.name AS animal_name, "
                + "a.arrival_date, 'transferred' AS action_type, tr.transfer_date AS event_date, "
                + "tr.reason AS event_reason, tr.destination AS event_place "
                + "FROM animal_transferred tr "
                + "JOIN animals a ON a.id = tr.animal_id "
                + "JOIN animal_types t ON t.id = a.type_id"
                + ") AS recent_events "
                + "ORDER BY event_date DESC, event_id DESC, animal_id DESC "
                + "LIMIT ?";
        List<AnimalHistory> activities = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, limit);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    AnimalHistory activity = new AnimalHistory();
                    activity.setId(rows.getInt("event_id"));
                    activity.setAnimalId(rows.getInt("animal_id"));
                    activity.setAnimalType(rows.getString("type_name"));
                    activity.setAnimalName(rows.getString("animal_name"));
                    activity.setArriveDate(rows.getDate("arrival_date"));
                    activity.setActionType(rows.getString("action_type"));
                    activity.setDate(rows.getDate("event_date"));
                    activity.setReason(rows.getString("event_reason"));
                    activity.setPlace(rows.getString("event_place"));
                    activities.add(activity);
                }
            }
        }
        return activities;
    }

    public static final class TypeCount {
        public final String typeName;
        public final int count;

        private TypeCount(String typeName, int count) {
            this.typeName = typeName;
            this.count = count;
        }
    }

    public static final class DashboardData {
        public final int totalAnimals;
        public final int aliveAnimals;
        public final int deceasedAnimals;
        public final int transferredAnimals;
        public final List<TypeCount> typeCounts;
        public final List<Animal> recentRegistrations;
        public final List<AnimalHistory> recentActivities;

        private DashboardData(int totalAnimals, int aliveAnimals, int deceasedAnimals,
                int transferredAnimals, List<TypeCount> typeCounts,
                List<Animal> recentRegistrations, List<AnimalHistory> recentActivities) {
            this.totalAnimals = totalAnimals;
            this.aliveAnimals = aliveAnimals;
            this.deceasedAnimals = deceasedAnimals;
            this.transferredAnimals = transferredAnimals;
            this.typeCounts = Collections.unmodifiableList(new ArrayList<>(typeCounts));
            this.recentRegistrations = Collections.unmodifiableList(new ArrayList<>(recentRegistrations));
            this.recentActivities = Collections.unmodifiableList(new ArrayList<>(recentActivities));
        }
    }
}
