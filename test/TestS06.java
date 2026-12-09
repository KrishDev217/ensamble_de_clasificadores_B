import java.util.Arrays;

public class TestS06 {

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
        // Caso LL (insercion descendente)
        BalancedExamples.AVLTree llTree = new BalancedExamples.AVLTree();
        llTree.insert(30);
        llTree.insert(20);
        llTree.insert(10);
        assertEquals(true, llTree.isBalanced(), "AVL debe seguir balanceado tras rotacion LL");
        assertArrayEquals(new int[]{10, 20, 30}, llTree.toSortedArray(), "In-order tras LL");

        // Caso RR (insercion ascendente)
        BalancedExamples.AVLTree rrTree = new BalancedExamples.AVLTree();
        rrTree.insert(10);
        rrTree.insert(20);
        rrTree.insert(30);
        assertEquals(true, rrTree.isBalanced(), "AVL debe seguir balanceado tras rotacion RR");
        assertArrayEquals(new int[]{10, 20, 30}, rrTree.toSortedArray(), "In-order tras RR");

        // Caso LR y RL + duplicados en indexExamples
        int[] indexed = BalancedExamples.indexExamples(new int[]{50, 20, 70, 10, 25, 20, 60, 65});
        assertArrayEquals(new int[]{10, 20, 25, 50, 60, 65, 70}, indexed,
                "indexExamples debe ordenar sin duplicados");

        BalancedExamples.AVLTree mixed = new BalancedExamples.AVLTree();
        for (int x : new int[]{50, 20, 70, 10, 25, 60, 65}) {
            mixed.insert(x);
        }
        assertEquals(true, mixed.isBalanced(), "AVL balanceado tras LR y RL");
        assertEquals(true, mixed.contains(65), "Debe encontrar 65");
        assertEquals(false, mixed.contains(99), "No debe encontrar 99");

        System.out.println("OK - Todas las pruebas S06 (BalancedExamples) pasaron correctamente.");
    }
}
