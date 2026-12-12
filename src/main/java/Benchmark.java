import java.time.LocalDate;
import java.util.Comparator;
import java.util.Random;

// Doubling experiment for the table in docs/COMPLEXITY.md. 
public final class Benchmark {
    private static final int LOOKUPS = 500;
    private static final int RUNS = 9;
    private static long comparisons;
    private static long sink; // storing results here stops the JIT from removing the loops

    private Benchmark() {
    }

    public static void main(String[] args) {
        for (int i = 0; i < 10; i++) {
            measure(16_000, false); // warm-up, so the JIT compiler does not distort the first rows
        }
        System.out.println("       n   sort compares   sort ms   heap compares   linear ns/find   indexed ns/find");
        for (int n = 1_000; n <= 64_000; n *= 2) {
            measure(n, true);
        }
    }

    private static void measure(int n, boolean print) {
        Random random = new Random(2400); // fixed seed, so the comparison counts are repeatable
        LocalDate today = LocalDate.of(2026, 12, 1);
        TaskManager manager = new TaskManager();
        for (int i = 0; i < n; i++) {
            manager.add("Task " + random.nextInt(n), "", Priority.values()[random.nextInt(4)], today.plusDays(random.nextInt(365)));
        }

        comparisons = 0;
        manager.sorted(counting(TaskOrder.BY_TITLE));
        long sortCompares = comparisons;
        double sortMs = bestTime(() -> manager.sorted(TaskOrder.BY_TITLE)) / 1e6;

        comparisons = 0;
        MinHeap<Task> heap = new MinHeap<>(manager.all(), counting(TaskOrder.nextTask(today)));
        for (int i = 0; i < 3; i++) {
            heap.removeMin();
        }
        long heapCompares = comparisons;

        int[] ids = random.ints(LOOKUPS, 1, n + 1).toArray();
        double linearNs = bestTime(() -> {
            for (int id : ids) {
                sink += manager.findByIdLinear(id).orElseThrow().id();
            }
        }) / LOOKUPS;
        double indexedNs = bestTime(() -> {
            for (int id : ids) {
                sink += manager.findById(id).orElseThrow().id();
            }
        }) / LOOKUPS;
        if (print) {
            System.out.printf("%8d %15d %9.1f %15d %16.0f %17.0f%n", n, sortCompares, sortMs, heapCompares, linearNs, indexedNs);
        }
    }

    private static double bestTime(Runnable work) {
        long best = Long.MAX_VALUE;
        for (int i = 0; i < RUNS; i++) {
            long start = System.nanoTime();
            work.run();
            best = Math.min(best, System.nanoTime() - start);
        }
        return best;
    }

    private static <T> Comparator<T> counting(Comparator<T> order) {
        return (a, b) -> {
            comparisons++;
            return order.compare(a, b);
        };
    }
}
