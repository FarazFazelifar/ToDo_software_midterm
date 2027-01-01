package todo.refactored.service;

import java.util.List;
import todo.refactored.model.DomainException;
import todo.refactored.model.ListName;
import todo.refactored.model.TaskStatus;
import todo.refactored.model.TodoList;
import todo.refactored.repository.ListRepository;
import todo.refactored.repository.TaskRepository;

public final class ListService {
    public static final String NOT_FOUND = "مورد یافت نشد";

    private final ListRepository lists;
    private final TaskRepository tasks;
    private final Session session;

    public ListService(ListRepository lists, TaskRepository tasks, Session session) {
        this.lists = lists;
        this.tasks = tasks;
        this.session = session;
    }

    public String createList(String nameRaw) {
        long ownerId = session.requireUserId();
        ListName name = ListName.of(nameRaw);
        for (TodoList list : lists.findByOwnerId(ownerId)) {
            if (list.name().equals(name)) {
                throw new DomainException("List name already exists.");
            }
        }
        TodoList saved = lists.save(new TodoList(0, ownerId, name));
        return "List created: " + saved.id() + " | " + saved.name().value();
    }

    public String listLists() {
        long ownerId = session.requireUserId();
        List<TodoList> owned = lists.findByOwnerId(ownerId);
        if (owned.isEmpty()) {
            return "No lists.";
        }
        StringBuilder output = new StringBuilder("Lists:");
        for (TodoList list : owned) {
            int remaining = (int) tasks.findByListId(list.id()).stream()
                    .filter(task -> task.status() == TaskStatus.UNDONE)
                    .count();
            output.append('\n')
                    .append(list.id()).append(" | ")
                    .append(list.name().value()).append(" | remaining=")
                    .append(remaining);
        }
        return output.toString();
    }

    public String deleteList(long listId) {
        long ownerId = session.requireUserId();
        TodoList list = lists.findById(listId)
                .filter(found -> found.ownerId() == ownerId)
                .orElseThrow(() -> new DomainException(NOT_FOUND));
        if (!tasks.findByListId(list.id()).isEmpty()) {
            throw new DomainException("Cannot delete list: it contains tasks.");
        }
        lists.deleteById(list.id());
        return "List deleted: " + list.id() + ".";
    }
}
