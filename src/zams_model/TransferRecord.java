package zams_model;

import java.util.Date;

public class TransferRecord {
    private int transferId;
    private int animalId;
    private Date transferDate;
    private String destinationName;
    private String reason;
    private int authorizedByUserId;
    private Date createdAt;
    
    // Getters and Setters
    public int getTransferId() { return transferId; }
    public void setTransferId(int transferId) { this.transferId = transferId; }
    
    public int getAnimalId() { return animalId; }
    public void setAnimalId(int animalId) { this.animalId = animalId; }
    
    public Date getTransferDate() { return transferDate; }
    public void setTransferDate(Date transferDate) { this.transferDate = transferDate; }
    
    public String getDestinationName() { return destinationName; }
    public void setDestinationName(String destinationName) { this.destinationName = destinationName; }
    
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    
    public int getAuthorizedByUserId() { return authorizedByUserId; }
    public void setAuthorizedByUserId(int authorizedByUserId) { this.authorizedByUserId = authorizedByUserId; }
    
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}