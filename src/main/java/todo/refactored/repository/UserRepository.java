package todo.refactored.repository;

import java.util.Optional;
import todo.refactored.model.User;

/**
 * Persistence for user accounts.
 *
 * An empty result from find means the username or id is simply not taken, not
 * that something failed; storage problems throw DataAccessException. save()
 * assigns an id to a new user and updates the stored record when the id
 * already exists.
 */
public interface UserRepository {
    User save(User user);

    Optional<User> findByUsername(String username);

    Optional<User> findById(long id);
}
