import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Path;
import java.time.Clock;

// there is an optional argument for a csv file to load in a previous to do list
public final class Main {
    private Main() {
    }

    public static void main(String[] args) throws IOException {
        Path file = Path.of(args.length > 0 ? args[0] : "data/tasks.csv");
        TaskManager manager = new TaskManager();
        TaskStore store = new TaskStore(file);
        try {
            for (String warning : store.load(manager)) {
                System.out.println("Warning: " + warning);
            }
        } catch (IOException e) {
            // I have it stop rather than starting a new file since that could overwrite the older save file
            System.out.println("Could not read " + file + ": " + e);
            return;
        }
        System.out.println("Loaded " + manager.size() + " task(s) from " + file + ".");
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        new Cli(manager, store, in, System.out, Clock.systemDefaultZone()).run();
    }
}
