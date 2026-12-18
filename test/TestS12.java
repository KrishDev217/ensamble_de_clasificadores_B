import java.util.Arrays;

/*
 * S12 - DFS (recursivo e iterativo), estados WHITE/GRAY/BLACK tiempos de entrada/salida y componentes.
 *
 * Fixture: M_A={1}, M_B={2}, M_C={3} (disjuntos entre si: desacuerdo 1.0 -> triangulo) y
 * M_D={1,2,3} (desacuerdo 2/3 con cada uno). Variando el umbral declarado cambia el grafo:
 *   umbral 0.5 -> M_D esta conectado a los tres (1 componente)
 *   umbral 0.9 -> M_D queda aislado (triangulo + 1 desconectado = 2 componentes)
 * Los nombres se pasan desordenados para comprobar tambien el orden canonico por etiqueta.
 */
public class TestS12 {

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

    private static void assertGroups(String[][] expected, String[][] actual, String msg) {
        if (!Arrays.deepEquals(expected, actual)) {
            throw new AssertionError(msg + " -> esperado: " + Arrays.deepToString(expected)
                    + ", obtenido: " + Arrays.deepToString(actual));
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

    private static ErrorGraph.AdjacencyListGraph build(double threshold) {
        String[] models = {"M_C", "M_A", "M_D", "M_B"};
        int[][] errors = {
            {3},          // M_C
            {1},          // M_A
            {1, 2, 3},    // M_D
            {2}           // M_B
        };
        return new ErrorGraph.AdjacencyListGraph(models, errors, threshold);
    }

    public static void main(String[] args) {
        // ================= Umbral 0.9: triangulo {A,B,C} + D desconectado =================
        ErrorGraph.AdjacencyListGraph g = build(0.9);
        assertEquals("M_A", g.label(0), "orden canonico por etiqueta (indice 0)");
        assertEquals("M_D", g.label(3), "orden canonico por etiqueta (indice 3)");
        assertArrayEquals(new int[]{1, 2}, g.outEdges(0), "vecinos de M_A");
        assertArrayEquals(new int[]{}, g.outEdges(3), "M_D aislado con umbral 0.9");

        ErrorGraph.DfsTrace t = ErrorGraph.dfsRecursive(g, 0);
        assertArrayEquals(new int[]{0, 1, 2}, t.order, "orden de visita DFS desde M_A");
        // Camino activo: se entra a 0, luego 1, luego 2; se sale en orden inverso (parentesis anidados).
        assertArrayEquals(new int[]{1, 2, 3, -1}, t.entryTime, "tiempos de entrada (D no alcanzado = -1)");
        assertArrayEquals(new int[]{6, 5, 4, -1}, t.exitTime, "tiempos de salida (D no alcanzado = -1)");
        assertEquals(ErrorGraph.BLACK, t.state[0], "M_A BLACK");
        assertEquals(ErrorGraph.BLACK, t.state[1], "M_B BLACK");
        assertEquals(ErrorGraph.BLACK, t.state[2], "M_C BLACK");
        assertEquals(ErrorGraph.WHITE, t.state[3], "M_D nunca visitado sigue WHITE");
        for (byte s : t.state) {
            assertEquals(true, s != ErrorGraph.GRAY, "al terminar el DFS no puede quedar ningun vertice GRAY");
        }

        // La version iterativa usa el mismo orden de vecinos: misma traza de visita.
        assertArrayEquals(t.order, ErrorGraph.dfsIterative(g, 0), "dfsIterative == dfsRecursive (orden de visita)");
        assertArrayEquals(new int[]{3}, ErrorGraph.dfsIterative(g, 3), "DFS desde el aislado solo lo visita a el");

        assertGroups(new String[][]{{"M_A", "M_B", "M_C"}, {"M_D"}}, ErrorGraph.groupModels(g),
                "componentes con umbral 0.9 (el aislado forma su propio grupo)");
        assertEquals(2, ErrorGraph.countConnectedComponents(g), "2 componentes con umbral 0.9");

        // Misma respuesta con la representacion de matriz
        ErrorGraph.AdjacencyMatrixGraph m = new ErrorGraph.AdjacencyMatrixGraph(g);
        assertArrayEquals(t.order, ErrorGraph.dfsIterative(m, 0), "DFS iterativo en matriz == lista");
        assertArrayEquals(t.order, ErrorGraph.dfsRecursive(m, 0).order, "DFS recursivo en matriz == lista");
        assertEquals(2, ErrorGraph.countConnectedComponents(m), "componentes en matriz");

        // ================= Umbral 0.5: M_D se conecta a todos =================
        ErrorGraph.AdjacencyListGraph g5 = build(0.5);
        assertGroups(new String[][]{{"M_A", "M_B", "M_C", "M_D"}}, ErrorGraph.groupModels(g5),
                "con umbral 0.5 todo queda en un solo grupo");
        assertEquals(1, ErrorGraph.countConnectedComponents(g5), "1 componente con umbral 0.5");
        assertArrayEquals(new int[]{0, 1, 2, 3}, ErrorGraph.dfsRecursive(g5, 0).order, "DFS en el grafo completo K4");
        assertArrayEquals(new int[]{0, 1, 2, 3}, ErrorGraph.dfsIterative(g5, 0), "DFS iterativo en K4");
        // Cambiar el umbral cambia la particion: si el umbral se ignorara, estas dos aserciones no podrian diferir.
        assertEquals(false, ErrorGraph.countConnectedComponents(g5) == ErrorGraph.countConnectedComponents(g),
                "variar el umbral debe cambiar el numero de componentes");

        // ================= Mutaciones sobre el grafo de 0.9 =================
        g.removeEdge(0, 1);
        assertGroups(new String[][]{{"M_A", "M_B", "M_C"}, {"M_D"}}, ErrorGraph.groupModels(g),
                "quitar una arista del triangulo no lo desconecta (sigue el camino A-C-B)");
        g.removeEdge(0, 2);
        assertGroups(new String[][]{{"M_A"}, {"M_B", "M_C"}, {"M_D"}}, ErrorGraph.groupModels(g),
                "quitar la segunda arista aisla a M_A");
        assertEquals(3, ErrorGraph.countConnectedComponents(g), "3 componentes tras dos bajas");

        // ================= Singleton, vacio, invalidos =================
        ErrorGraph.AdjacencyListGraph one = new ErrorGraph.AdjacencyListGraph(new String[]{"X"}, new int[][]{{7}});
        assertGroups(new String[][]{{"X"}}, ErrorGraph.groupModels(one), "singleton: un grupo con un modelo");
        assertArrayEquals(new int[]{0}, ErrorGraph.dfsRecursive(one, 0).order, "DFS en singleton");

        ErrorGraph.AdjacencyListGraph none = new ErrorGraph.AdjacencyListGraph(new String[0], new int[0][]);
        assertEquals(0, ErrorGraph.groupModels(none).length, "grafo vacio: sin grupos");
        assertEquals(0, ErrorGraph.countConnectedComponents(none), "grafo vacio: 0 componentes");

        assertThrows(IllegalArgumentException.class, () -> ErrorGraph.dfsRecursive(null, 0), "DFS recursivo con grafo nulo");
        assertThrows(IllegalArgumentException.class, () -> ErrorGraph.dfsIterative(null, 0), "DFS iterativo con grafo nulo");
        assertThrows(IllegalArgumentException.class, () -> ErrorGraph.groupModels(null), "groupModels con grafo nulo");
        assertThrows(IndexOutOfBoundsException.class, () -> ErrorGraph.dfsRecursive(g5, 4), "fuente fuera de rango (recursivo)");
        assertThrows(IndexOutOfBoundsException.class, () -> ErrorGraph.dfsIterative(g5, -1), "fuente negativa (iterativo)");

        System.out.println("OK - Todas las pruebas S12 (ErrorGraph + DFS + componentes) pasaron correctamente.");
    }
}
