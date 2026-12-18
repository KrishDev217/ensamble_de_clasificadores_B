import java.util.Arrays;

/*
 * S11 - Grafo no dirigido de desacuerdo y BFS (ErrorGraph).
 * Cubre: lista y matriz de adyacencia con las mismas relaciones, BFS con distancia 0 en la fuente
 * y -1 en inalcanzables, caminos multiples al mismo modelo, mutaciones y entradas invalidas.
 * Cada asercion dice que defecto detectaria.
 */
public class TestS11 {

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

    private static void assertDoubleNear(double expected, double actual, double tol, String msg) {
        if (Math.abs(expected - actual) > tol) {
            throw new AssertionError(msg + " -> esperado: " + expected + ", obtenido: " + actual);
        }
    }

    private static void assertThrows(Class<? extends Throwable> type, Runnable r, String msg) {
        try {
            r.run();
        } catch (Throwable t) {
            if (type.isInstance(t)) return;
            throw new AssertionError(msg + " -> se esperaba " + type.getSimpleName()
                    + " pero fue " + t.getClass().getSimpleName());
        }
        throw new AssertionError(msg + " -> se esperaba " + type.getSimpleName() + " y no hubo excepcion");
    }

    // Grafo de lista SIN aristas: todos los modelos con el mismo conjunto de errores (desacuerdo 0)
    private static ErrorGraph.AdjacencyListGraph edgelessList(int n) {
        String[] names = new String[n];
        int[][] errors = new int[n][];
        for (int i = 0; i < n; i++) {
            names[i] = "M" + i;
            errors[i] = new int[]{1, 2};
        }
        return new ErrorGraph.AdjacencyListGraph(names, errors);
    }

    private static void addBoth(ErrorGraph.Graph a, ErrorGraph.Graph b, int u, int v) {
        a.addEdge(u, v);
        b.addEdge(u, v);
    }

    private static void sameRelations(ErrorGraph.Graph a, ErrorGraph.Graph b, String msg) {
        assertEquals(a.nVertices(), b.nVertices(), msg + ": nVertices");
        for (int u = 0; u < a.nVertices(); u++) {
            assertArrayEquals(a.outEdges(u), b.outEdges(u), msg + ": outEdges(" + u + ") mismo orden de vecinos");
            assertEquals(a.outDegree(u), b.outDegree(u), msg + ": outDegree(" + u + ")");
            for (int v = 0; v < a.nVertices(); v++) {
                assertEquals(a.hasEdge(u, v), b.hasEdge(u, v), msg + ": hasEdge(" + u + "," + v + ")");
                assertEquals(a.hasEdge(u, v), a.hasEdge(v, u), msg + ": simetria (no dirigido)");
            }
        }
    }

