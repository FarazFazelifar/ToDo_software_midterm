package todo.refactored.service;

import todo.refactored.model.DomainException;
import todo.refactored.model.PasswordHash;
import todo.refactored.model.User;
import todo.refactored.repository.UserRepository;
import todo.refactored.security.PasswordHasher;

public final class AuthService {
    private final UserRepository users;
    private final PasswordHasher hasher;
    private final Session session;

    public AuthService(UserRepository users, PasswordHasher hasher, Session session) {
        this.users = users;
        this.hasher = hasher;
        this.session = session;
    }

    public String register(String usernameRaw, String password) {
        if (session.isAuthenticated()) {
            throw new DomainException("Already logged in.");
        }
        String username = usernameRaw == null ? "" : usernameRaw.trim();
        if (username.isEmpty()) {
            throw new DomainException("Username is required.");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new DomainException("Password is required.");
        }
        if (password.length() < 8) {
            throw new DomainException("Password must be at least 8 characters.");
        }
        if (users.findByUsername(username).isPresent()) {
            throw new DomainException("Username already exists.");
        }
        PasswordHash passwordHash = hasher.hash(password);
        users.save(new User(0, username, passwordHash));
        return "Registered: " + username;
    }

    public String login(String usernameRaw, String password) {
        if (session.isAuthenticated()) {
            throw new DomainException("Already logged in.");
        }
        String username = usernameRaw == null ? "" : usernameRaw.trim();
        User user = users.findByUsername(username).orElse(null);
        if (user == null || password == null || !hasher.matches(password, user.passwordHash())) {
            throw new DomainException("Invalid username or password.");
        }
        session.login(user.id());
        return "Logged in: " + username;
    }

    public String logout() {
        if (!session.isAuthenticated()) {
            throw new DomainException("Not logged in.");
        }
        session.logout();
        return "Logged out.";
    }
}
