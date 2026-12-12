import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TaskStoreTest {
    @TempDir
    Path folder;

    private Path file;
    private TaskStore store;
    private TaskManager manager;

    @BeforeEach
    void setUp() {
        file = folder.resolve("new-folder").resolve("tasks.csv");
        store = new TaskStore(file);
        manager = new TaskManager();
    }

    private static List<Task> tasksIn(TaskManager manager) {
        List<Task> result = new ArrayList<>();
        for (Task task : manager.all()) {
            result.add(task);
        }
        return result;
    }

    private List<String> loadLines(String... lines) throws IOException {
        Files.createDirectories(file.getParent());
        Files.write(file, List.of(lines));
        return store.load(manager);
    }

    @Test
    void missingFileIsAnEmptyList() throws IOException {
        assertTrue(store.load(manager).isEmpty());
        assertEquals(0, manager.size());
    }

    @Test
    void roundTripKeepsEveryField() throws IOException {
        manager.add("Plain", "", Priority.LOW, null);
        manager.add("Commas, \"quotes\"", "C:\\new\\path, caf\u00e9", Priority.URGENT, LocalDate.of(2028, 2, 29));
        manager.add("Two lines", "first\nsecond\r\nthird", Priority.HIGH, null);
        manager.add("Deleted", "", Priority.LOW, null);
        manager.setStatus(1, Status.DONE);
        manager.delete(4);
        store.save(manager);

        TaskManager loaded = new TaskManager();
        assertTrue(store.load(loaded).isEmpty());
        assertEquals(3, loaded.size());
        assertEquals(tasksIn(manager), tasksIn(loaded));
    }

    @Test
    void emptyListRoundTrips() throws IOException {
        store.save(manager);
        assertTrue(store.load(manager).isEmpty());
        assertEquals(0, manager.size());
    }

    @Test
    void malformedRowsAreReportedAndGoodRowsKept() throws IOException {
        List<String> warnings = loadLines(TaskStore.HEADER,
                "1,Good,,OPEN,LOW,",
                "only,three,fields",
                "abc,Bad ID,,OPEN,LOW,",
                "-5,Negative ID,,OPEN,LOW,",
                "2147483647,Largest int,,OPEN,LOW,",
                "3,,,OPEN,LOW,",
                "4,Bad status,,MAYBE,LOW,",
                "5,Bad priority,,OPEN,SOON,",
                "6,Bad date,,OPEN,LOW,2026-02-30",
                "7,\"Unclosed,,OPEN,LOW,",
                "1,Duplicate,,OPEN,LOW,",
                "",
                "8,Also good,,DONE,HIGH,2026-12-31");
        assertEquals(List.of(1, 8), tasksIn(manager).stream().map(Task::id).toList());
        assertEquals(11, warnings.size(), "10 bad rows and the backup notice");
        assertTrue(warnings.get(0).startsWith("Line 3 skipped"));
    }

    @Test
    void originalIsBackedUpWhenRowsAreRejected() throws IOException {
        loadLines(TaskStore.HEADER, "bad row", "1,Good,,OPEN,LOW,");
        store.save(manager);
        assertEquals(List.of(TaskStore.HEADER, "bad row", "1,Good,,OPEN,LOW,"), Files.readAllLines(file.resolveSibling("tasks.csv.bak")));
    }

    @Test
    void byteOrderMarkIsIgnored() throws IOException {
        assertTrue(loadLines("\uFEFF" + TaskStore.HEADER, "1,Good,,OPEN,LOW,").isEmpty());
        assertEquals(1, manager.size());
    }

    @Test
    void sampleFileLoadsWithoutWarnings() throws IOException {
        assertTrue(new TaskStore(Path.of("data", "sample-tasks.csv")).load(manager).isEmpty());
        assertTrue(manager.size() > 0);
    }
}
