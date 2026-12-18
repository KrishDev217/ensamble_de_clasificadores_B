/*
 * Prueba unitaria completa para JaccardComparator (contrato 12.5 + ModelAgenda).
 * Compilar y ejecutar desde la raiz del proyecto:
 *   bash test.sh --case X01   (o a mano:)
 *   javac -encoding UTF-8 -d build src/ModelAgenda.java src/OddSketch.java src/JaccardComparator.java test/TestJaccardComparator.java
 *   java -cp build TestJaccardComparator
 */
import java.util.Arrays;

public class TestJaccardComparator {

    private static OddSketch.Config cfg(int nBits) {
        // Orden del constructor: Config(k, nBits, seed, maxFill); maxFill debe ser < 0.5
        return new OddSketch.Config(1, nBits, 42L, 0.45);
    }

    private static void assertEquals(Object expected, Object actual, String msg) {
        if ((expected == null && actual != null) || (expected != null && !expected.equals(actual))) {
            throw new AssertionError(msg + " -> esperado: " + expected + ", obtenido: " + actual);
        }
    }

    private static void assertTrue(boolean cond, String msg) {
        if (!cond) {
            throw new AssertionError("Fallo asercion: " + msg);
        }
    }

    private static void assertNear(double expected, double actual, double tol, String msg) {
        if (Math.abs(expected - actual) > tol) {
            throw new AssertionError(msg + " -> esperado: " + expected + ", obtenido: " + actual);
        }
    }

    public static void main(String[] args) {
        // 1. normalize: ordena y elimina duplicados
        int[] norm = JaccardComparator.normalize(new int[]{5, 1, 5, 3, 1, 2});
        assertTrue(Arrays.equals(new int[]{1, 2, 3, 5}, norm), "normalize debe ordenar y deduplicar");

        // 2. exactJaccard: casos base (contrato 9)
        long[] ops = new long[1];
        assertNear(1.0, JaccardComparator.exactJaccard(new int[]{}, new int[]{}, ops), 1e-12,
                "Ambos vacios -> 1.0");
        assertNear(0.0, JaccardComparator.exactJaccard(new int[]{1, 2}, new int[]{}, ops), 1e-12,
                "Uno vacio -> 0.0");
        assertNear(0.0, JaccardComparator.exactJaccard(new int[]{1, 2}, new int[]{3, 4}, ops), 1e-12,
                "Disjuntos -> 0.0");
        assertNear(0.5, JaccardComparator.exactJaccard(new int[]{1, 2, 3}, new int[]{2, 3, 4}, ops), 1e-12,
                "Solapamiento 2/4 -> 0.5");
        assertTrue(ops[0] > 0, "ops debe acumular pasos de mezcla");

        // 3. compare con un modelo vacio: orden canonico de pares y Motivo.VACIO
        String[] names = {"M_B", "M_A", "M_C"};
        int[][] errors = {
            {1, 2, 3, 4}, // M_B
            {},           // M_A
            {1, 2, 5, 6}  // M_C
        };
        JaccardComparator.Resultado r128 = JaccardComparator.compare(names, errors, cfg(128), 0.25);

        assertEquals(3, r128.pares.length, "3 modelos deben generar 3 pares");
        assertEquals("M_A;M_B", r128.pares[0].id, "Primer par en orden lexicografico");
        assertEquals(JaccardComparator.Motivo.VACIO, r128.pares[0].motivo, "M_A;M_B debe ser VACIO");
        assertTrue(Double.isNaN(r128.pares[0].estimadoOriginal), "VACIO debe tener estimadoOriginal NaN");
        assertNear(0.0, r128.pares[0].valorFinal, 1e-12, "VACIO debe usar respaldo exacto 0.0");
        assertEquals(JaccardComparator.Motivo.VACIO, r128.pares[1].motivo, "M_A;M_C debe ser VACIO");
        assertTrue(r128.respaldos >= 2, "Debe contabilizar al menos 2 respaldos por VACIO");
        assertEquals(128, r128.espacioSketchBits, "espacioSketchBits debe ser 128");

        // 4. compare 128 vs 512 bits en escenario normal (sin vacios)
        int[] e1 = new int[40];
        int[] e2 = new int[40];
        for (int i = 0; i < 40; i++) {
            e1[i] = i;
            e2[i] = i + 20; // exacto = 20 / 60 = 1/3
        }
        String[] pairNames = {"M1", "M2"};
        int[][] pairErrors = {e1, e2};

        JaccardComparator.Resultado res128 = JaccardComparator.compare(pairNames, pairErrors, cfg(128), 0.5);
        JaccardComparator.Resultado res512 = JaccardComparator.compare(pairNames, pairErrors, cfg(512), 0.5);

        assertEquals(1, res128.pares.length, "2 modelos -> 1 par (128 bits)");
        assertEquals(1, res512.pares.length, "2 modelos -> 1 par (512 bits)");
        assertNear(1.0 / 3.0, res128.pares[0].exacto, 1e-9, "Jaccard exacto 128 bits");
        assertNear(1.0 / 3.0, res512.pares[0].exacto, 1e-9, "Jaccard exacto 512 bits");
        assertEquals(512, res512.espacioSketchBits, "espacioSketchBits debe ser 512");
        assertTrue(res128.maeFinal >= 0.0 && res128.maeFinal <= 1.0, "maeFinal 128 bits en rango");
        assertTrue(res512.maeFinal >= 0.0 && res512.maeFinal <= 1.0, "maeFinal 512 bits en rango");

        // 5. rankPairs y cambiosRanking usando ModelAgenda
        String[] ids = {"M_A;M_B", "M_A;M_C", "M_B;M_C"};
        double[] div1 = {0.8, 0.2, 0.5};
        double[] f1 = {0.7, 0.9, 0.8};
        String[] rank1 = JaccardComparator.rankPairs(ids, div1, f1);
        assertEquals("M_A;M_B", rank1[0], "Mayor diversidad primero");
        assertEquals("M_B;M_C", rank1[1], "Segunda diversidad");
        assertEquals("M_A;M_C", rank1[2], "Menor diversidad ultimo");

        double[] div2 = {0.2, 0.8, 0.5};
        String[] rank2 = JaccardComparator.rankPairs(ids, div2, f1);
        assertEquals(2, JaccardComparator.cambiosRanking(rank1, rank2), "2 cambios al invertir extremos");

        // 6. Validacion de errores de entrada
        boolean threw = false;
        try {
            JaccardComparator.cambiosRanking(new String[]{"A"}, new String[]{"A", "B"});
        } catch (IllegalArgumentException expected) {
            threw = true;
        }
        assertTrue(threw, "cambiosRanking debe rechazar longitudes distintas");

        System.out.println("OK - TestJaccardComparator completo aprobado.");
    }
}