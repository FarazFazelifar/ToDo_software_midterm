package todo.refactored.repository.memory;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import todo.refactored.model.Task;
import todo.refactored.repository.TaskRepository;

public final class InMemoryTaskRepository implements TaskRepository {
    private final Map<Long, Task> byId = new LinkedHashMap<>();
    private long nextId = 1;

    @Override
    public Task save(Task task) {
        Task stored = task.id() == 0
                ? new Task(
                        nextId++,
                        task.listId(),
                        task.title(),
                        task.priority(),
                        task.deadline(),
                        task.status())
                : task;
        byId.put(stored.id(), stored);
        return stored;
    }

    @Override
    public Optional<Task> findById(long id) {
        return Optional.ofNullable(byId.get(id));
    }

    @Override
    public List<Task> findByListId(long listId) {
        List<Task> items = new ArrayList<>();
        for (Task task : byId.values()) {
            if (task.listId() == listId) {
                items.add(task);
            }
        }
        items.sort((first, second) -> Long.compare(first.id(), second.id()));
        return items;
    }

    @Override
    public void deleteById(long id) {
        byId.remove(id);
    }
}
