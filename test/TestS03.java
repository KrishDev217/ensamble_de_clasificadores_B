import java.util.Arrays;
import java.util.NoSuchElementException;

public class TestS03 {

    private static void assertEquals(Object expected, Object actual, String msg) {
        if ((expected == null && actual != null) || (expected != null && !expected.equals(actual))) {
            throw new AssertionError(msg + " -> esperado: " + expected + ", obtenido: " + actual);
        }
    }

    private static void assertArrayEquals(int[] expected, int[] actual, String msg) {
        if (!Arrays.equals(expected, actual)) {
            throw new AssertionError(msg + " -> esperado: " + Arrays.toString(expected)
                    + ", obtenido: " + Arrays.toString(actual));
        }
    }

    public static void main(String[] args) {
        // 1. Prueba Pila LIFO enlazada
        VoteQueue.LinkedStack stack = new VoteQueue.LinkedStack();
        assertEquals(true, stack.isEmpty(), "La pila debe iniciar vacía");
        stack.push(100);
        stack.push(200);
        stack.push(300);
        assertEquals(3, stack.size(), "Tamaño de pila tras 3 push");
        assertEquals(300, stack.peek(), "Peek debe ver el último en entrar");
        assertEquals(300, stack.pop(), "Primer pop LIFO");
        assertEquals(200, stack.pop(), "Segundo pop LIFO");
        assertEquals(100, stack.pop(), "Tercer pop LIFO");
        assertEquals(true, stack.isEmpty(), "La pila debe quedar vacía");

        // 2. Prueba Cola FIFO circular con envoltura y resize
        VoteQueue.ArrayQueue q = new VoteQueue.ArrayQueue(4);
        q.add(10);
        q.add(20);
        q.add(30);
        assertEquals(10, q.remove(), "FIFO debe sacar primero el 10");
        q.add(40);
        q.add(50); // j ya avanzó, aquí envuelve el índice circular
        q.add(60); // obliga a hacer resize manteniendo orden lógico
        assertEquals("[20, 30, 40, 50, 60] j=0 capacidad=8", q.logicalView(), "Vista tras wrap + resize");

        // 3. Prueba Deque (extremos frente y final)
        q.addFirst(5);
        assertEquals(5, q.peek(), "addFirst coloca 5 al frente");
        assertEquals(60, q.peekLast(), "peekLast ve el 60 al final");
        assertEquals(60, q.removeLast(), "removeLast retira el 60");
        assertEquals(5, q.remove(), "remove retira el 5 del frente");

        // 4. Prueba excepción en estructura vacía
        boolean threw = false;
        try {
            stack.pop();
        } catch (NoSuchElementException e) {
            threw = true;
        }
        assertEquals(true, threw, "pop() en pila vacía debe lanzar NoSuchElementException");

        // 5. Prueba processBatch (FIFO vs traza invertida LIFO)
        int[] lote = {1, 2, 3, 4, 5};
        assertArrayEquals(new int[]{1, 2, 3, 4, 5}, VoteQueue.processBatch(lote, false), "Batch FIFO");
        assertArrayEquals(new int[]{5, 4, 3, 2, 1}, VoteQueue.processBatch(lote, true), "Batch LIFO");

        System.out.println("OK - Todas las pruebas S03 (VoteQueue) pasaron correctamente.");
    }
}