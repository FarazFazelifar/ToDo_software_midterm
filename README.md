# ToDo CLI — Software Design Midterm

To-do list application in Java 21, CLI, in-memory storage, with two designs.

    src/main/java/todo/initial/      first design: models, service, console
    src/main/java/todo/refactored/   final design: services and repository interfaces
    diagrams/                        diagram sources
    tests/ scripts/ docs/            behavior checks and evidence
    report.pdf                       report

## Build, test, run

    JAVA_HOME=/path/to/jdk-21 ./scripts/verify.sh
    java -cp build/classes todo.initial.Main
    java -cp build/classes todo.refactored.Main