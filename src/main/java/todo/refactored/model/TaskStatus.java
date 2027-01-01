package todo.refactored.model;

public enum TaskStatus {
    UNDONE("انجام‌نشده"),
    DONE("انجام‌شده");

    private final String label;

    TaskStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public static TaskStatus parse(String raw) {
        if (raw == null) {
            throw new DomainException("Invalid status.");
        }
        return switch (raw.trim().toUpperCase()) {
            case "UNDONE" -> UNDONE;
            case "DONE" -> DONE;
            default -> throw new DomainException("Invalid status.");
        };
    }
}
