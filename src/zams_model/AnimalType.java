package zams_model;

public class AnimalType {
    private int id;
    private String typeName;
    private String description;
    
    // Constructors
    public AnimalType() {}
    
    public AnimalType(String typeName, String description) {
        this.typeName = typeName;
        this.description = description;
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getTypeName() { return typeName; }
    public void setTypeName(String typeName) { this.typeName = typeName; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}