package todo.refactored.repository;

import java.util.List;
import java.util.Optional;
import todo.refactored.model.TodoList;

/**
 * Persistence for task lists.
 *
 * Empty results mean only that nothing matches; storage failures throw
 * DataAccessException. An owner's lists come back in ascending id order.
 * save() assigns ids to new lists and updates existing records, and
 * deleteById() of an absent id has no effect.
 */
public interface ListRepository {
    TodoList save(TodoList list);

    Optional<TodoList> findById(long id);

    List<TodoList> findByOwnerId(long ownerId);

    void deleteById(long id);
}
