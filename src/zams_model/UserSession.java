package zams_model;

public final class UserSession {
    private volatile int userId;
    private volatile String username;
    private volatile AccountRole role;
    private volatile boolean active = true;

    UserSession(int userId, String username, AccountRole role) {
        if (userId <= 0 || username == null || role == null) {
            throw new IllegalArgumentException("An authenticated user identity is required.");
        }
        this.userId = userId;
        this.username = username;
        this.role = role;
    }

    public int getUserId() {
        return active ? userId : 0;
    }

    public String getUsername() {
        return active ? username : "";
    }

    public AccountRole getRole() {
        return active ? role : null;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isAdmin() {
        return active && role == AccountRole.ADMIN;
    }

    public void clear() {
        active = false;
        userId = 0;
        username = "";
        role = null;
    }
}
