package todo.refactored.model;

public record User(long id, String username, PasswordHash passwordHash) {
}
