package todo.refactored.security;

import todo.refactored.model.PasswordHash;

public interface PasswordHasher {
    PasswordHash hash(String password);

    boolean matches(String password, PasswordHash stored);
}
