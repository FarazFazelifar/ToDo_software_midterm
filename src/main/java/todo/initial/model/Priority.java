package todo.initial.model;

public enum Priority {
    LOW("کم"),
    MEDIUM("متوسط"),
    HIGH("زیاد");

    private final String label;

    Priority(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public static Priority parse(String raw) {
        if (raw == null) {
            return null;
        }
        return switch (raw.trim().toUpperCase()) {
            case "LOW" -> LOW;
            case "MEDIUM" -> MEDIUM;
            case "HIGH" -> HIGH;
            default -> null;
        };
    }
}
