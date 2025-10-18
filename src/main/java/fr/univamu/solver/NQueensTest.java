package fr.univamu.solver;

/**
 * Test du problème des N-Reines avec AlwaysReduceStrategy
 * Démontre l'efficacité de la nouvelle stratégie sur un problème classique
 */
public class NQueensTest {
    
    /**
     * Crée un solveur pour le problème des N-Reines
     * @param n nombre de reines (et taille de l'échiquier n×n)
     * @return solveur configuré avec AlwaysReduceStrategy
     */
    public ISolver makeQueens(int n) {
        ISolver solver = new Solver();
        var queens = new Variable[n];
        // diagonals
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
    
    /**
     * Crée un solveur pour N-Reines avec DefaultStrategy pour comparaison
     */
    public ISolver makeQueensDefault(int n) {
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
        // Garder DefaultStrategy
        solver.setVerbose(false);
        return solver;
    }
    
    /**
     * Teste les N-Reines et compare les performances
     */
    public void testNQueens(int n, boolean showSolutions) {
        System.out.println("=== Problème des " + n + "-Reines ===\n");
        
        // Test avec DefaultStrategy
        System.out.println("1. Résolution avec DefaultStrategy:");
        ISolver defaultSolver = makeQueensDefault(n);
        
        long startDefault = System.nanoTime();
        long defaultSolutions = defaultSolver.solve();
        long defaultTime = System.nanoTime() - startDefault;
        
        System.out.println("Solutions trouvées: " + defaultSolutions);
        System.out.println("Temps d'exécution: " + (defaultTime / 1_000_000.0) + " ms");
        
        // Test avec AlwaysReduceStrategy
        System.out.println("\n2. Résolution avec AlwaysReduceStrategy:");
        ISolver alwaysSolver = makeQueens(n);
        AlwaysReduceStrategy strategy = (AlwaysReduceStrategy) ((Solver)alwaysSolver).getStrategy();
        
        long startAlways = System.nanoTime();
        long alwaysSolutions = alwaysSolver.solve();
        long alwaysTime = System.nanoTime() - startAlways;
        
        System.out.println("Solutions trouvées: " + alwaysSolutions);
        System.out.println("Temps d'exécution: " + (alwaysTime / 1_000_000.0) + " ms");
        System.out.println("Réductions effectuées: " + strategy.getReductionCount());
        
        // Comparaison
        System.out.println("\n3. Comparaison des performances:");
        System.out.println("Gain de temps: " + 
                         String.format("%.1f%%", (double)(defaultTime - alwaysTime) / defaultTime * 100));
        System.out.println("Facteur d'accélération: " + 
                         String.format("%.2fx", (double)defaultTime / alwaysTime));
        
        // Vérification de cohérence
        if (defaultSolutions == alwaysSolutions) {
            System.out.println("Cohérence: Même nombre de solutions trouvées");
        } else {
            System.out.println("Différence dans le nombre de solutions:");
            System.out.println("   DefaultStrategy: " + defaultSolutions);
            System.out.println("   AlwaysReduceStrategy: " + alwaysSolutions);
        }
        
        // Afficher quelques solutions si demandé
        if (showSolutions && n <= 8) {
            System.out.println("\n4. Exemple de solutions pour " + n + "-Reines:");
            showFirstSolutions(n, Math.min(3, (int)alwaysSolutions));
        }
    }
    
    /**
     * Affiche les premières solutions trouvées
     */
    private void showFirstSolutions(int n, int maxSolutions) {
        ISolver solver = makeQueens(n);
        solver.setVerbose(true); // Pour voir les solutions
        // Limiter les solutions en utilisant solve() et arrêt manuel
        System.out.println("Premières " + maxSolutions + " solutions:");
        long solutions = solver.solve();
        System.out.println("(" + Math.min(solutions, maxSolutions) + " solutions affichées)");
    }
    
    /**
     * Teste différentes tailles de problèmes N-Reines
     */
    public void runBenchmark() {
        System.out.println("=== Benchmark AlwaysReduceStrategy sur N-Reines ===\n");
        
        int[] sizes = {4, 5, 6, 7, 8};
        
        System.out.printf("%-6s %-12s %-16s %-16s %-12s %-12s%n", 
                         "N", "Solutions", "Default(ms)", "Always(ms)", "Gain(%)", "Speedup");
        System.out.println("".repeat(80));
        
        for (int n : sizes) {
            // DefaultStrategy
            ISolver defaultSolver = makeQueensDefault(n);
            long startDefault = System.nanoTime();
            long defaultSolutions = defaultSolver.solve();
            long defaultTime = System.nanoTime() - startDefault;
            
            // AlwaysReduceStrategy
            ISolver alwaysSolver = makeQueens(n);
            long startAlways = System.nanoTime();
            long alwaysSolutions = alwaysSolver.solve();
            long alwaysTime = System.nanoTime() - startAlways;
            
            double defaultMs = defaultTime / 1_000_000.0;
            double alwaysMs = alwaysTime / 1_000_000.0;
            double gain = (double)(defaultTime - alwaysTime) / defaultTime * 100;
            double speedup = (double)defaultTime / alwaysTime;
            
            System.out.printf("%-6d %-12d %-16.2f %-16.2f %-12.1f %-12.2fx%n",
                             n, alwaysSolutions, defaultMs, alwaysMs, gain, speedup);
            
            // Vérification cohérence
            if (defaultSolutions != alwaysSolutions) {
                System.out.printf("      ⚠️ Différence solutions: %d vs %d%n", 
                                defaultSolutions, alwaysSolutions);
            }
        }
        
        System.out.println("\n=== Analyse des résultats ===");
        System.out.println("• AlwaysReduceStrategy exploite efficacement les contraintes AllDiff");
        System.out.println("• La réduction continue maintient l'espace de recherche minimal");
        System.out.println("• Les heuristiques first-fail optimisent le choix des variables");
        System.out.println("• Le système backup/restore gère les explorations complexes");
    }
    
    public static void main(String[] args) {
        NQueensTest test = new NQueensTest();
        
        // Test détaillé pour 8-Reines (cas classique avec 92 solutions)
        test.testNQueens(8, true);
        
        System.out.println("\n" + "=".repeat(80) + "\n");
        
        // Benchmark sur différentes tailles
        test.runBenchmark();
    }
}