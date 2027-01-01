package todo.refactored;

import java.time.LocalDate;
import todo.refactored.cli.ConsoleApp;
import todo.refactored.repository.ListRepository;
import todo.refactored.repository.TaskRepository;
import todo.refactored.repository.UserRepository;
import todo.refactored.repository.memory.InMemoryListRepository;
import todo.refactored.repository.memory.InMemoryTaskRepository;
import todo.refactored.repository.memory.InMemoryUserRepository;
import todo.refactored.security.PasswordHasher;
import todo.refactored.security.Pbkdf2PasswordHasher;
import todo.refactored.service.AuthService;
import todo.refactored.service.ListService;
import todo.refactored.service.MutableClock;
import todo.refactored.service.Session;
import todo.refactored.service.TaskService;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        LocalDate today = null;
        for (String arg : args) {
            if (arg.startsWith("--today=")) {
                today = LocalDate.parse(arg.substring("--today=".length()));
            }
        }
        MutableClock clock = new MutableClock(today);
        Session session = new Session();
        UserRepository userRepository = new InMemoryUserRepository();
        ListRepository listRepository = new InMemoryListRepository();
        TaskRepository taskRepository = new InMemoryTaskRepository();
        PasswordHasher hasher = new Pbkdf2PasswordHasher();
        AuthService authService = new AuthService(userRepository, hasher, session);
        ListService listService = new ListService(listRepository, taskRepository, session);
        TaskService taskService = new TaskService(listRepository, taskRepository, session, clock);
        new ConsoleApp(authService, listService, taskService, clock).run();
    }
}
