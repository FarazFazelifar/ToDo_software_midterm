#!/usr/bin/env python3
import subprocess
import sys
from pathlib import Path

UNDONE = "انجام‌نشده"
DONE = "انجام‌شده"
LOW = "کم"
MEDIUM = "متوسط"
HIGH = "زیاد"
NO_DEADLINE = "بدون مهلت"
NOT_FOUND = "مورد یافت نشد"

steps = []


def step(command, expected, extra=()):
    steps.append((command, list(extra), expected))


def build_scenario():
    list40 = "L" * 40
    list41 = "M" * 41
    title80 = "C" * 80
    title81 = "B" * 81

    step("show-lists", "Login required.")
    step("register |  alice  | secret123", "Registered: alice")
    step("register |  alice | secret123", "Username already exists.")
    step("register |  | secret123", "Username is required.")
    step("register | carol |", "Password is required.")
    step("register | carol | 1234567", "Password must be at least 8 characters.")
    step("register | carol | 12345678", "Registered: carol")
    step("login | alice | wrongpass", "Invalid username or password.")
    step("login | nobody | secret123", "Invalid username or password.")
    step("show-lists", "Login required.")
    step("login | alice | secret123", "Logged in: alice")
    step("register | dave | password1", "Already logged in.")

    step("create-list |    ", "List name must be 1-40 characters.")
    step("create-list |  Study  ", "List created: 1 | Study")
    step("create-list | Study", "List name already exists.")
    step(f"create-list | {list40}", f"List created: 2 | {list40}")
    step(f"create-list | {list41}", "List name must be 1-40 characters.")
    step("delete-list | 2", "List deleted: 2.")
    step("delete-list | 2", NOT_FOUND)
    step("create-list | Chores", "List created: 3 | Chores")
    step("create-list | DoneList", "List created: 4 | DoneList")
    step("create-list | Empty", "List created: 5 | Empty")
    step(
        "show-lists",
        "Lists:\n"
        "1 | Study | remaining=0\n"
        "3 | Chores | remaining=0\n"
        "4 | DoneList | remaining=0\n"
        "5 | Empty | remaining=0",
    )
    step("show-tasks | 5", "No tasks in this list.")
    step("show-tasks | 999", NOT_FOUND)

    step("add-task | 999 | Anything | HIGH | 2027-01-05", NOT_FOUND)
    step("add-task | 1 |  Read chapter  | HIGH | 2027-01-05", "Task added: 1")
    step("add-task | 1 |  | LOW | -", "Task title must be 1-80 characters.")
    step(f"add-task | 1 | {title81} | LOW | -", "Task title must be 1-80 characters.")
    step(f"add-task | 1 | {title80} | MEDIUM | -", "Task added: 2")
    step("add-task | 1 | Read chapter | LOW | -", "Task added: 3")
    step("add-task | 1 | Bad Priority | URGENT | -", "Invalid priority.")
    step("add-task | 1 | Bad Date | LOW | 2027-02-30", "Invalid deadline.")
    step("add-task | 1 | Bad Date | LOW | 2026-12-31", "Deadline cannot be before today.")
    step("add-task | 1 | Today task | LOW | 2027-01-01", "Task added: 4")
    step("add-task | 3 | Buy milk | LOW | -", "Task added: 5")
    step("add-task | 3 | Older | HIGH | 2027-01-03", "Task added: 6")
    step("add-task | 4 | Only done | MEDIUM | 2027-01-04", "Task added: 7")
    step(
        "show-tasks | 1",
        "Tasks for list 1:\n"
        "1 | Read chapter | زیاد | 2027-01-05 | انجام‌نشده\n"
        f"2 | {title80} | متوسط | بدون مهلت | انجام‌نشده\n"
        "3 | Read chapter | کم | بدون مهلت | انجام‌نشده\n"
        "4 | Today task | کم | 2027-01-01 | انجام‌نشده",
    )
    step(
        "show-tasks | 4",
        "Tasks for list 4:\n"
        "7 | Only done | متوسط | 2027-01-04 | انجام‌نشده",
    )

    step("set-status | 7 | DONE", "Task status updated: 7 | انجام‌شده")
    step(
        "show-lists",
        "Lists:\n"
        "1 | Study | remaining=4\n"
        "3 | Chores | remaining=2\n"
        "4 | DoneList | remaining=0\n"
        "5 | Empty | remaining=0",
    )
    step("set-status | 7 | DONE", "Status is already set.")
    step("set-status | 7 | UNDONE", "Task status updated: 7 | انجام‌نشده")
    step(
        "show-lists",
        "Lists:\n"
        "1 | Study | remaining=4\n"
        "3 | Chores | remaining=2\n"
        "4 | DoneList | remaining=1\n"
        "5 | Empty | remaining=0",
    )
    step("set-status | 7 | DONE", "Task status updated: 7 | انجام‌شده")
    step("delete-list | 4", "Cannot delete list: it contains tasks.")
    step("delete-list | 1", "Cannot delete list: it contains tasks.")
    step(
        "show-lists",
        "Lists:\n"
        "1 | Study | remaining=4\n"
        "3 | Chores | remaining=2\n"
        "4 | DoneList | remaining=0\n"
        "5 | Empty | remaining=0",
    )
    step("delete-list | 5", "List deleted: 5.")
    step(
        "show-lists",
        "Lists:\n"
        "1 | Study | remaining=4\n"
        "3 | Chores | remaining=2\n"
        "4 | DoneList | remaining=0",
    )
    step("set-status | 1 | DONE", "Task status updated: 1 | انجام‌شده")
    step(
        "show-lists",
        "Lists:\n"
        "1 | Study | remaining=3\n"
        "3 | Chores | remaining=2\n"
        "4 | DoneList | remaining=0",
    )
    step("set-status | 1 | UNDONE", "Task status updated: 1 | انجام‌نشده")
    step(
        "show-lists",
        "Lists:\n"
        "1 | Study | remaining=4\n"
        "3 | Chores | remaining=2\n"
        "4 | DoneList | remaining=0",
    )

    step("logout", "Logged out.")
    step("show-lists", "Login required.")
    step("show-tasks | 1", "Login required.")
    step("show-overdue", "Login required.")
    step("delete-task | 1", "Login required.")
    step("delete-task | 999", "Login required.")
    step("logout", "Not logged in.")

    step("register | bob | another123", "Registered: bob")
    step("login | bob | another123", "Logged in: bob")
    step("show-lists", "No lists.")
    step("show-tasks | 1", NOT_FOUND)
    step("delete-list | 3", NOT_FOUND)
    step("add-task | 1 | Hack | HIGH | -", NOT_FOUND)
    step("edit-task | 1 | Hacked | LOW | -", NOT_FOUND)
    step("set-status | 1 | DONE", NOT_FOUND)
    step("delete-task | 1", NOT_FOUND)
    step("delete-task | 999", NOT_FOUND)
    step("create-list | Study", "List created: 6 | Study")
    step("show-lists", "Lists:\n6 | Study | remaining=0")
    step("add-task | 6 | Bob task | MEDIUM | 2027-01-02", "Task added: 8")
    step("show-lists", "Lists:\n6 | Study | remaining=1")
    step("show-overdue", "No overdue tasks.")
    step(
        "show-tasks | 6",
        "Tasks for list 6:\n"
        "8 | Bob task | متوسط | 2027-01-02 | انجام‌نشده",
    )
    step("logout", "Logged out.")

    step("login | alice | secret123", "Logged in: alice")
    step(
        "show-lists",
        "Lists:\n"
        "1 | Study | remaining=4\n"
        "3 | Chores | remaining=2\n"
        "4 | DoneList | remaining=0",
    )
    step(
        "show-tasks | 1",
        "Tasks for list 1:\n"
        "1 | Read chapter | زیاد | 2027-01-05 | انجام‌نشده\n"
        f"2 | {title80} | متوسط | بدون مهلت | انجام‌نشده\n"
        "3 | Read chapter | کم | بدون مهلت | انجام‌نشده\n"
        "4 | Today task | کم | 2027-01-01 | انجام‌نشده",
    )
    step("edit-task | 7 | Try edit | LOW | -", "Completed tasks cannot be edited.")
    step("edit-task | 8 | Hacked | LOW | -", NOT_FOUND)
    step("set-status | 8 | DONE", NOT_FOUND)
    step("show-tasks | 6", NOT_FOUND)
    step("delete-list | 6", NOT_FOUND)
    step("edit-task | 2 | Edited task | HIGH | 2027-01-06", "Task updated: 2")
    step("edit-task | 2 | Edited task | HIGH | -", "Task updated: 2")
    step("edit-task | 3 | New title | URGENT | 2027-01-10", "Invalid priority.")
    step("edit-task | 3 | New title | MEDIUM | 2026-12-31", "Deadline cannot be before today.")
    step("edit-task | 3 | New title | MEDIUM | 2027-02-30", "Invalid deadline.")
    step(
        "show-tasks | 1",
        "Tasks for list 1:\n"
        "1 | Read chapter | زیاد | 2027-01-05 | انجام‌نشده\n"
        "2 | Edited task | زیاد | بدون مهلت | انجام‌نشده\n"
        "3 | Read chapter | کم | بدون مهلت | انجام‌نشده\n"
        "4 | Today task | کم | 2027-01-01 | انجام‌نشده",
    )
    step("edit-task | 999 | X | LOW | -", NOT_FOUND)

    step("add-task | 3 | Delete done | LOW | -", "Task added: 9")
    step("set-status | 9 | DONE", "Task status updated: 9 | انجام‌شده")
    step(
        "delete-task | 9",
        "Confirm deletion? (yes/no)\nDeletion cancelled.",
        extra=("no",),
    )
    step(
        "show-tasks | 3",
        "Tasks for list 3:\n"
        "5 | Buy milk | کم | بدون مهلت | انجام‌نشده\n"
        "6 | Older | زیاد | 2027-01-03 | انجام‌نشده\n"
        "9 | Delete done | کم | بدون مهلت | انجام‌شده",
    )
    step(
        "delete-task | 9",
        "Confirm deletion? (yes/no)\nTask deleted: 9.",
        extra=("yes",),
    )
    step(
        "show-tasks | 3",
        "Tasks for list 3:\n"
        "5 | Buy milk | کم | بدون مهلت | انجام‌نشده\n"
        "6 | Older | زیاد | 2027-01-03 | انجام‌نشده",
    )
    step("add-task | 3 | Delete undone | LOW | -", "Task added: 10")
    step(
        "delete-task | 10",
        "Confirm deletion? (yes/no)\nDeletion cancelled.",
        extra=("no",),
    )
    step(
        "show-tasks | 3",
        "Tasks for list 3:\n"
        "5 | Buy milk | کم | بدون مهلت | انجام‌نشده\n"
        "6 | Older | زیاد | 2027-01-03 | انجام‌نشده\n"
        "10 | Delete undone | کم | بدون مهلت | انجام‌نشده",
    )
    step(
        "delete-task | 10",
        "Confirm deletion? (yes/no)\nTask deleted: 10.",
        extra=("yes",),
    )
    step(
        "show-tasks | 3",
        "Tasks for list 3:\n"
        "5 | Buy milk | کم | بدون مهلت | انجام‌نشده\n"
        "6 | Older | زیاد | 2027-01-03 | انجام‌نشده",
    )
    step("delete-task | 999", NOT_FOUND)
    step("show-overdue", "No overdue tasks.")
    step("add-task | 3 | Tie deadline | MEDIUM | 2027-01-05", "Task added: 11")
    step("add-task | 3 | Due today later | LOW | 2027-01-10", "Task added: 12")
    step("test-clock | 2027-01-10", "Clock set to 2027-01-10.")
    step(
        "show-overdue",
        "Overdue tasks:\n"
        "4 | 1 | Study | Today task | کم | 2027-01-01\n"
        "6 | 3 | Chores | Older | زیاد | 2027-01-03\n"
        "1 | 1 | Study | Read chapter | زیاد | 2027-01-05\n"
        "11 | 3 | Chores | Tie deadline | متوسط | 2027-01-05",
    )
    step("add-task | 1 | Past attempt | LOW | 2027-01-09", "Deadline cannot be before today.")
    step("edit-task | 4 | Today task | LOW | 2027-01-09", "Deadline cannot be before today.")
    step("edit-task | 4 | Today task | LOW | 2027-01-11", "Task updated: 4")
    step(
        "show-overdue",
        "Overdue tasks:\n"
        "6 | 3 | Chores | Older | زیاد | 2027-01-03\n"
        "1 | 1 | Study | Read chapter | زیاد | 2027-01-05\n"
        "11 | 3 | Chores | Tie deadline | متوسط | 2027-01-05",
    )
    step("logout", "Logged out.")
    step("login | bob | another123", "Logged in: bob")
    step("show-lists", "Lists:\n6 | Study | remaining=1")
    step(
        "show-overdue",
        "Overdue tasks:\n"
        "8 | 6 | Study | Bob task | متوسط | 2027-01-02",
    )
    step("logout", "Logged out.")
    step("show-overdue", "Login required.")
    step("login | alice | wrong", "Invalid username or password.")
    step("show-lists", "Login required.")
    step("quit", "")


