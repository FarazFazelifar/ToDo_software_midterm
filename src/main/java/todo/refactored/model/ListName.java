package todo.refactored.model;

import java.util.Objects;

public final class ListName {
    private final String value;

    private ListName(String value) {
        this.value = value;
    }

    public static ListName of(String raw) {
        String value = raw == null ? "" : raw.trim();
        if (value.length() < 1 || value.length() > 40) {
            throw new DomainException("List name must be 1-40 characters.");
        }
        return new ListName(value);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof ListName that && value.equals(that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
