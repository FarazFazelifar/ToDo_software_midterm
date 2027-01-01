package todo.initial.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import todo.initial.model.Priority;
import todo.initial.model.Task;
import todo.initial.model.TaskStatus;
import todo.initial.model.TodoList;
import todo.initial.model.User;
import todo.initial.security.Pbkdf2PasswordHasher;

public final class TodoService {
    public static final String NOT_FOUND = "مورد یافت نشد";

    private final Map<String, User> users = new LinkedHashMap<>();
    private final Map<Long, TodoList> lists = new LinkedHashMap<>();
    private final Map<Long, Task> tasks = new LinkedHashMap<>();
    private final Pbkdf2PasswordHasher hasher;
    private final Clock clock;

    private String currentUsername;
    private long nextListId = 1;
    private long nextTaskId = 1;

    public TodoService(Pbkdf2PasswordHasher hasher, Clock clock) {
        this.hasher = hasher;
        this.clock = clock;
    }

    public String register(String usernameRaw, String password) {
        if (currentUsername != null) {
            return "Already logged in.";
        }
        String username = usernameRaw == null ? "" : usernameRaw.trim();
        if (username.isEmpty()) {
            return "Username is required.";
        }
        if (password == null || password.trim().isEmpty()) {
            return "Password is required.";
        }
        if (password.length() < 8) {
            return "Password must be at least 8 characters.";
        }
        if (users.containsKey(username)) {
            return "Username already exists.";
        }
        users.put(username, new User(username, hasher.hash(password)));
        return "Registered: " + username;
    }

    public String login(String usernameRaw, String password) {
        if (currentUsername != null) {
            return "Already logged in.";
        }
        String username = usernameRaw == null ? "" : usernameRaw.trim();
        User user = users.get(username);
        if (user == null || password == null || !hasher.matches(password, user.passwordHash())) {
            return "Invalid username or password.";
        }
        currentUsername = username;
        return "Logged in: " + username;
    }

    public String logout() {
        if (currentUsername == null) {
            return "Not logged in.";
        }
        currentUsername = null;
        return "Logged out.";
    }

    public String createList(String nameRaw) {
        if (currentUsername == null) {
            return "Login required.";
        }
        String name = nameRaw == null ? "" : nameRaw.trim();
        if (name.length() < 1 || name.length() > 40) {
            return "List name must be 1-40 characters.";
        }
        for (TodoList list : lists.values()) {
            if (list.owner().equals(currentUsername) && list.name().equals(name)) {
                return "List name already exists.";
            }
        }
        TodoList list = new TodoList(nextListId++, currentUsername, name);
        lists.put(list.id(), list);
        return "List created: " + list.id() + " | " + list.name();
    }

    public String showLists() {
        if (currentUsername == null) {
            return "Login required.";
        }
        List<TodoList> owned = ownedLists();
        if (owned.isEmpty()) {
            return "No lists.";
        }
        StringBuilder output = new StringBuilder("Lists:");
        for (TodoList list : owned) {
            output.append('\n')
                    .append(list.id()).append(" | ")
                    .append(list.name()).append(" | remaining=")
                    .append(unfinishedCount(list.id()));
        }
        return output.toString();
    }

    public String deleteList(long listId) {
        if (currentUsername == null) {
            return "Login required.";
        }
        TodoList list = ownedList(listId);
        if (list == null) {
            return NOT_FOUND;
        }
        for (Task task : tasks.values()) {
            if (task.listId() == listId) {
                return "Cannot delete list: it contains tasks.";
            }
        }
        lists.remove(listId);
        return "List deleted: " + listId + ".";
    }

    public String addTask(long listId, String titleRaw, String priorityRaw, String deadlineRaw) {
        if (currentUsername == null) {
            return "Login required.";
        }
        if (ownedList(listId) == null) {
            return NOT_FOUND;
        }
        String title = titleRaw == null ? "" : titleRaw.trim();
        if (title.length() < 1 || title.length() > 80) {
            return "Task title must be 1-80 characters.";
        }
        Priority priority = Priority.parse(priorityRaw);
        if (priority == null) {
            return "Invalid priority.";
        }
        Deadline deadline = parseDeadline(deadlineRaw);
        if (deadline.error() != null) {
            return deadline.error();
        }
        Task task = new Task(nextTaskId++, listId, title, priority, deadline.date(), TaskStatus.UNDONE);
        tasks.put(task.id(), task);
        return "Task added: " + task.id();
    }

    public String showTasks(long listId) {
        if (currentUsername == null) {
            return "Login required.";
        }
        TodoList list = ownedList(listId);
        if (list == null) {
            return NOT_FOUND;
        }
        List<Task> items = tasksOf(listId);
        if (items.isEmpty()) {
            return "No tasks in this list.";
        }
        StringBuilder output = new StringBuilder("Tasks for list " + listId + ":");
        for (Task task : items) {
            output.append('\n').append(formatTask(task));
        }
        return output.toString();
    }

