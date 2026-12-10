package zams_model;

import java.util.Date;

public class DeathRecord {
    private int deathId;
    private int animalId;
    private Date dateDied;
    private String causeOfDeath;
    private String detailedReason;
    private int recordedByUserId;
    private String bodyDisposition;
    private Date recordedAt;
    
    // Getters and Setters
    public int getDeathId() { return deathId; }
    public void setDeathId(int deathId) { this.deathId = deathId; }
    
    public int getAnimalId() { return animalId; }
    public void setAnimalId(int animalId) { this.animalId = animalId; }
    
    public Date getDateDied() { return dateDied; }
    public void setDateDied(Date dateDied) { this.dateDied = dateDied; }
    
    public String getCauseOfDeath() { return causeOfDeath; }
    public void setCauseOfDeath(String causeOfDeath) { this.causeOfDeath = causeOfDeath; }
    
    public String getDetailedReason() { return detailedReason; }
    public void setDetailedReason(String detailedReason) { this.detailedReason = detailedReason; }
    
    public int getRecordedByUserId() { return recordedByUserId; }
    public void setRecordedByUserId(int recordedByUserId) { this.recordedByUserId = recordedByUserId; }
    
    public String getBodyDisposition() { return bodyDisposition; }
    public void setBodyDisposition(String bodyDisposition) { this.bodyDisposition = bodyDisposition; }
    
    public Date getRecordedAt() { return recordedAt; }
    public void setRecordedAt(Date recordedAt) { this.recordedAt = recordedAt; }
}