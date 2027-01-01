package todo.refactored.repository;

import java.util.List;
import java.util.Optional;
import todo.refactored.model.Task;

/**
 * Persistence for tasks.
 *
 * An empty result means no task matches, never a storage failure (that throws
 * DataAccessException). A list's tasks are returned in ascending id order.
 * save() assigns ids to new tasks and updates existing ones; deleting a task
 * that is not there simply does nothing.
 */
public interface TaskRepository {
    Task save(Task task);

    Optional<Task> findById(long id);

    List<Task> findByListId(long listId);

    void deleteById(long id);
}
