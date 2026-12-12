import java.time.LocalDate;
import java.util.Comparator;

public final class TaskOrder {
    private TaskOrder() {
    }

    //order by date first
    public static final Comparator<Task> BY_DUE_DATE = Comparator.comparing(Task::dueDate, Comparator.nullsLast(Comparator.naturalOrder()));

    // Most urgent first. ties go to the earlier due date.
    public static final Comparator<Task> BY_PRIORITY = Comparator.comparing(Task::priority).thenComparing(BY_DUE_DATE);

    // alphabetical by title, ignoring case.
    public static final Comparator<Task> BY_TITLE = Comparator.comparing(Task::title, String.CASE_INSENSITIVE_ORDER);

    // overdue or due today goes first, then priority, then due date. id is last so there are never ties
    public static Comparator<Task> nextTask(LocalDate today) {
        // false sorts before true, so "not due yet" goes after "due now".
        return Comparator.comparing((Task t) -> t.dueDate() == null || t.dueDate().isAfter(today)).thenComparing(BY_PRIORITY).thenComparing(Task::id);
    }
}
