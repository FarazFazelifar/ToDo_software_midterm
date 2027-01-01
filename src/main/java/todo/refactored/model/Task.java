package todo.refactored.model;

import java.time.LocalDate;

public record Task(
        long id,
        long listId,
        String title,
        Priority priority,
        LocalDate deadline,
        TaskStatus status) {

    public Task withDetails(String newTitle, Priority newPriority, LocalDate newDeadline) {
        return new Task(id, listId, newTitle, newPriority, newDeadline, status);
    }

    public Task withStatus(TaskStatus newStatus) {
        return new Task(id, listId, title, priority, deadline, newStatus);
    }
}
