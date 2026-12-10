package zams_model;

import java.sql.Timestamp;

public class UserProfile {
    private int id;
    private int userId;
    private String username;
    private AccountRole role;
    private AccountStatus accountStatus;
    private Timestamp accountCreatedAt;
    private String firstName;
    private String middleName;
    private String lastName;
    private String contactNumber;
    private String email;
    private String position;
    private String department;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private int activeStatus = 1;
    private Timestamp statusChangedAt;
    private String statusChangedByUsername;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public AccountRole getRole() { return role; }
    public void setRole(AccountRole role) { this.role = role; }
    public AccountStatus getAccountStatus() { return accountStatus; }
    public void setAccountStatus(AccountStatus accountStatus) { this.accountStatus = accountStatus; }
    public Timestamp getAccountCreatedAt() { return accountCreatedAt; }
    public void setAccountCreatedAt(Timestamp accountCreatedAt) { this.accountCreatedAt = accountCreatedAt; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getMiddleName() { return middleName; }
    public void setMiddleName(String middleName) { this.middleName = middleName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
    public int getActiveStatus() { return activeStatus; }
    public void setActiveStatus(int activeStatus) { this.activeStatus = activeStatus; }
    public Timestamp getStatusChangedAt() { return statusChangedAt; }
    public void setStatusChangedAt(Timestamp statusChangedAt) { this.statusChangedAt = statusChangedAt; }
    public String getStatusChangedByUsername() { return statusChangedByUsername; }
    public void setStatusChangedByUsername(String statusChangedByUsername) {
        this.statusChangedByUsername = statusChangedByUsername;
    }

    public String getFullName() {
        StringBuilder name = new StringBuilder();
        appendNamePart(name, firstName);
        appendNamePart(name, middleName);
        appendNamePart(name, lastName);
        return name.length() == 0 ? "" : name.toString();
    }

    private static void appendNamePart(StringBuilder name, String value) {
        if (value != null && !value.trim().isEmpty()) {
            if (name.length() > 0) {
                name.append(' ');
            }
            name.append(value.trim());
        }
    }

    public boolean isIncomplete() {
        return empty(firstName) || empty(lastName) || empty(contactNumber)
                || empty(email) || empty(position) || empty(department);
    }

    private static boolean empty(String value) {
        return value == null || value.trim().isEmpty();
    }
}
