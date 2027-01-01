package todo.initial.model;

import java.time.LocalDate;

public record Task(
        long id,
        long listId,
        String title,
        Priority priority,
        LocalDate deadline,
        TaskStatus status) {
}
