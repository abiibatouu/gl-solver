package fr.univamu.solver;

public class NQueensRunner {

    public static ISolver makeQueens(int n) {
        ISolver solver = new Solver();
        var queens = new Variable[n];
        var diagonals1 = new Variable[n];
        var diagonals2 = new Variable[n];
        for (int i = 0; i < n; i++) {
            queens[i] = solver.newVar("R" + i, 1, n);
            diagonals1[i] = solver.expression(queens[i], "+", i);
            diagonals2[i] = solver.expression(queens[i], "-", i);
        }
        solver.addAllDiffRelation(queens);
        solver.addAllDiffRelation(diagonals1);
        solver.addAllDiffRelation(diagonals2);
        ((Solver) solver).alwaysReduceStrategy();
        solver.setVerbose(false);
        return solver;
    }

    public static void main(String[] args) {
        int n = 8;
        System.out.println("Lancement du test N-Reines pour n=" + n);
        ISolver solver = makeQueens(n);
        long solutions = solver.solve();
        System.out.println("Résultats: " + solutions + " solutions trouvées");
        System.out.println("Vérifications: " + ((Solver) solver).getVerificationCount());
    }
}
