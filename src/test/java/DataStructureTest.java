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
}
