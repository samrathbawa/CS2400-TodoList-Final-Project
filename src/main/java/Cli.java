import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.time.Clock;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.Optional;

// the main cli menu. it only reads the user's input and prints it out. actual actions are handled by TaskManager.java
public class Cli {
    private static final int NEXT_TASK_COUNT = 3;
    private static final String MENU = """

            ==== To-Do List ====
             1) Add task
             2) List all tasks
             3) Filter tasks
             4) Search tasks
             5) Sort tasks
             6) Next tasks to do
             7) Update task
             8) Complete or reopen task
             9) Delete task
             m) Show this menu
             0) Exit""";

    // Thrown when the input ends (for example Ctrl+Z)
    private static class EndOfInput extends RuntimeException {
    }

    private final TaskManager manager;
    private final TaskStore store;
    private final BufferedReader in;
    private final PrintStream out;
    private final Clock clock;

    public Cli(TaskManager manager, TaskStore store, BufferedReader in, PrintStream out, Clock clock) {
        this.manager = manager;
        this.store = store;
        this.in = in;
        this.out = out;
        this.clock = clock;
    }

    public void run() throws IOException {
        try {
            out.println(MENU);
            boolean running = true;
            while (running) {
                out.println();
                String choice = ask("Choice (m for menu): ");
                try {
                    running = handle(choice);
                } catch (IllegalArgumentException e) {
                    out.println("Error: " + e.getMessage());
                }
            }
        } catch (EndOfInput e) {
            out.println();
        }
        out.println("Goodbye!");
    }

    private boolean handle(String choice) throws IOException {
        switch (choice) {
            case "1" -> add();
            case "2" -> print(manager.all());
            case "3" -> filter();
            case "4" -> search();
            case "5" -> sort();
            case "6" -> print(manager.nextTasks(NEXT_TASK_COUNT, LocalDate.now(clock)));
            case "7" -> update();
            case "8" -> toggle();
            case "9" -> delete();
            case "m", "M" -> out.println(MENU);
            case "0" -> {
                return false;
            }
            default -> out.println("Please enter a number from 0 to 9, or m for the menu.");
        }
        return true;
    }

    private void add() throws IOException {
        String title = ask("Title: ");
        if (title.isEmpty()) {
            throw new IllegalArgumentException("Task title cannot be empty.");
        }
        String notes = ask("Notes (optional): ");
        String priorityText = ask("Priority (URGENT/HIGH/MEDIUM/LOW) [MEDIUM]: ");
        Priority priority = priorityText.isEmpty() ? Priority.MEDIUM : Priority.parse(priorityText);
        LocalDate due = parseDate(ask("Due date YYYY-MM-DD (optional): "));
        Task task = manager.add(title, notes, priority, due);
        out.println("Added task " + task.id() + ".");
        save();
    }

    private void filter() throws IOException {
        switch (ask("Filter by 1) status  2) priority  3) due date: ")) {
            case "1" -> {
                String text = ask("Status (OPEN/DONE): ");
                if (!text.equalsIgnoreCase("OPEN") && !text.equalsIgnoreCase("DONE")) {
                    throw new IllegalArgumentException("Invalid status '" + text + "'. Use OPEN or DONE.");
                }
                Status status = text.equalsIgnoreCase("OPEN") ? Status.OPEN : Status.DONE;
                print(manager.filter(task -> task.status() == status));
            }
            case "2" -> {
                Priority priority = Priority.parse(ask("Priority (URGENT/HIGH/MEDIUM/LOW): "));
                print(manager.filter(task -> task.priority() == priority));
            }
            case "3" -> {
                LocalDate from = parseDate(ask("From YYYY-MM-DD (blank = any): "));
                LocalDate to = parseDate(ask("To YYYY-MM-DD (blank = any): "));
                print(manager.filterByDueDate(from, to));
            }
            default -> out.println("Please enter 1, 2 or 3.");
        }
    }

