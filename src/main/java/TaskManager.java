import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

public class TaskManager {
    private final DoublyLinkedList<Task> tasks = new DoublyLinkedList<>();
    // maps each id to its node in the list so finding and deleting by id is O(1)
    private final Map<Integer, DoublyLinkedList.Node<Task>> index = new HashMap<>();
    private int nextId = 1;

    public Task add(String title, String notes, Priority priority, LocalDate dueDate) {
        Task task = new Task(nextId, title, notes, Status.OPEN, priority, dueDate);
        insert(task);
        return task;
    }

    public void insert(Task task) {
        if (index.containsKey(task.id())) {
            throw new IllegalArgumentException("Duplicate task ID " + task.id() + ".");
        }
        if (task.id() == Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Task ID " + task.id() + " is too large.");
        }
        index.put(task.id(), tasks.addLast(task));
        nextId = Math.max(nextId, task.id() + 1);
    }

    public boolean update(int id, String title, String notes, Priority priority, LocalDate dueDate) {
        DoublyLinkedList.Node<Task> node = index.get(id);
        if (node == null) {
            return false;
        }
        node.value = new Task(id, title, notes, node.value.status(), priority, dueDate);
        return true;
    }

    public boolean setStatus(int id, Status status) {
        DoublyLinkedList.Node<Task> node = index.get(id);
        if (node == null) {
            return false;
        }
        node.value = node.value.withStatus(status);
        return true;
    }
    public boolean delete(int id) {
        DoublyLinkedList.Node<Task> node = index.remove(id);
        if (node == null) {
            return false;
        }
        tasks.remove(node);
        return true;
    }

    public Optional<Task> findById(int id) {
        DoublyLinkedList.Node<Task> node = index.get(id);
        return node == null ? Optional.empty() : Optional.of(node.value);
    }

    Optional<Task> findByIdLinear(int id) {
        for (Task task : tasks) {
            if (task.id() == id) {
                return Optional.of(task);
            }
        }
        return Optional.empty();
    }

    public DoublyLinkedList<Task> searchTitle(String keyword) {
        String wanted = keyword.trim().toLowerCase(Locale.ROOT);
        return filter(task -> task.title().toLowerCase(Locale.ROOT).contains(wanted));
    }

    public DoublyLinkedList<Task> filter(Predicate<Task> condition) {
        DoublyLinkedList<Task> result = new DoublyLinkedList<>();
        for (Task task : tasks) {
            if (condition.test(task)) {
                result.addLast(task);
            }
        }
        return result;
    }

    public DoublyLinkedList<Task> filterByDueDate(LocalDate from, LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new IllegalArgumentException("The start date is after the end date.");
        }
        return filter(task -> task.dueDate() != null && (from == null || !task.dueDate().isBefore(from)) && (to == null || !task.dueDate().isAfter(to)));
    }

    public DoublyLinkedList<Task> sorted(Comparator<Task> order) {
        return MergeSort.sort(tasks, order);
    }

    public DoublyLinkedList<Task> nextTasks(int count, LocalDate today) {
        MinHeap<Task> heap = new MinHeap<>(filter(task -> task.status() == Status.OPEN), TaskOrder.nextTask(today));
        DoublyLinkedList<Task> result = new DoublyLinkedList<>();
        while (result.size() < count && !heap.isEmpty()) {
            result.addLast(heap.removeMin());
        }
        return result;
    }

    // order returned is based on when they were added
    public DoublyLinkedList<Task> all() {
        return filter(task -> true);
    }

    public int size() {
        return tasks.size();
    }
}
