package todo.refactored.cli;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.LongFunction;
import java.util.function.Supplier;
import todo.refactored.model.DomainException;
import todo.refactored.repository.DataAccessException;
import todo.refactored.service.AuthService;
import todo.refactored.service.ListService;
import todo.refactored.service.MutableClock;
import todo.refactored.service.TaskService;

public final class ConsoleApp {
    private final AuthService authService;
    private final ListService listService;
    private final TaskService taskService;
    private final MutableClock clock;
    private final BufferedReader in;
    private final PrintStream out;

    public ConsoleApp(
            AuthService authService,
            ListService listService,
            TaskService taskService,
            MutableClock clock) {
        this(
                authService,
                listService,
                taskService,
                clock,
                new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)),
                System.out);
    }

    ConsoleApp(
            AuthService authService,
            ListService listService,
            TaskService taskService,
            MutableClock clock,
            BufferedReader in,
            PrintStream out) {
        this.authService = authService;
        this.listService = listService;
        this.taskService = taskService;
        this.clock = clock;
        this.in = in;
        this.out = out;
    }

    public void run() {
        while (true) {
            out.print("> ");
            out.flush();
            String line;
            try {
                line = in.readLine();
            } catch (IOException exception) {
                throw new IllegalStateException("Cannot read input", exception);
            }
            if (line == null) {
                return;
            }
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String[] parts = trimmed.split("\\|", -1);
            String command = parts[0].trim().toLowerCase(Locale.ROOT);
            if (command.equals("quit") || command.equals("exit")) {
                return;
            }
            try {
                print(handle(command, parts));
            } catch (DomainException exception) {
                out.println(exception.getMessage());
            } catch (DataAccessException exception) {
                out.println("Data access error.");
            }
        }
    }

    private String handle(String command, String[] parts) {
        switch (command) {
            case "register":
                return twoArgs(parts, authService::register);
            case "login":
                return twoArgs(parts, authService::login);
            case "logout":
                return noArgs(parts, authService::logout);
            case "create-list":
                return oneArg(parts, listService::createList);
            case "show-lists":
                return noArgs(parts, listService::listLists);
            case "delete-list":
                return listIdArg(parts, listService::deleteList);
            case "add-task":
                if (parts.length != 5) {
                    return "Invalid command.";
                }
                Long listId = parseId(parts[1]);
                if (listId == null) {
                    return "Invalid id.";
                }
                return taskService.addTask(
                        listId, parts[2].trim(), parts[3].trim(), parts[4].trim());
            case "show-tasks":
                return listIdArg(parts, taskService::showTasks);
            case "edit-task":
                if (parts.length != 5) {
                    return "Invalid command.";
                }
                Long taskId = parseId(parts[1]);
                if (taskId == null) {
                    return "Invalid id.";
                }
                return taskService.editTask(
                        taskId, parts[2].trim(), parts[3].trim(), parts[4].trim());
            case "set-status":
                if (parts.length != 3) {
                    return "Invalid command.";
                }
                Long statusTaskId = parseId(parts[1]);
                if (statusTaskId == null) {
                    return "Invalid id.";
                }
                return taskService.changeStatus(statusTaskId, parts[2].trim());
            case "delete-task":
                return deleteTask(parts);
            case "show-overdue":
                return noArgs(parts, taskService::showOverdue);
            case "test-clock":
                if (parts.length != 2) {
                    return "Invalid command.";
                }
                try {
                    LocalDate date = LocalDate.parse(parts[1].trim());
                    clock.setToday(date);
                    return "Clock set to " + date + ".";
                } catch (DateTimeParseException exception) {
                    return "Invalid deadline.";
                }
            default:
                return "Unknown command.";
        }
    }

    private String deleteTask(String[] parts) {
        if (parts.length != 2) {
            return "Invalid command.";
        }
        Long taskId = parseId(parts[1]);
        if (taskId == null) {
            return "Invalid id.";
        }
        taskService.validateTaskDeletion(taskId);
        out.println("Confirm deletion? (yes/no)");
        String answer;
        try {
            answer = in.readLine();
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot read input", exception);
        }
        if (answer == null || !answer.trim().equalsIgnoreCase("yes")) {
            return "Deletion cancelled.";
        }
        return taskService.deleteTask(taskId);
    }

    private String twoArgs(String[] parts, BiFunction<String, String, String> call) {
        if (parts.length != 3) {
            return "Invalid command.";
        }
        return call.apply(parts[1].trim(), parts[2].trim());
    }

    private String oneArg(String[] parts, Function<String, String> call) {
        if (parts.length != 2) {
            return "Invalid command.";
        }
        return call.apply(parts[1].trim());
    }

    private String noArgs(String[] parts, Supplier<String> call) {
        if (parts.length != 1) {
            return "Invalid command.";
        }
        return call.get();
    }

    private String listIdArg(String[] parts, LongFunction<String> call) {
        if (parts.length != 2) {
            return "Invalid command.";
        }
        Long id = parseId(parts[1]);
        if (id == null) {
            return "Invalid id.";
        }
        return call.apply(id);
    }

    private Long parseId(String raw) {
        try {
            return Long.parseLong(raw.trim());
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private void print(String result) {
        if (!result.isEmpty()) {
            out.println(result);
        }
    }
}
