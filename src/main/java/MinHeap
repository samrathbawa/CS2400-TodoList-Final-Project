import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;

public class MinHeap<T> {
    private final List<T> items = new ArrayList<>();
    private final Comparator<? super T> order;

    public MinHeap(Iterable<T> values, Comparator<? super T> order) {
        this.order = order;
        for (T value : values) {
            items.add(value);
        }
        for (int i = items.size() / 2 - 1; i >= 0; i--) {
            siftDown(i);
        }
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public T removeMin() {
        if (items.isEmpty()) {
            throw new NoSuchElementException("Heap is empty");
        }
        T min = items.get(0);
        T last = items.remove(items.size() - 1);
        if (!items.isEmpty()) {
            items.set(0, last);
            siftDown(0);
        }
        return min;
    }

    private void siftDown(int i) {
        T value = items.get(i);
        int child = 2 * i + 1;
        while (child < items.size()) {
            if (child + 1 < items.size() && order.compare(items.get(child + 1), items.get(child)) < 0) {
                child++;
            }
            if (order.compare(value, items.get(child)) <= 0) {
                break;
            }
            items.set(i, items.get(child));
            i = child;
            child = 2 * i + 1;
        }
        items.set(i, value);
    }
}
