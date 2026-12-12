import static org.junit.jupiter.api.Assertions.*;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CliTest {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-07T12:00:00Z"), ZoneOffset.UTC);

    @TempDir
    Path folder;

    private TaskManager manager;
    private TaskStore store;

    @BeforeEach
    void setUp() {
        manager = new TaskManager();
        store = new TaskStore(folder.resolve("tasks.csv"));
    }

    private String run(String... inputLines) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        BufferedReader in = new BufferedReader(new StringReader(String.join("\n", inputLines)));
        new Cli(manager, store, in, new PrintStream(output), CLOCK).run();
        return output.toString();
    }

    private TaskManager reload() throws IOException {
        TaskManager loaded = new TaskManager();
        store.load(loaded);
        return loaded;
    }

    @Test
    void addUpdateCompleteDeleteAreSaved() throws IOException {
        run("1", "Study", "ch. 3", "high", "2026-12-20", "0");
        assertEquals(new Task(1, "Study", "ch. 3", Status.OPEN, Priority.HIGH, LocalDate.of(2026, 12, 20)), reload().findById(1).orElseThrow());

        run("7", "1", "", "-", "urgent", "-", "8", "1", "0");
        assertEquals(new Task(1, "Study", "", Status.DONE, Priority.URGENT, null), reload().findById(1).orElseThrow());

        assertTrue(run("8", "1", "0").contains("Task 1 reopened."));
        assertTrue(run("9", "1", "0").contains("Deleted task 1."));
        assertEquals(0, reload().size());
    }

    @Test
    void listFilterSearchSortAndNextShowTasks() throws IOException {
        manager.add("Alpha", "", Priority.LOW, LocalDate.of(2026, 12, 8));
        manager.add("Beta", "", Priority.URGENT, null);

        assertTrue(run("2", "0").contains("Alpha"));
        String filtered = run("3", "2", "low", "0");
        assertTrue(filtered.contains("Alpha") && !filtered.contains("Beta"));
        assertTrue(run("3", "1", "done", "0").contains("No tasks to show."));
        String ranged = run("3", "3", "2026-12-08", "", "0");
        assertTrue(ranged.contains("Alpha") && !ranged.contains("Beta"));
        assertTrue(run("4", "1", "2", "0").contains("Beta"));
        assertTrue(run("4", "2", "ALPH", "0").contains("Alpha"));
        for (String view : new String[] {"5\n1", "6"}) {
            String output = run(view, "0");
            assertTrue(output.contains("Beta") && output.indexOf("Beta") < output.indexOf("Alpha"));
        }
    }

    @Test
    void invalidInputShowsMessageAndContinues() throws IOException {
        String output = run("hello", "1", "", "1", "T", "", "soon", "0");
        assertTrue(output.contains("Please enter a number from 0 to 9, or m for the menu."));
        assertTrue(output.contains("Task title cannot be empty."));
        assertTrue(output.contains("Invalid priority 'soon'"));

        output = run("1", "T", "", "", "2026-02-30", "9", "abc", "9", "42", "7", "42", "0");
        assertTrue(output.contains("Invalid date '2026-02-30'"));
        assertTrue(output.contains("'abc' is not a valid ID."));
        assertTrue(output.contains("No task found with ID 42."));
        assertTrue(output.contains("Goodbye!"));
        assertEquals(0, manager.size());
    }

    @Test
    void menuIsShownOnceAndAgainOnRequest() throws IOException {
        assertEquals(2, run("2", "2", "0").split("==== To-Do List ====", -1).length);
        assertEquals(3, run("2", "m", "0").split("==== To-Do List ====", -1).length);
    }

    @Test
    void badUpdateKeepsOriginalTask() throws IOException {
        Task task = manager.add("Keep me", "", Priority.LOW, null);
        assertTrue(run("7", "1", "New", "", "", "tomorrow", "0").contains("Invalid date"));
        assertEquals(task, manager.findById(1).orElseThrow());
    }

    @Test
    void endOfInputExitsCleanly() throws IOException {
        assertTrue(run("1", "Half-entered task").contains("Goodbye!"));
        assertEquals(0, manager.size());
    }
}
