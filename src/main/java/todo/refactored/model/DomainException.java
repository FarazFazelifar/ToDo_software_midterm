package todo.refactored.model;

public final class DomainException extends RuntimeException {
    public DomainException(String message) {
        super(message);
    }
}
