import java.util.Iterator;
import java.util.NoSuchElementException;

//Invariants: 
// - head is null exactly when tail is null exactly when size is 0 
// - head.prev and tail.next are null
// - for every node n with a next node, n.next.prev == n
public class DoublyLinkedList<T> implements Iterable<T> {

    /// Package-private so TaskManager's index and MergeSort can work with nodes directly
    static class Node<T> {
        T value;
        Node<T> prev;
        Node<T> next;

        Node(T value) {
            this.value = value;
        }
    }

    Node<T> head;
    Node<T> tail;
    private int size;

    Node<T> addLast(T value) {
        Node<T> node = new Node<>(value);
        if (tail == null) {
            head = node;
        } else {
            tail.next = node;
            node.prev = tail;
        }
        tail = node;
        size++;
        return node;
    }

    void remove(Node<T> node) {
        if (node.prev == null) {
            head = node.next;
        } else {
            node.prev.next = node.next;
        }
        if (node.next == null) {
            tail = node.prev;
        } else {
            node.next.prev = node.prev;
        }
        node.prev = null;
        node.next = null;
        size--;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<>() {
            private Node<T> current = head;

            @Override
            public boolean hasNext() {
                return current != null;
            }

            @Override
            public T next() {
                if (current == null) {
                    throw new NoSuchElementException();
                }
                T value = current.value;
                current = current.next;
                return value;
            }
        };
    }
}
