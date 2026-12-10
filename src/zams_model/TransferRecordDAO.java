package zams_model;

import java.sql.Date;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TransferRecordDAO {
    private final AnimalDAO animalDAO = new AnimalDAO();
    private final AnimalHistoryDAO historyDAO = new AnimalHistoryDAO();

    public boolean addTransferRecord(UserSession session, TransferRecord record) {
        if (record == null || record.getTransferDate() == null) {
            return false;
        }
        try {
            return animalDAO.recordTransfer(
                session,
                record.getAnimalId(),
                new Date(record.getTransferDate().getTime()),
                record.getDestinationName(),
                record.getReason()
            );
        } catch (SQLException e) {
            System.err.println("Error adding transfer record: " + e.getMessage());
            return false;
        }
    }

    public List<Object[]> getAllTransferRecords() {
        List<Object[]> records = new ArrayList<>();
        for (AnimalHistory h : historyDAO.getTransferredAnimals()) {
            records.add(new Object[]{
                h.getId(),
                h.getAnimalId(),
                h.getAnimalType(),
                h.getAnimalName(),
                h.getArriveDate(),
                h.getDate(),
                h.getPlace()
            });
        }
        return records;
    }

}