    public static void main(String[] args) {
        // ---- Caso 1 (enunciado): 4 modelos, M3 aislado, dos caminos de M0 a M2 (directo y por M1)
        ErrorGraph.AdjacencyListGraph list = edgelessList(4);
        ErrorGraph.AdjacencyMatrixGraph mat = new ErrorGraph.AdjacencyMatrixGraph(4);
        addBoth(list, mat, 0, 1);
        addBoth(list, mat, 0, 2);
        addBoth(list, mat, 1, 2);
        sameRelations(list, mat, "caso 1");
        assertArrayEquals(new int[]{1, 2}, list.outEdges(0), "vecinos de 0 en orden ascendente");
        assertArrayEquals(new int[]{}, list.outEdges(3), "el aislado no tiene vecinos");
        assertEquals(0, mat.outDegree(3), "grado del aislado");
        // Si BFS no distinguiera el inalcanzable (dist 0 por defecto) o contara dos veces el vertice 2,
        // este vector no coincidiria.
        assertArrayEquals(new int[]{0, 1, 1, -1}, ErrorGraph.bfsDistances(list, 0), "BFS lista desde 0");
        assertArrayEquals(new int[]{0, 1, 1, -1}, ErrorGraph.bfsDistances(mat, 0), "BFS matriz desde 0");
        assertArrayEquals(new int[]{-1, -1, -1, 0}, ErrorGraph.bfsDistances(list, 3), "desde el aislado: fuente 0, resto -1");

        // ---- Caso 2: rombo 0-1, 0-2, 1-3, 2-3 y un aislado (dos caminos minimos al mismo modelo 3)
        ErrorGraph.AdjacencyListGraph l2 = edgelessList(5);
        ErrorGraph.AdjacencyMatrixGraph m2 = new ErrorGraph.AdjacencyMatrixGraph(5);
        addBoth(l2, m2, 0, 1);
        addBoth(l2, m2, 0, 2);
        addBoth(l2, m2, 1, 3);
        addBoth(l2, m2, 2, 3);
        sameRelations(l2, m2, "caso 2");
        assertArrayEquals(new int[]{0, 1, 1, 2, -1}, ErrorGraph.bfsDistances(l2, 0), "rombo desde 0");
        assertArrayEquals(new int[]{2, 1, 1, 0, -1}, ErrorGraph.bfsDistances(m2, 3), "rombo desde 3");

        // ---- Caso 3: camino 0-1-2-3-4 con atajo 0-4. BFS debe dar distancia MINIMA (4 -> 1), no la de un DFS (4)
        ErrorGraph.AdjacencyListGraph l3 = edgelessList(5);
        ErrorGraph.AdjacencyMatrixGraph m3 = new ErrorGraph.AdjacencyMatrixGraph(5);
        addBoth(l3, m3, 0, 1);
        addBoth(l3, m3, 1, 2);
        addBoth(l3, m3, 2, 3);
        addBoth(l3, m3, 3, 4);
        addBoth(l3, m3, 0, 4);
        assertArrayEquals(new int[]{0, 1, 2, 2, 1}, ErrorGraph.bfsDistances(l3, 0), "atajo: distancias minimas (lista)");
        assertArrayEquals(new int[]{0, 1, 2, 2, 1}, ErrorGraph.bfsDistances(m3, 0), "atajo: distancias minimas (matriz)");

        // ---- Mutaciones: removeEdge en ambos sentidos, ausente = no-op, duplicado idempotente, lazo ignorado
        l3.removeEdge(0, 4);
        m3.removeEdge(4, 0); // orientacion contraria a como se agrego
        assertEquals(false, l3.hasEdge(4, 0), "tras removeEdge(0,4) no queda 4->0 en la lista");
        assertEquals(false, m3.hasEdge(0, 4), "tras removeEdge(4,0) no queda 0->4 en la matriz");
        sameRelations(l3, m3, "tras quitar el atajo");
        assertArrayEquals(new int[]{0, 1, 2, 3, 4}, ErrorGraph.bfsDistances(l3, 0), "sin atajo, distancia 4 al final");
        int degBefore = l3.outDegree(1);
        l3.removeEdge(1, 4); // arista inexistente
        m3.removeEdge(1, 4);
        l3.addEdge(1, 2);    // duplicado
        m3.addEdge(2, 1);
        l3.addEdge(1, 1);    // lazo
        m3.addEdge(1, 1);
        assertEquals(degBefore, l3.outDegree(1), "quitar ausente / duplicar / lazo no cambia el grado (lista)");
        assertEquals(degBefore, m3.outDegree(1), "quitar ausente / duplicar / lazo no cambia el grado (matriz)");
        sameRelations(l3, m3, "tras no-ops");

        // ---- Completo K6: todos a distancia 1 (un marcado fuera de lugar duplicaria o cambiaria distancias)
        ErrorGraph.AdjacencyListGraph lk = edgelessList(6);
        ErrorGraph.AdjacencyMatrixGraph mk = new ErrorGraph.AdjacencyMatrixGraph(6);
        for (int u = 0; u < 6; u++) {
            for (int v = u + 1; v < 6; v++) addBoth(lk, mk, u, v);
        }
        sameRelations(lk, mk, "K6");
        assertArrayEquals(new int[]{0, 1, 1, 1, 1, 1}, ErrorGraph.bfsDistances(lk, 0), "K6 desde 0");
        assertArrayEquals(new int[]{1, 1, 1, 0, 1, 1}, ErrorGraph.bfsDistances(mk, 3), "K6 desde 3");

        // ---- Matriz construida desde la lista conserva exactamente las mismas relaciones
        ErrorGraph.AdjacencyMatrixGraph fromList = new ErrorGraph.AdjacencyMatrixGraph(l2);
        sameRelations(l2, fromList, "matriz desde lista");

        // ---- Singleton y vacio
        ErrorGraph.AdjacencyMatrixGraph single = new ErrorGraph.AdjacencyMatrixGraph(1);
        assertArrayEquals(new int[]{0}, ErrorGraph.bfsDistances(single, 0), "singleton");
        ErrorGraph.AdjacencyMatrixGraph empty = new ErrorGraph.AdjacencyMatrixGraph(0);
        assertEquals(0, empty.nVertices(), "grafo vacio");
        assertThrows(IndexOutOfBoundsException.class, () -> ErrorGraph.bfsDistances(empty, 0), "BFS en grafo vacio");

        // ---- Entradas invalidas
        assertThrows(IllegalArgumentException.class, () -> ErrorGraph.bfsDistances(null, 0), "grafo nulo");
        assertThrows(IndexOutOfBoundsException.class, () -> ErrorGraph.bfsDistances(list, -1), "fuente negativa");
        assertThrows(IndexOutOfBoundsException.class, () -> ErrorGraph.bfsDistances(mat, 4), "fuente == n");
        assertThrows(IndexOutOfBoundsException.class, () -> list.hasEdge(-1, 0), "hasEdge fuera de rango (lista)");
        assertThrows(IndexOutOfBoundsException.class, () -> mat.addEdge(0, 9), "addEdge fuera de rango (matriz)");
        assertThrows(IndexOutOfBoundsException.class, () -> list.outEdges(5), "outEdges fuera de rango");
        assertThrows(IllegalArgumentException.class, () -> new ErrorGraph.AdjacencyMatrixGraph(-1), "vertices negativos");
        assertThrows(IllegalArgumentException.class,
                () -> new ErrorGraph.AdjacencyListGraph(new String[]{"A"}, new int[][]{{1}, {2}}),
                "modelos y conjuntos de distinto largo");

        // ---- Umbral de desacuerdo (1 - Jaccard >= umbral) y frontera exacta
        String[] names = {"M_A", "M_B"};
        int[][] errs = {{1}, {1, 2}}; // J = 1/2, desacuerdo exacto 0.5
        assertEquals(true, new ErrorGraph.AdjacencyListGraph(names, errs, 0.5).hasEdge(0, 1),
                "desacuerdo == umbral produce arista");
        assertEquals(false, new ErrorGraph.AdjacencyListGraph(names, errs, 0.51).hasEdge(0, 1),
                "desacuerdo < umbral no produce arista");
        assertEquals(true, new ErrorGraph.AdjacencyListGraph(names, errs).hasEdge(0, 1),
                "el constructor sin umbral usa DEFAULT_THRESHOLD = 0.5");
        assertThrows(IllegalArgumentException.class, () -> new ErrorGraph.AdjacencyListGraph(names, errs, 0.0), "umbral 0");
        assertThrows(IllegalArgumentException.class, () -> new ErrorGraph.AdjacencyListGraph(names, errs, 1.5), "umbral > 1");
        assertThrows(IllegalArgumentException.class, () -> new ErrorGraph.AdjacencyListGraph(names, errs, Double.NaN), "umbral NaN");

        // ---- measureDiversity: casos de borde de los conjuntos de error
        assertDoubleNear(0.0, ErrorGraph.measureDiversity(new int[]{1, 2}, new int[]{1, 2}), 1e-12, "iguales -> 0");
        assertDoubleNear(1.0, ErrorGraph.measureDiversity(new int[]{1}, new int[]{2}), 1e-12, "disjuntos -> 1");
        assertDoubleNear(0.0, ErrorGraph.measureDiversity(new int[]{}, new int[]{}), 1e-12, "dos vacios -> 0 (J=1 por contrato)");
        assertDoubleNear(1.0, ErrorGraph.measureDiversity(new int[]{}, new int[]{3}), 1e-12, "vacio vs no vacio -> 1");
        assertDoubleNear(0.0, ErrorGraph.measureDiversity(new int[]{1, 1, 2}, new int[]{2, 1}), 1e-12, "duplicados y orden no cuentan");
        assertDoubleNear(0.5, ErrorGraph.measureDiversity(new int[]{1}, new int[]{1, 2}), 1e-12, "1 de 2 en comun -> 0.5");
        assertThrows(IllegalArgumentException.class, () -> ErrorGraph.measureDiversity(null, new int[]{1}), "conjunto nulo");

        System.out.println("OK - Todas las pruebas S11 (ErrorGraph: lista/matriz + BFS) pasaron correctamente.");
    }
}
