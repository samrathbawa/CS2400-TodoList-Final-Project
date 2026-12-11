import java.time.LocalDate;
public record Task(int id, String title, String notes, Status status, Priority priority, LocalDate dueDate) {

    public Task {
        if (id < 1) {
            throw new IllegalArgumentException("Task ID must be a positive number.");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Task title cannot be empty.");
        }
        if (status == null || priority == null) {
            throw new IllegalArgumentException("Task status and priority are required.");
        }
        title = title.trim();
        notes = notes == null ? "" : notes.trim();
    }

    public Task withStatus(Status newStatus) {
        return new Task(id, title, notes, newStatus, priority, dueDate);
    }
}
