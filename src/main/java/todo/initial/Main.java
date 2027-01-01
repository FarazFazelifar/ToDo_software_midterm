package todo.initial;

import java.time.LocalDate;
import todo.initial.cli.ConsoleApp;
import todo.initial.security.Pbkdf2PasswordHasher;
import todo.initial.service.MutableClock;
import todo.initial.service.TodoService;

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
        TodoService service = new TodoService(new Pbkdf2PasswordHasher(), clock);
        new ConsoleApp(service, clock).run();
    }
}
