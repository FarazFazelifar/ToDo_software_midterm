package todo.refactored.service;

import java.util.OptionalLong;
import todo.refactored.model.DomainException;

public final class Session {
    private Long userId;

    public boolean isAuthenticated() {
        return userId != null;
    }

    public void login(long userId) {
        this.userId = userId;
    }

    public void logout() {
        this.userId = null;
    }

    public long requireUserId() {
        if (userId == null) {
            throw new DomainException("Login required.");
        }
        return userId;
    }

    public OptionalLong currentUserId() {
        return userId == null ? OptionalLong.empty() : OptionalLong.of(userId);
    }
}
