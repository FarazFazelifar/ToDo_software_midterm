package todo.initial.model;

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
            return null;
        }
        return switch (raw.trim().toUpperCase()) {
            case "UNDONE" -> UNDONE;
            case "DONE" -> DONE;
            default -> null;
        };
    }
}
