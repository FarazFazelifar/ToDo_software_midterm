package todo.refactored.repository.memory;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import todo.refactored.model.TodoList;
import todo.refactored.repository.ListRepository;

public final class InMemoryListRepository implements ListRepository {
    private final Map<Long, TodoList> byId = new LinkedHashMap<>();
    private long nextId = 1;

    @Override
    public TodoList save(TodoList list) {
        TodoList stored = list.id() == 0
                ? new TodoList(nextId++, list.ownerId(), list.name())
                : list;
        byId.put(stored.id(), stored);
        return stored;
    }

    @Override
    public Optional<TodoList> findById(long id) {
        return Optional.ofNullable(byId.get(id));
    }

    @Override
    public List<TodoList> findByOwnerId(long ownerId) {
        List<TodoList> owned = new ArrayList<>();
        for (TodoList list : byId.values()) {
            if (list.ownerId() == ownerId) {
                owned.add(list);
            }
        }
        owned.sort((first, second) -> Long.compare(first.id(), second.id()));
        return owned;
    }

    @Override
    public void deleteById(long id) {
        byId.remove(id);
    }
}
