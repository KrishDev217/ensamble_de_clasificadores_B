import java.util.NoSuchElementException;

public class TestS07 {

    private static void assertEquals(Object expected, Object actual, String msg) {
        if ((expected == null && actual != null) || (expected != null && !expected.equals(actual))) {
            throw new AssertionError(msg + " -> esperado: " + expected + ", obtenido: " + actual);
        }
    }

    public static void main(String[] args) {
        // 1. Inserciones con bubbleUp y extraccion ordenada
        ModelAgenda.BinaryHeap heap = new ModelAgenda.BinaryHeap();
        heap.add(new ModelAgenda.Candidate("M1+M3", 0.70, 0.85));
        heap.add(new ModelAgenda.Candidate("M2+M4", 0.85, 0.78));
        heap.add(new ModelAgenda.Candidate("M1+M2", 0.85, 0.90));
        heap.add(new ModelAgenda.Candidate("M1+M4", 0.85, 0.90));

        assertEquals("M1+M2", heap.peek().pairId, "Peek debe mostrar el mejor candidato");
        assertEquals("M1+M2", ModelAgenda.takeCandidate(heap).pairId, "1ro: mayor div y mayor F1");
        assertEquals("M1+M4", ModelAgenda.takeCandidate(heap).pairId, "2do: desempate lexicografico");
        assertEquals("M2+M4", ModelAgenda.takeCandidate(heap).pairId, "3ro: mayor div que M1+M3");
        assertEquals("M1+M3", ModelAgenda.takeCandidate(heap).pairId, "4to: menor diversidad");
        assertEquals(true, heap.isEmpty(), "Heap debe quedar vacio");

        // 2. Construccion en O(n) con heapify
        ModelAgenda.Candidate[] initial = {
            new ModelAgenda.Candidate("P_B", 0.50, 0.80),
            new ModelAgenda.Candidate("P_A", 0.91, 0.72),
            new ModelAgenda.Candidate("P_C", 0.75, 0.89)
        };
        ModelAgenda.BinaryHeap fromArray = new ModelAgenda.BinaryHeap(initial);
        assertEquals("P_A", ModelAgenda.takeCandidate(fromArray).pairId, "heapify debe extraer primero P_A");

        // 3. Excepcion al extraer de heap vacio
        boolean threw = false;
        try {
            ModelAgenda.takeCandidate(heap);
        } catch (NoSuchElementException e) {
            threw = true;
        }
        assertEquals(true, threw, "Extraer de heap vacio debe lanzar NoSuchElementException");

        System.out.println("OK - Todas las pruebas S07 (ModelAgenda) pasaron correctamente.");
    }
}