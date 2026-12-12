import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

//Saves and loads tasks as a UTF-8 CSV file with one task per line
public class TaskStore {
    static final String HEADER = "id,title,notes,status,priority,dueDate";
    private static final int FIELD_COUNT = 6;

    private final Path file;

    public TaskStore(Path file) {
        this.file = file;
    }

    public List<String> load(TaskManager manager) throws IOException {
        List<String> warnings = new ArrayList<>();
        if (Files.notExists(file)) {
            return warnings;
        }
        List<String> lines = Files.readAllLines(file);
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (i == 0 && line.startsWith("\uFEFF")) {
                line = line.substring(1); 
            }
            if (line.isBlank() || (i == 0 && line.equals(HEADER))) {
                continue;
            }
            try {
                manager.insert(parseRow(line));
            } catch (IllegalArgumentException | DateTimeException e) {
                warnings.add("Line " + (i + 1) + " skipped: " + e.getMessage());
            }
        }
        if (!warnings.isEmpty()) {
            Path backup = sibling(".bak");
            Files.copy(file, backup, StandardCopyOption.REPLACE_EXISTING);
            warnings.add("The original file was copied to " + backup + ".");
        }
        return warnings;
    }

    public void save(TaskManager manager) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (Task task : manager.all()) {
            lines.add(formatRow(task));
        }
        Files.createDirectories(file.toAbsolutePath().getParent());
        Path temporary = sibling(".tmp");
        Files.write(temporary, lines);
        Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
    }

    private Path sibling(String suffix) {
        return file.resolveSibling(file.getFileName() + suffix);
    }

    static String formatRow(Task task) {
        return String.join(",",
                String.valueOf(task.id()),
                quote(task.title()),
                quote(task.notes()),
                task.status().name(),
                task.priority().name(),
                task.dueDate() == null ? "" : task.dueDate().toString());
    }

    static Task parseRow(String line) {
        List<String> fields = splitRow(line);
        if (fields.size() != FIELD_COUNT) {
            throw new IllegalArgumentException("expected " + FIELD_COUNT + " fields but found " + fields.size() + ".");
        }
        int id;
        try {
            id = Integer.parseInt(fields.get(0));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + fields.get(0) + "' is not a valid ID.");
        }
        Status status;
        try {
            status = Status.valueOf(fields.get(3));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("'" + fields.get(3) + "' is not a valid status.");
        }
        String due = fields.get(5);
        return new Task(id, unescape(fields.get(1)), unescape(fields.get(2)), status,
                Priority.parse(fields.get(4)), due.isEmpty() ? null : LocalDate.parse(due));
    }

    // Escapes line breaks so a row is always one line, then applies normal CSV quoting.
    private static String quote(String text) {
        String escaped = text.replace("\\", "\\\\").replace("\n", "\\n").replace("\r", "\\r");
        return "\"" + escaped.replace("\"", "\"\"") + "\"";
    }

    private static String unescape(String text) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\\' && i + 1 < text.length()) {
                char next = text.charAt(++i);
                switch (next) {
                    case 'n' -> result.append('\n');
                    case 'r' -> result.append('\r');
                    default -> result.append(next);
                }
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    private static List<String> splitRow(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    field.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                fields.add(field.toString());
                field.setLength(0);
            } else {
                field.append(c);
            }
        }
        if (inQuotes) {
            throw new IllegalArgumentException("a quoted field is never closed.");
        }
        fields.add(field.toString());
        return fields;
    }
}
