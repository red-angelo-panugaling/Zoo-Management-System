package zams_model;

import java.sql.Date;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DeathRecordDAO {
    private final AnimalDAO animalDAO = new AnimalDAO();
    private final AnimalHistoryDAO historyDAO = new AnimalHistoryDAO();

    public boolean addDeathRecord(UserSession session, DeathRecord record) {
        if (record == null || record.getDateDied() == null) {
            return false;
        }
        try {
            return animalDAO.recordDeath(
                session,
                record.getAnimalId(),
                new Date(record.getDateDied().getTime()),
                record.getCauseOfDeath()
            );
        } catch (SQLException e) {
            System.err.println("Error adding death record: " + e.getMessage());
            return false;
        }
    }

    public List<Object[]> getAllDeathRecords() {
        List<Object[]> records = new ArrayList<>();
        for (AnimalHistory h : historyDAO.getDiedAnimals()) {
            records.add(new Object[]{
                h.getId(),
                h.getAnimalType(),
                h.getAnimalName(),
                h.getArriveDate(),
                h.getDate(),
                h.getReason()
            });
        }
        return records;
    }
}
