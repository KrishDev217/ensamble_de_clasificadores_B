import java.util.Arrays;
import java.util.NoSuchElementException;

// 1. Pila LIFO enlazada
public class VoteQueue {
    // 1. Pila LIFO enlazada
    public static class LinkedStack {
        static class Node {
            int x;
            Node next;

            Node(int x, Node next) {
                this.x = x;
                this.next = next;
            }
        }

        private Node head;
        private int size;

        public void push(int x) {
            head = new Node(x, head);
            size++;
        }

        public int pop() {
            if (size == 0) {
                throw new NoSuchElementException("pila vacia");
            }
            int x = head.x;
            head = head.next;
            size--;
            return x;
        }

        public int peek() {
            if (size == 0) {
                throw new NoSuchElementException("pila vacia");
            }
            return head.x;
        }

        public boolean isEmpty() {
            return size == 0;
        }

        public int size() {
            return size;
        }
    }

    // 2. Cola FIFO circular (con apoyo de extremos tipo Deque)
    public static class ArrayQueue {
        private Integer[] a;
        private int j;
        private int n;

        public ArrayQueue(int initialCapacity) {
        if (initialCapacity < 1) {
            throw new IllegalArgumentException("La capacidad inicial debe ser >= 1");
        }
        this.a = new Integer[initialCapacity];
    }

        public int size() {
            return n;
        }

        public boolean isEmpty() {
            return n == 0;
        }

        public Integer peek() {
            return n == 0 ? null : a[j];
        }

        public Integer peekLast() {
            if (n == 0) return null;
            return a[(j + n - 1) % a.length];
        }

        private void resize() {
            Integer[] b = new Integer[Math.max(1, 2 * n)];
            for (int k = 0; k < n; k++) {
                b[k] = a[(j + k) % a.length];
            }
            a = b;
            j = 0;
        }

        public boolean add(Integer x) {
            if (n + 1 > a.length) {
                resize();
            }
            a[(j + n) % a.length] = x;
            n++;
            return true;
        }

        // Inserción por el frente (operación Deque)
        public void addFirst(Integer x) {
            if (n + 1 > a.length) {
                resize();
            }
            j = (j - 1 + a.length) % a.length;
            a[j] = x;
            n++;
        }

        public Integer remove() {
            if (n == 0) {
                throw new NoSuchElementException("cola vacia");
            }
            Integer x = a[j];
            a[j] = null;
            j = (j + 1) % a.length;
            n--;
            if (a.length >= 3 * n) {
                resize();
            }
            return x;
        }

        // Retiro por el final (operación Deque)
        public Integer removeLast() {
            if (n == 0) {
                throw new NoSuchElementException("cola vacia");
            }
            int lastIdx = (j + n - 1) % a.length;
            Integer x = a[lastIdx];
            a[lastIdx] = null;
            n--;
            if (a.length >= 3 * n) {
                resize();
            }
            return x;
        }

        public String logicalView() {
            Integer[] view = new Integer[n];
            for (int k = 0; k < n; k++) {
                view[k] = a[(j + k) % a.length];
            }
            return Arrays.toString(view) + " j=" + j + " capacidad=" + a.length;
        }
    }
// 3. Operación del contrato S03
public static int[] processBatch(int[] items, boolean reverseTrace) {
        if (items == null) {
            throw new IllegalArgumentException("items no puede ser nulo");
        }

        ArrayQueue queue = new ArrayQueue(Math.max(1, items.length));
        for (int item : items) {
            queue.add(item);
        }

        int[] ordered = new int[items.length];
        LinkedStack stack = new LinkedStack();

        for (int i = 0; i < items.length; i++) {
            int val = queue.remove();
            ordered[i] = val;
            if (reverseTrace) {
                stack.push(val);
            }
        }

        if (!reverseTrace) {
            return ordered;
        }

        int[] reversed = new int[ordered.length];
        int idx = 0;
        while (!stack.isEmpty()) {
            reversed[idx++] = stack.pop();
        }
        return reversed;
    }
}