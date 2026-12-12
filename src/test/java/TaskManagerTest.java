import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TaskManagerTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 7);

    private TaskManager manager;

    @BeforeEach
    void setUp() {
        manager = new TaskManager();
    }

    private Task add(String title, Priority priority, LocalDate due) {
        return manager.add(title, "", priority, due);
    }

    private static List<Integer> ids(DoublyLinkedList<Task> tasks) {
        List<Integer> ids = new ArrayList<>();
        for (Task task : tasks) {
            ids.add(task.id());
        }
        return ids;
    }

    @Test
    void newTaskIsOpenWithSequentialId() {
        Task first = manager.add("  Read  ", " ch. 1 ", Priority.LOW, null);
        assertEquals(new Task(1, "Read", "ch. 1", Status.OPEN, Priority.LOW, null), first);
        assertEquals(2, add("Write", Priority.LOW, null).id());
        assertEquals(first, manager.findById(1).orElseThrow());
        assertEquals(first, manager.findByIdLinear(1).orElseThrow());
    }

    @Test
    void invalidTasksAreRejectedAndNotStored() {
        assertThrows(IllegalArgumentException.class, () -> add("   ", Priority.LOW, null));
        assertThrows(IllegalArgumentException.class, () -> add(null, Priority.LOW, null));
        assertThrows(IllegalArgumentException.class, () -> add("No priority", null, null));
        assertThrows(IllegalArgumentException.class, () -> new Task(0, "Bad ID", "", Status.OPEN, Priority.LOW, null));
        assertEquals(0, manager.size());
        assertEquals(1, add("First real task", Priority.LOW, null).id());
    }

    @Test
    void duplicateIdIsRejected() {
        Task original = add("Original", Priority.LOW, null);
        Task copy = new Task(1, "Copy", "", Status.OPEN, Priority.LOW, null);
        assertThrows(IllegalArgumentException.class, () -> manager.insert(copy));
        assertEquals(original, manager.findById(1).orElseThrow());
        assertEquals(1, manager.size());
    }

    @Test
    void newIdsContinueAfterLargestInsertedId() {
        manager.insert(new Task(40, "Loaded", "", Status.DONE, Priority.LOW, null));
        assertEquals(41, add("New", Priority.LOW, null).id());
    }

    @Test
    void updateChangesFieldsButKeepsIdStatusAndPosition() {
        add("A", Priority.LOW, null);
        add("B", Priority.LOW, null);
        manager.setStatus(1, Status.DONE);
        assertTrue(manager.update(1, "A2", "note", Priority.URGENT, TODAY));
        assertEquals(new Task(1, "A2", "note", Status.DONE, Priority.URGENT, TODAY), manager.findById(1).orElseThrow());
        assertEquals(List.of(1, 2), ids(manager.all()));
    }

    @Test
    void invalidUpdateChangesNothing() {
        Task task = add("A", Priority.LOW, null);
        assertThrows(IllegalArgumentException.class, () -> manager.update(1, " ", "", Priority.HIGH, null));
        assertEquals(task, manager.findById(1).orElseThrow());
    }

    @Test
    void taskCanBeCompletedAndReopened() {
        add("A", Priority.LOW, null);
        assertTrue(manager.setStatus(1, Status.DONE));
        assertEquals(Status.DONE, manager.findById(1).orElseThrow().status());
        assertTrue(manager.setStatus(1, Status.OPEN));
        assertEquals(Status.OPEN, manager.findById(1).orElseThrow().status());
    }

    @Test
    void deleteRemovesTaskFromListAndIndex() {
        add("A", Priority.LOW, null);
        add("B", Priority.LOW, null);
        add("C", Priority.LOW, null);
        assertTrue(manager.delete(3));
        assertTrue(manager.delete(1));
        assertTrue(manager.findById(1).isEmpty());
        assertTrue(manager.findByIdLinear(1).isEmpty());
        assertEquals(List.of(2), ids(manager.all()));
        assertEquals(4, add("D", Priority.LOW, null).id(), "IDs are not reused while running");
    }

    @Test
    void unknownIdChangesNothing() {
        Task task = add("A", Priority.LOW, null);
        assertFalse(manager.delete(99));
        assertFalse(manager.setStatus(99, Status.DONE));
        assertFalse(manager.update(99, "X", "", Priority.LOW, null));
        assertTrue(manager.findById(99).isEmpty());
        assertEquals(List.of(1), ids(manager.all()));
        assertEquals(task, manager.findById(1).orElseThrow());
    }

    @Test
    void titleSearchIgnoresCase() {
        add("Midterm exam review", Priority.LOW, null);
        add("Laundry", Priority.LOW, null);
        add("EXAM sign-up", Priority.LOW, null);
        assertEquals(List.of(1, 3), ids(manager.searchTitle("exam")));
        assertEquals(List.of(1, 3), ids(manager.searchTitle(" ExAm ")));
        assertTrue(manager.searchTitle("missing").isEmpty());
    }

    @Test
    void filteringDoesNotDeleteTasks() {
        add("A", Priority.LOW, null);
        add("B", Priority.HIGH, null);
        assertEquals(List.of(2), ids(manager.filter(t -> t.priority() == Priority.HIGH)));
        assertEquals(2, manager.size());
    }

    @Test
    void dueDateFilterIsInclusiveAndSkipsUndatedTasks() {
        add("Before", Priority.LOW, TODAY.minusDays(1));
        add("Start", Priority.LOW, TODAY);
        add("End", Priority.LOW, TODAY.plusDays(2));
        add("After", Priority.LOW, TODAY.plusDays(3));
        add("None", Priority.LOW, null);
        assertEquals(List.of(2, 3), ids(manager.filterByDueDate(TODAY, TODAY.plusDays(2))));
        assertEquals(List.of(1, 2), ids(manager.filterByDueDate(null, TODAY)));
        assertEquals(List.of(1, 2, 3, 4), ids(manager.filterByDueDate(null, null)));
        assertThrows(IllegalArgumentException.class, () -> manager.filterByDueDate(TODAY, TODAY.minusDays(1)));
    }

    @Test
    void prioritySortPutsUrgentFirstAndBreaksTies() {
        add("Low", Priority.LOW, TODAY);
        add("Urgent, no date", Priority.URGENT, null);
        add("Urgent, later", Priority.URGENT, TODAY.plusDays(5));
        add("Urgent, sooner", Priority.URGENT, TODAY.plusDays(1));
        add("Urgent, sooner, added last", Priority.URGENT, TODAY.plusDays(1));
        assertEquals(List.of(4, 5, 3, 2, 1), ids(manager.sorted(TaskOrder.BY_PRIORITY)));
        assertEquals(List.of(1, 2, 3, 4, 5), ids(manager.all()), "stored order is unchanged");
    }

    @Test
    void dateSortPutsUndatedLastAndTitleSortIgnoresCase() {
        add("banana", Priority.LOW, null);
        add("Cherry", Priority.LOW, TODAY.plusDays(1));
        add("apple", Priority.LOW, TODAY);
        assertEquals(List.of(3, 2, 1), ids(manager.sorted(TaskOrder.BY_DUE_DATE)));
        assertEquals(List.of(3, 1, 2), ids(manager.sorted(TaskOrder.BY_TITLE)));
    }

    @Test
    void nextTasksFollowGreedyRuleAndSkipDoneTasks() {
        add("Urgent, future", Priority.URGENT, TODAY.plusDays(1));
        add("Low, overdue", Priority.LOW, TODAY.minusDays(1));
        add("High, today", Priority.HIGH, TODAY);
        add("Done", Priority.URGENT, TODAY);
        add("Urgent, future, same date", Priority.URGENT, TODAY.plusDays(1));
        manager.setStatus(4, Status.DONE);
        assertEquals(List.of(3, 2, 1, 5), ids(manager.nextTasks(10, TODAY)));
        assertEquals(List.of(3), ids(manager.nextTasks(1, TODAY)));
    }

    @Test
    void emptyManagerGivesEmptyViews() {
        assertTrue(manager.all().isEmpty());
        assertTrue(manager.sorted(TaskOrder.BY_PRIORITY).isEmpty());
        assertTrue(manager.nextTasks(3, TODAY).isEmpty());
        assertTrue(manager.searchTitle("x").isEmpty());
    }
}