    public String editTask(long taskId, String titleRaw, String priorityRaw, String deadlineRaw) {
        if (currentUsername == null) {
            return "Login required.";
        }
        Task task = ownedTask(taskId);
        if (task == null) {
            return NOT_FOUND;
        }
        if (task.status() == TaskStatus.DONE) {
            return "Completed tasks cannot be edited.";
        }
        String title = titleRaw == null ? "" : titleRaw.trim();
        if (title.length() < 1 || title.length() > 80) {
            return "Task title must be 1-80 characters.";
        }
        Priority priority = Priority.parse(priorityRaw);
        if (priority == null) {
            return "Invalid priority.";
        }
        Deadline deadline = parseDeadline(deadlineRaw);
        if (deadline.error() != null) {
            return deadline.error();
        }
        tasks.put(task.id(), new Task(
                task.id(), task.listId(), title, priority, deadline.date(), task.status()));
        return "Task updated: " + task.id();
    }

    public String changeStatus(long taskId, String statusRaw) {
        if (currentUsername == null) {
            return "Login required.";
        }
        Task task = ownedTask(taskId);
        if (task == null) {
            return NOT_FOUND;
        }
        TaskStatus target = TaskStatus.parse(statusRaw);
        if (target == null) {
            return "Invalid status.";
        }
        if (task.status() == target) {
            return "Status is already set.";
        }
        tasks.put(task.id(), new Task(
                task.id(), task.listId(), task.title(), task.priority(),
                task.deadline(), target));
        return "Task status updated: " + task.id() + " | " + target.label();
    }

    public String validateTaskDeletion(long taskId) {
        if (currentUsername == null) {
            return "Login required.";
        }
        if (ownedTask(taskId) == null) {
            return NOT_FOUND;
        }
        return "";
    }

    public String deleteTask(long taskId) {
        if (currentUsername == null) {
            return "Login required.";
        }
        Task task = ownedTask(taskId);
        if (task == null) {
            return NOT_FOUND;
        }
        tasks.remove(task.id());
        return "Task deleted: " + task.id() + ".";
    }

    public String showOverdue() {
        if (currentUsername == null) {
            return "Login required.";
        }
        LocalDate today = LocalDate.now(clock);
        List<Task> overdue = new ArrayList<>();
        for (Task task : tasks.values()) {
            TodoList list = ownedList(task.listId());
            if (list == null) {
                continue;
            }
            if (task.status() == TaskStatus.UNDONE
                    && task.deadline() != null
                    && task.deadline().isBefore(today)) {
                overdue.add(task);
            }
        }
        if (overdue.isEmpty()) {
            return "No overdue tasks.";
        }
        overdue.sort(Comparator.comparing(Task::deadline).thenComparingLong(Task::id));
        StringBuilder output = new StringBuilder("Overdue tasks:");
        for (Task task : overdue) {
            TodoList list = lists.get(task.listId());
            output.append('\n')
                    .append(task.id()).append(" | ")
                    .append(list.id()).append(" | ")
                    .append(list.name()).append(" | ")
                    .append(task.title()).append(" | ")
                    .append(task.priority().label()).append(" | ")
                    .append(task.deadline());
        }
        return output.toString();
    }

    private List<TodoList> ownedLists() {
        List<TodoList> owned = new ArrayList<>();
        for (TodoList list : lists.values()) {
            if (list.owner().equals(currentUsername)) {
                owned.add(list);
            }
        }
        owned.sort(Comparator.comparingLong(TodoList::id));
        return owned;
    }

    private TodoList ownedList(long listId) {
        TodoList list = lists.get(listId);
        if (list == null || !list.owner().equals(currentUsername)) {
            return null;
        }
        return list;
    }

    private Task ownedTask(long taskId) {
        Task task = tasks.get(taskId);
        if (task == null) {
            return null;
        }
        return ownedList(task.listId()) == null ? null : task;
    }

    private List<Task> tasksOf(long listId) {
        List<Task> items = new ArrayList<>();
        for (Task task : tasks.values()) {
            if (task.listId() == listId) {
                items.add(task);
            }
        }
        items.sort(Comparator.comparingLong(Task::id));
        return items;
    }

    private int unfinishedCount(long listId) {
        int count = 0;
        for (Task task : tasks.values()) {
            if (task.listId() == listId && task.status() == TaskStatus.UNDONE) {
                count++;
            }
        }
        return count;
    }

    private String formatTask(Task task) {
        String deadline = task.deadline() == null ? "بدون مهلت" : task.deadline().toString();
        return task.id() + " | " + task.title() + " | " + task.priority().label()
                + " | " + deadline + " | " + task.status().label();
    }

    private Deadline parseDeadline(String raw) {
        String value = raw == null ? "-" : raw.trim();
        if (value.equals("-")) {
            return new Deadline(null, null);
        }
        LocalDate date;
        try {
            date = LocalDate.parse(value);
        } catch (DateTimeParseException exception) {
            return new Deadline(null, "Invalid deadline.");
        }
        if (date.isBefore(LocalDate.now(clock))) {
            return new Deadline(null, "Deadline cannot be before today.");
        }
        return new Deadline(date, null);
    }

    private record Deadline(LocalDate date, String error) {
    }
}
