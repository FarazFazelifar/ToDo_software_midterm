package todo.refactored.model;

public record PasswordHash(byte[] salt, byte[] hash, int iterations) {
    public PasswordHash {
        salt = salt.clone();
        hash = hash.clone();
    }

    @Override
    public byte[] salt() {
        return salt.clone();
    }

    @Override
    public byte[] hash() {
        return hash.clone();
    }
}
