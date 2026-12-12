import java.util.Comparator;

// Stable merge sort for linked lists
public final class MergeSort {
    private MergeSort() {
    }

    // returns a new sorted list while keeping the original list unchanged 
    public static <T> DoublyLinkedList<T> sort(DoublyLinkedList<T> source, Comparator<? super T> order) {
        DoublyLinkedList<T> result = new DoublyLinkedList<>();
        for (T value : source) {
            result.addLast(value);
        }
        result.head = sortNodes(result.head, order);
        DoublyLinkedList.Node<T> previous = null;
        for (DoublyLinkedList.Node<T> node = result.head; node != null; node = node.next) {
            node.prev = previous;
            previous = node;
        }
        result.tail = previous;
        return result;
    }

    private static <T> DoublyLinkedList.Node<T> sortNodes(DoublyLinkedList.Node<T> head, Comparator<? super T> order) {
        if (head == null || head.next == null) {
            return head;
        }
        DoublyLinkedList.Node<T> rightHalf = splitAfterMiddle(head);
        return merge(sortNodes(head, order), sortNodes(rightHalf, order), order);
    }

    private static <T> DoublyLinkedList.Node<T> splitAfterMiddle(DoublyLinkedList.Node<T> head) {
        DoublyLinkedList.Node<T> slow = head;
        DoublyLinkedList.Node<T> fast = head.next; //fast moves two nodes per step of slow
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
        }
        DoublyLinkedList.Node<T> secondHalf = slow.next;
        slow.next = null;
        return secondHalf;
    }

    private static <T> DoublyLinkedList.Node<T> merge(DoublyLinkedList.Node<T> left, DoublyLinkedList.Node<T> right, Comparator<? super T> order) {
        DoublyLinkedList.Node<T> dummy = new DoublyLinkedList.Node<>(null);
        DoublyLinkedList.Node<T> last = dummy;
        while (left != null && right != null) {
            // on a tie it takes the left node, which is what makes the sort stable
            if (order.compare(left.value, right.value) <= 0) {
                last.next = left;
                left = left.next;
            } else {
                last.next = right;
                right = right.next;
            }
            last = last.next;
        }
        last.next = left != null ? left : right;
        return dummy.next;
    }
}
