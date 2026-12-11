import java.util.Locale;

// Order is most to least urgent
public enum Priority {
    URGENT, HIGH, MEDIUM, LOW;

    // converts user input into always uppercase so its easier to check
    public static Priority parse(String text) {
        try {
            return valueOf(text.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid priority '" + text.trim() + "'. Use URGENT, HIGH, MEDIUM or LOW.");
        }
    }
}
