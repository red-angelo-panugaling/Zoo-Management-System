package zams_model;

import java.util.Date;

public class AnimalHistory {
    private int id;
    private int animalId;
    private String animalName;
    private String animalType;
    private Date arriveDate;
    private String actionType; // "died" or "transferred"
    private Date date;
    private String reason;
    private String place;
    private String notes;
    
    // Constructors
    public AnimalHistory() {}
    
    public AnimalHistory(int animalId, String actionType, Date date, String reason, String place) {
        this.animalId = animalId;
        this.actionType = actionType;
        this.date = date;
        this.reason = reason;
        this.place = place;
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getAnimalId() { return animalId; }
    public void setAnimalId(int animalId) { this.animalId = animalId; }
    
    public String getAnimalName() { return animalName; }
    public void setAnimalName(String animalName) { this.animalName = animalName; }
    
    public String getAnimalType() { return animalType; }
    public void setAnimalType(String animalType) { this.animalType = animalType; }
    
    public Date getArriveDate() { return arriveDate; }
    public void setArriveDate(Date arriveDate) { this.arriveDate = arriveDate; }
    
    public String getActionType() { return actionType; }
    public void setActionType(String actionType) { this.actionType = actionType; }
    
    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }
    
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    
    public String getPlace() { return place; }
    public void setPlace(String place) { this.place = place; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}