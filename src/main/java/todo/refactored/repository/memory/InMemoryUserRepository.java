package todo.refactored.repository.memory;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import todo.refactored.model.User;
import todo.refactored.repository.UserRepository;

public final class InMemoryUserRepository implements UserRepository {
    private final Map<Long, User> byId = new LinkedHashMap<>();
    private final Map<String, User> byUsername = new LinkedHashMap<>();
    private long nextId = 1;

    @Override
    public User save(User user) {
        User stored = user.id() == 0
                ? new User(nextId++, user.username(), user.passwordHash())
                : user;
        User previous = byId.put(stored.id(), stored);
        if (previous != null) {
            byUsername.remove(previous.username());
        }
        byUsername.put(stored.username(), stored);
        return stored;
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return Optional.ofNullable(byUsername.get(username));
    }

    @Override
    public Optional<User> findById(long id) {
        return Optional.ofNullable(byId.get(id));
    }
}
