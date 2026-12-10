package zams_model;

import java.sql.Timestamp;

public class User {
    private int id;
    private String firstName;  // This maps to first_name in database
    private String lastName;   // This maps to last_name in database
    private String username;
    private String email;
    
    // Add more fields if needed
    private String middleName;
    private String mobileNumber;
    private String address;
    private int age;
    private AccountRole role;
    private AccountStatus accountStatus;
    private Timestamp createdAt;
    private Timestamp statusChangedAt;
    private String statusChangedByUsername;
    private UserSession session;
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    // New getters/setters
    public String getMiddleName() { return middleName; }
    public void setMiddleName(String middleName) { this.middleName = middleName; }
    
    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }
    
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public AccountRole getRole() { return role; }
    public void setRole(AccountRole role) { this.role = role; }

    public AccountStatus getAccountStatus() { return accountStatus; }
    public void setAccountStatus(AccountStatus accountStatus) { this.accountStatus = accountStatus; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getStatusChangedAt() { return statusChangedAt; }
    public void setStatusChangedAt(Timestamp statusChangedAt) { this.statusChangedAt = statusChangedAt; }

    public String getStatusChangedByUsername() { return statusChangedByUsername; }
    public void setStatusChangedByUsername(String statusChangedByUsername) {
        this.statusChangedByUsername = statusChangedByUsername;
    }

    public UserSession getSession() { return session; }
    public void setSession(UserSession session) { this.session = session; }
    
    public String getFullName() {
        return firstName + " " + lastName;
    }
}