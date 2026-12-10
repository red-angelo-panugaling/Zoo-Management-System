package zams_model;

public final class LoginResult {
    public enum Status {
        AUTHENTICATED,
        INVALID_CREDENTIALS,
        PENDING_APPROVAL,
        REJECTED,
        DISABLED
    }

    private final Status status;
    private final User user;

    LoginResult(Status status, User user) {
        this.status = status;
        this.user = user;
    }

    public Status getStatus() {
        return status;
    }

    public User getUser() {
        return user;
    }
}
