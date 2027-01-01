package todo.refactored.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import todo.refactored.model.DomainException;
import todo.refactored.model.Priority;
import todo.refactored.model.Task;
import todo.refactored.model.TaskStatus;
import todo.refactored.model.TodoList;
import todo.refactored.repository.ListRepository;
import todo.refactored.repository.TaskRepository;

public final class TaskService {
    private static final String NO_DEADLINE = "بدون مهلت";

    private final ListRepository lists;
    private final TaskRepository tasks;
    private final Session session;
    private final Clock clock;

    public TaskService(
            ListRepository lists,
            TaskRepository tasks,
            Session session,
            Clock clock) {
        this.lists = lists;
        this.tasks = tasks;
        this.session = session;
        this.clock = clock;
    }

    public String addTask(long listId, String titleRaw, String priorityRaw, String deadlineRaw) {
        TodoList list = ownedList(listId);
        String title = validateTitle(titleRaw);
        Priority priority = Priority.parse(priorityRaw);
        LocalDate deadline = parseDeadline(deadlineRaw);
        Task saved = tasks.save(
                new Task(0, list.id(), title, priority, deadline, TaskStatus.UNDONE));
        return "Task added: " + saved.id();
    }

    public String showTasks(long listId) {
        TodoList list = ownedList(listId);
        List<Task> items = tasks.findByListId(list.id());
        if (items.isEmpty()) {
            return "No tasks in this list.";
        }
        StringBuilder output = new StringBuilder("Tasks for list " + list.id() + ":");
        for (Task task : items) {
            output.append('\n').append(formatTask(task));
        }
        return output.toString();
    }

    public String editTask(long taskId, String titleRaw, String priorityRaw, String deadlineRaw) {
        Task task = ownedTask(taskId);
        if (task.status() == TaskStatus.DONE) {
            throw new DomainException("Completed tasks cannot be edited.");
        }
        String title = validateTitle(titleRaw);
        Priority priority = Priority.parse(priorityRaw);
        LocalDate deadline = parseDeadline(deadlineRaw);
        Task updated = tasks.save(task.withDetails(title, priority, deadline));
        return "Task updated: " + updated.id();
    }

    public String changeStatus(long taskId, String statusRaw) {
        Task task = ownedTask(taskId);
        TaskStatus target = TaskStatus.parse(statusRaw);
        if (task.status() == target) {
            throw new DomainException("Status is already set.");
        }
        Task updated = tasks.save(task.withStatus(target));
        return "Task status updated: " + updated.id() + " | " + target.label();
    }

    public void validateTaskDeletion(long taskId) {
        ownedTask(taskId);
    }

    public String deleteTask(long taskId) {
        Task task = ownedTask(taskId);
        tasks.deleteById(task.id());
        return "Task deleted: " + task.id() + ".";
    }

    public String showOverdue() {
        long ownerId = session.requireUserId();
        LocalDate today = LocalDate.now(clock);
        List<Task> overdue = new ArrayList<>();
        for (TodoList list : lists.findByOwnerId(ownerId)) {
            for (Task task : tasks.findByListId(list.id())) {
                if (task.status() == TaskStatus.UNDONE
                        && task.deadline() != null
                        && task.deadline().isBefore(today)) {
                    overdue.add(task);
                }
            }
        }
        if (overdue.isEmpty()) {
            return "No overdue tasks.";
        }
        overdue.sort(Comparator.comparing(Task::deadline).thenComparingLong(Task::id));
        StringBuilder output = new StringBuilder("Overdue tasks:");
        for (Task task : overdue) {
            TodoList list = lists.findById(task.listId())
                    .orElseThrow(() -> new DomainException(ListService.NOT_FOUND));
            output.append('\n')
                    .append(task.id()).append(" | ")
                    .append(list.id()).append(" | ")
                    .append(list.name().value()).append(" | ")
                    .append(task.title()).append(" | ")
                    .append(task.priority().label()).append(" | ")
                    .append(task.deadline());
        }
        return output.toString();
    }

    private TodoList ownedList(long listId) {
        long ownerId = session.requireUserId();
        TodoList list = lists.findById(listId)
                .orElseThrow(() -> new DomainException(ListService.NOT_FOUND));
        if (list.ownerId() != ownerId) {
            throw new DomainException(ListService.NOT_FOUND);
        }
        return list;
    }

    private Task ownedTask(long taskId) {
        long ownerId = session.requireUserId();
        Task task = tasks.findById(taskId)
                .orElseThrow(() -> new DomainException(ListService.NOT_FOUND));
        TodoList list = lists.findById(task.listId())
                .orElseThrow(() -> new DomainException(ListService.NOT_FOUND));
        if (list.ownerId() != ownerId) {
            throw new DomainException(ListService.NOT_FOUND);
        }
        return task;
    }

    private String validateTitle(String titleRaw) {
        String title = titleRaw == null ? "" : titleRaw.trim();
        if (title.length() < 1 || title.length() > 80) {
            throw new DomainException("Task title must be 1-80 characters.");
        }
        return title;
    }

    private LocalDate parseDeadline(String deadlineRaw) {
        String value = deadlineRaw == null ? "-" : deadlineRaw.trim();
        if (value.equals("-")) {
            return null;
        }
        LocalDate deadline;
        try {
            deadline = LocalDate.parse(value);
        } catch (DateTimeParseException exception) {
            throw new DomainException("Invalid deadline.");
        }
        if (deadline.isBefore(LocalDate.now(clock))) {
            throw new DomainException("Deadline cannot be before today.");
        }
        return deadline;
    }

    private String formatTask(Task task) {
        String deadline = task.deadline() == null ? NO_DEADLINE : task.deadline().toString();
        return task.id() + " | " + task.title() + " | " + task.priority().label()
                + " | " + deadline + " | " + task.status().label();
    }
}