    private void search() throws IOException {
        switch (ask("Search by 1) ID  2) title keyword: ")) {
            case "1" -> askForTask().ifPresent(this::printTask);
            case "2" -> {
                String keyword = ask("Keyword: ");
                if (keyword.isEmpty()) {
                    throw new IllegalArgumentException("The keyword cannot be empty.");
                }
                print(manager.searchTitle(keyword));
            }
            default -> out.println("Please enter 1 or 2.");
        }
    }

    private void sort() throws IOException {
        switch (ask("Sort by 1) priority  2) due date  3) title: ")) {
            case "1" -> print(manager.sorted(TaskOrder.BY_PRIORITY));
            case "2" -> print(manager.sorted(TaskOrder.BY_DUE_DATE));
            case "3" -> print(manager.sorted(TaskOrder.BY_TITLE));
            default -> out.println("Please enter 1, 2 or 3.");
        }
    }

    private void update() throws IOException {
        Optional<Task> found = askForTask();
        if (found.isEmpty()) {
            return;
        }
        Task task = found.get();
        printTask(task);
        out.println("Press Enter to keep a value. Type - to clear the notes or due date.");
        String title = ask("Title: ");
        String notes = ask("Notes: ");
        String priority = ask("Priority: ");
        String due = ask("Due date: ");
        manager.update(task.id(),
                title.isEmpty() ? task.title() : title,
                notes.isEmpty() ? task.notes() : notes.equals("-") ? "" : notes,
                priority.isEmpty() ? task.priority() : Priority.parse(priority),
                due.isEmpty() ? task.dueDate() : due.equals("-") ? null : parseDate(due));
        out.println("Updated task " + task.id() + ".");
        save();
    }

    private void toggle() throws IOException {
        Optional<Task> found = askForTask();
        if (found.isEmpty()) {
            return;
        }
        Task task = found.get();
        boolean wasOpen = task.status() == Status.OPEN;
        manager.setStatus(task.id(), wasOpen ? Status.DONE : Status.OPEN);
        out.println("Task " + task.id() + (wasOpen ? " completed." : " reopened."));
        save();
    }

    private void delete() throws IOException {
        int id = askForId();
        if (manager.delete(id)) {
            out.println("Deleted task " + id + ".");
            save();
        } else {
            out.println("No task found with ID " + id + ".");
        }
    }

    // Saves all changes and also states if something couldn't be changed.
    private void save() {
        try {
            store.save(manager);
        } catch (IOException e) {
            out.println("Warning: the change could not be saved (" + e + ").");
        }
    }

    private String ask(String prompt) throws IOException {
        out.print(prompt);
        out.flush();
        String line = in.readLine();
        if (line == null) {
            throw new EndOfInput();
        }
        return line.trim();
    }

    private int askForId() throws IOException {
        String text = ask("Task ID: ");
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + text + "' is not a valid ID.");
        }
    }

    private Optional<Task> askForTask() throws IOException {
        int id = askForId();
        Optional<Task> task = manager.findById(id);
        if (task.isEmpty()) {
            out.println("No task found with ID " + id + ".");
        }
        return task;
    }

    private static LocalDate parseDate(String text) {
        if (text.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(text);
        } catch (DateTimeException e) {
            throw new IllegalArgumentException("Invalid date '" + text + "'. Use YYYY-MM-DD.");
        }
    }

    private void print(DoublyLinkedList<Task> tasks) {
        if (tasks.isEmpty()) {
            out.println("No tasks to show.");
        }
        for (Task task : tasks) {
            printTask(task);
        }
    }

    private void printTask(Task task) {
        String due = task.dueDate() == null ? "no due date" : "due " + task.dueDate();
        out.printf("[%s] %3d  %-6s  %-14s  %s%n", task.status() == Status.DONE ? "x" : " ", task.id(), task.priority(), due, task.title());
        if (!task.notes().isEmpty()) {
            out.println("          " + task.notes());
        }
    }
}
