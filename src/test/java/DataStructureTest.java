import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;
import org.junit.jupiter.api.Test;

class DataStructureTest {

    private static DoublyLinkedList<Integer> listOf(Integer... values) {
        DoublyLinkedList<Integer> list = new DoublyLinkedList<>();
        for (Integer value : values) {
            list.addLast(value);
        }
        return list;
    }

    private static DoublyLinkedList<Integer> sort(DoublyLinkedList<Integer> list) {
        return MergeSort.sort(list, Comparator.naturalOrder());
    }

    // Reads the list both ways to test the links and tail
    private static <T> void assertContents(List<T> expected, DoublyLinkedList<T> list) {
        List<T> forward = new ArrayList<>();
        for (T value : list) {
            forward.add(value);
        }
        List<T> backward = new ArrayList<>();
        for (DoublyLinkedList.Node<T> node = list.tail; node != null; node = node.prev) {
            backward.add(0, node.value);
        }
        assertEquals(expected, forward);
        assertEquals(expected, backward);
        assertEquals(expected.size(), list.size());
    }

    @Test
    void removesHeadMiddleTailAndOnlyNode() {
        DoublyLinkedList<Integer> list = listOf(1, 2, 3, 4);
        list.remove(list.head);
        assertContents(List.of(2, 3, 4), list);
        list.remove(list.head.next);
        assertContents(List.of(2, 4), list);
        list.remove(list.tail);
        assertContents(List.of(2), list);
        list.remove(list.head);
        assertContents(List.of(), list);
        list.addLast(9);
        assertContents(List.of(9), list);
    }

    @Test
    void iteratorThrowsPastTheEnd() {
        assertThrows(NoSuchElementException.class, () -> listOf().iterator().next());
    }

    @Test
    void sortsEmptyAndSingleLists() {
        assertContents(List.of(), sort(listOf()));
        assertContents(List.of(7), sort(listOf(7)));
    }

    @Test
    void sortLeavesSourceUnchanged() {
        DoublyLinkedList<Integer> source = listOf(3, 1, 2);
        assertContents(List.of(1, 2, 3), sort(source));
        assertContents(List.of(3, 1, 2), source);
    }

    @Test
    void sortIsStable() {
        DoublyLinkedList<String> words = new DoublyLinkedList<>();
        for (String word : List.of("bb1", "a1", "bb2", "a2", "bb3")) {
            words.addLast(word);
        }
        assertContents(List.of("a1", "a2", "bb1", "bb2", "bb3"), MergeSort.sort(words, Comparator.comparing(String::length)));
    }

    @Test
    void sortAndHeapMatchLibrarySortOnRandomInput() {
        Random random = new Random(2400);
        for (int n = 0; n <= 200; n++) {
            List<Integer> expected = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                expected.add(random.nextInt(50)); // small range, so there are many duplicates
            }
            DoublyLinkedList<Integer> list = listOf(expected.toArray(new Integer[0]));
            expected.sort(null);

            assertContents(expected, sort(list));

            MinHeap<Integer> heap = new MinHeap<>(list, Comparator.naturalOrder());
            List<Integer> removed = new ArrayList<>();
            while (!heap.isEmpty()) {
                removed.add(heap.removeMin());
            }
            assertEquals(expected, removed);
        }
    }

    @Test
    void sortHandlesLargeList() {
        DoublyLinkedList<Integer> list = new DoublyLinkedList<>();
        for (int i = 100_000; i > 0; i--) {
            list.addLast(i);
        }
        DoublyLinkedList<Integer> sorted = sort(list);
        assertEquals(Integer.valueOf(1), sorted.head.value);
        assertEquals(Integer.valueOf(100_000), sorted.tail.value);
    }

    @Test
    void emptyHeapThrows() {
        MinHeap<Integer> heap = new MinHeap<>(List.<Integer>of(), Comparator.naturalOrder());
        assertThrows(NoSuchElementException.class, heap::removeMin);
    }
}
