public class TestS13 {

    private static void assertEquals(Object expected, Object actual, String msg) {
        if ((expected == null && actual != null) || (expected != null && !expected.equals(actual))) {
            throw new AssertionError(msg + " -> esperado: " + expected + ", obtenido: " + actual);
        }
    }

    private static void assertDoubleNear(double expected, double actual, double tol, String msg) {
        if (Math.abs(expected - actual) > tol) {
            throw new AssertionError(msg + " -> esperado: " + expected + ", obtenido: " + actual);
        }
    }

    public static void main(String[] args) {
        // 1. Empate 0.5 vs 0.5 con k=2 debe desempatar hacia clase 0
        int tie = EnsembleRun.VoteEngine.predictSample(new int[]{1, 0}, new double[]{0.5, 0.5});
        assertEquals(0, tie, "Empate 0.5 vs 0.5 debe ganar clase 0");

        // 2. Voto uniforme sobre 3 modelos (pesos 1/3)
        int[][] threeModels = {
            {1, 0, 1},
            {0, 0, 1},
            {1, 1, 0}
        };
        int[] uni = EnsembleRun.VoteEngine.uniformVote(threeModels);
        assertEquals(1, uni[0], "Muestra 0 -> clase 1");
        assertEquals(0, uni[1], "Muestra 1 -> clase 0");
        assertEquals(1, uni[2], "Muestra 2 -> clase 1");

        // 3. Macro-F1 con denominador 0 -> aporte 0.0 en clases sin soporte
        double f1Zero = EnsembleRun.macroF1(new int[]{0, 0}, new int[]{0, 0}, 3);
        assertDoubleNear(1.0 / 3.0, f1Zero, 1e-9, "Macro-F1 con denominador 0 debe dar 0.0 en esas clases");

        // 4. freezeSelection con SHA-256 e invarianza ante permutacion de test
        EnsembleRun.FrozenSelection frozen = EnsembleRun.freezeSelection(
                new String[]{"M_A", "M_B"},
                new double[]{0.5, 0.5},
                "k2_val_macro_f1"
        );
        assertEquals(64, frozen.sha256.length(), "Hash SHA-256 hex debe tener 64 caracteres");

        String[] allModels = {"M_A", "M_B", "M_C"};
        int[][] testPredsOrig = {
            {0, 1, 1, 0},
            {1, 1, 0, 0},
            {1, 0, 1, 1}
        };
        int[] testLabelsOrig = {0, 1, 0, 0};

        // Permutar test: [3, 1, 0, 2]
        int[] perm = {3, 1, 0, 2};
        int[][] testPredsPerm = new int[3][4];
        int[] testLabelsPerm = new int[4];
        for (int i = 0; i < perm.length; i++) {
            testLabelsPerm[i] = testLabelsOrig[perm[i]];
            for (int m = 0; m < 3; m++) {
                testPredsPerm[m][i] = testPredsOrig[m][perm[i]];
            }
        }

        double scoreOrig = EnsembleRun.evaluateFrozenOnTest(frozen, allModels, testPredsOrig, testLabelsOrig, 2);
        double scorePerm = EnsembleRun.evaluateFrozenOnTest(frozen, allModels, testPredsPerm, testLabelsPerm, 2);
        assertDoubleNear(scoreOrig, scorePerm, 1e-9, "Permutar test no altera la evaluacion congelada");

        System.out.println("OK - Todas las pruebas S13 (EnsembleRun + VoteEngine) pasaron correctamente.");
    }
}