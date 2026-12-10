package zams_model;

import java.util.Date;

public class Animal {
    private int id;
    private int animalTypeId;
    private String animalTypeName;
    private String name;
    private Date dateArrived;
    private Date createdAt;
    private String details;
    private String status;

    public Animal() {
        this.status = "alive";
    }

    public Animal(int animalTypeId, String name, Date dateArrived, String details) {
        this.animalTypeId = animalTypeId;
        this.name = name;
        this.dateArrived = dateArrived;
        this.details = details;
        this.status = "alive";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getAnimalTypeId() { return animalTypeId; }
    public void setAnimalTypeId(int animalTypeId) { this.animalTypeId = animalTypeId; }

    public String getAnimalTypeName() { return animalTypeName; }
    public void setAnimalTypeName(String animalTypeName) { this.animalTypeName = animalTypeName; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Date getDateArrived() { return dateArrived; }
    public void setDateArrived(Date dateArrived) { this.dateArrived = dateArrived; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