def build_input():
    lines = []
    for command, extra, _ in steps:
        lines.append(command)
        lines.extend(extra)
    return "\n".join(lines) + "\n"


def run_app(classes, main_class, scenario_input):
    result = subprocess.run(
        ["java", "-cp", classes, main_class, "--today=2027-01-01"],
        input=scenario_input,
        text=True,
        encoding="utf-8",
        capture_output=True,
    )
    if result.returncode != 0:
        sys.stderr.write(result.stderr)
        raise SystemExit(f"{main_class} exited with {result.returncode}")
    return result.stdout


def main():
    if len(sys.argv) != 5:
        raise SystemExit(
            "usage: scenario_suite.py <classes> <initial-main> <refactored-main> <out-dir>"
        )
    classes, initial_main, refactored_main, out_dir = sys.argv[1:]
    out_path = Path(out_dir)
    out_path.mkdir(parents=True, exist_ok=True)

    build_scenario()
    scenario_input = build_input()
    (out_path / "scenario-input.txt").write_text(scenario_input, encoding="utf-8")

    transcripts = {}
    for label, main_class in (("initial", initial_main), ("refactored", refactored_main)):
        output = run_app(classes, main_class, scenario_input)
        transcripts[label] = output
        (out_path / f"{label}.txt").write_text(output, encoding="utf-8")
        assert "secret123" not in output, f"{label} exposed a password"
        assert "another123" not in output, f"{label} exposed a password"

        chunks = output.split("> ")
        assert chunks[0] == "", f"{label}: unexpected output before first prompt"
        segments = chunks[1:]
        assert len(segments) == len(steps), (
            f"{label}: expected {len(steps)} prompts, got {len(segments)}"
        )
        for index, ((command, _, expected), segment) in enumerate(zip(steps, segments), 1):
            actual = segment.rstrip("\n")
            if actual != expected:
                raise AssertionError(
                    f"{label} step {index} failed for {command!r}\n"
                    f"expected: {expected!r}\nactual:   {actual!r}"
                )

    if transcripts["initial"] != transcripts["refactored"]:
        (out_path / "initial.txt").write_text(transcripts["initial"], encoding="utf-8")
        (out_path / "refactored.txt").write_text(transcripts["refactored"], encoding="utf-8")
        raise AssertionError("initial and refactored transcripts differ")

    print(
        f"Scenario suite: OK ({len(steps)} commands, identical transcripts for both versions)"
    )


if __name__ == "__main__":
    main()
