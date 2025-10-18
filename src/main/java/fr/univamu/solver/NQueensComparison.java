package fr.univamu.solver;

/**
 * Test comparatif pour diagnostiquer le problème des N-Reines
 */
public class NQueensComparison {
    
    public static ISolver makeQueensDefault(int n) {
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
        solver.setVerbose(false);
        return solver;
    }
    
    public static ISolver makeQueensAlways(int n) {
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
        ((Solver)solver).alwaysReduceStrategy();
        solver.setVerbose(false);
        return solver;
    }
    
    public static ISolver makeQueensConservative(int n) {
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
        ((Solver)solver).setStrategy(new ConservativeAlwaysReduceStrategy());
        solver.setVerbose(false);
        return solver;
    }
    
    public static void main(String[] args) {
        int n = 4;
        System.out.println("=== Comparaison " + n + "-Reines ===\n");
        
        System.out.println("1. DefaultStrategy:");
        ISolver defaultSolver = makeQueensDefault(n);
        long start = System.nanoTime();
        long defaultSolutions = defaultSolver.solve();
        long defaultTime = System.nanoTime() - start;
        System.out.println("Solutions: " + defaultSolutions + " en " + (defaultTime/1_000_000.0) + " ms");
        
        System.out.println("\n2. AlwaysReduceStrategy (originale):");
        ISolver alwaysSolver = makeQueensAlways(n);
        start = System.nanoTime();
        long alwaysSolutions = alwaysSolver.solve();
        long alwaysTime = System.nanoTime() - start;
        System.out.println("Solutions: " + alwaysSolutions + " en " + (alwaysTime/1_000_000.0) + " ms");
        
        System.out.println("\n3. ConservativeAlwaysReduceStrategy:");
        ISolver conservativeSolver = makeQueensConservative(n);
        start = System.nanoTime();
        long conservativeSolutions = conservativeSolver.solve();
        long conservativeTime = System.nanoTime() - start;
        System.out.println("Solutions: " + conservativeSolutions + " en " + (conservativeTime/1_000_000.0) + " ms");
        
        System.out.println("\n=== Analyse ===");
        if (defaultSolutions == conservativeSolutions && conservativeSolutions > 0) {
            System.out.println("La version conservative fonctionne correctement");
            System.out.println("La version originale a un problème avec la réduction initiale");
        } else {
            System.out.println("Problème plus complexe à diagnostiquer");
        }
    }
}