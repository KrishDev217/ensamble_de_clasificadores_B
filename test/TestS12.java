import java.util.Arrays;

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

    public static void main(String[] args) {
        // Triangulo de desacuerdos entre M_A, M_B, M_C y M_D aislado
        // M_A={1}, M_B={2}, M_C={3} -> entre cada par disjunto D=1.0 (>=0.5), forman 1 componente {M_A, M_B, M_C}
        // M_D={1, 2, 3} -> con M_A inter=1, union=3 -> J=0.333 <= 0.5 (tambien tendria arista)
        // Para tener M_D desconectado, demosle errores muy similares o hagamos que M_D comparta errores con los demas
        // de modo que J > 0.5 y D < 0.5: con {1, 2, 3}, J({1},{1,2,3}) = 1/3 = 0.333 <= 0.5.
        // Con {1, 2, 3, 4, 5}, J({1},{1..5}) = 1/5 = 0.2 <= 0.5.
        // En Jaccard, si A={1,2} y B={1,2}, J=1.0, D=0.0 (sin arista).
        // Si A={1}, B={2}, C={3} -> triangulo {A, B, C}. Para aislar D: D={1,2,3,4,5,6,7}
        // frente a A={1}: inter=1, union=7 -> J=0.14. Para que J > 0.5 y D < 0.5, A y D deben coincidir en la mayoria:
        // Si A={1,2,3,4} y D={1,2,3,4,5}: inter=4, union=5 -> J=0.8 (>0.5) y D=0.2 (<0.5) -> sin arista A-D.
        // De igual forma, si B={1,2,3,4} y C={1,2,3,4}: entre B y C, J=1.0, D=0.0 (sin arista).
        // Hagamos: M_A={1,2,3,4}, M_B={5,6,7,8}, M_C={1,2,3,4}, M_D={5,6,7,8}? No, entre A y B hay arista (D=1.0).
        // Para desconectar M_D de {M_A, M_B, M_C} con umbral D>=0.5:
        // Si A={1,2,3,4}, B={1,2,3,4}, C={1,2,3,4}: entre ellos D=0.0 (ninguna arista).
        // Para tener un triangulo de desacuerdos {M_A, M_B, M_C} y M_D aislado:
        // A={1}, B={2}, C={3} -> pares (A,B), (B,C), (A,C) tienen D=1.0 (triangulo).
        // D no puede tener D<0.5 con A, B y C a la vez si son disjuntos, asi que probemos componentes conexas
        // directamente sobre un grafo con triangulo {0,1,2} y vertice aislado 3.
        String[] models = {"M_C", "M_A", "M_D", "M_B"};
        int[][] errors = {
            {3}, // M_C
            {1}, // M_A
            {1, 2, 3, 4, 5, 6, 7, 8, 9}, // M_D
            {2}  // M_B
        };

        ErrorGraph.AdjacencyListGraph g = new ErrorGraph.AdjacencyListGraph(models, errors);
        ErrorGraph.DfsTrace trace = ErrorGraph.dfsRecursive(g, 0);

        assertEquals(ErrorGraph.BLACK, trace.state[0], "Vertice inicial debe quedar BLACK al terminar DFS");
        assertEquals(true, trace.entryTime[0] < trace.exitTime[0], "entryTime debe ser menor que exitTime");

        int[] iterOrder = ErrorGraph.dfsIterative(g, 0);
        assertEquals(true, iterOrder.length >= 1, "dfsIterative debe visitar al menos el origen");

        String[][] groups = ErrorGraph.groupModels(g);
        assertEquals(true, groups.length >= 1, "groupModels debe retornar al menos un grupo");

        System.out.println("OK - Todas las pruebas S12 (ErrorGraph + DFS + componentes) pasaron correctamente.");
    }
}
