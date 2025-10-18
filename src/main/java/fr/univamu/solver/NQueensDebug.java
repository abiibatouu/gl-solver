package fr.univamu.solver;

/**
 * Test de diagnostic pour comprendre pourquoi AlwaysReduceStrategy 
 * ne trouve pas de solutions pour N-Reines
 */
public class NQueensDebug {
    
    public static void debugSimple() {
        System.out.println("=== Debug Simple: 4-Reines ===");
        
        // Test avec DefaultStrategy
        System.out.println("1. DefaultStrategy:");
        ISolver defaultSolver = new Solver();
        var queens1 = new Variable[4];
        var diag1_1 = new Variable[4];
        var diag2_1 = new Variable[4];
        
        for (int i = 0; i < 4; i++) {
            queens1[i] = defaultSolver.newVar("R" + i, 1, 4);
            diag1_1[i] = defaultSolver.expression(queens1[i], "+", i);
            diag2_1[i] = defaultSolver.expression(queens1[i], "-", i);
        }
        
        defaultSolver.addAllDiffRelation(queens1);
        defaultSolver.addAllDiffRelation(diag1_1);
        defaultSolver.addAllDiffRelation(diag2_1);
        defaultSolver.setVerbose(false);
        
        long defaultSolutions = defaultSolver.solve();
        System.out.println("Solutions DefaultStrategy: " + defaultSolutions);
        
        // Test avec AlwaysReduceStrategy
        System.out.println("\n2. AlwaysReduceStrategy:");
        ISolver alwaysSolver = new Solver();
        var queens2 = new Variable[4];
        var diag1_2 = new Variable[4];
        var diag2_2 = new Variable[4];
        
        for (int i = 0; i < 4; i++) {
            queens2[i] = alwaysSolver.newVar("R" + i, 1, 4);
            diag1_2[i] = alwaysSolver.expression(queens2[i], "+", i);
            diag2_2[i] = alwaysSolver.expression(queens2[i], "-", i);
        }
        
        alwaysSolver.addAllDiffRelation(queens2);
        alwaysSolver.addAllDiffRelation(diag1_2);
        alwaysSolver.addAllDiffRelation(diag2_2);
        ((Solver)alwaysSolver).alwaysReduceStrategy();
        alwaysSolver.setVerbose(true); // Activer les traces pour debug
        
        long alwaysSolutions = alwaysSolver.solve();
        System.out.println("Solutions AlwaysReduceStrategy: " + alwaysSolutions);
    }
    
    public static void debugReduction() {
        System.out.println("\n=== Debug Réduction Initiale ===");
        
        ISolver solver = new Solver();
        ((Solver)solver).alwaysReduceStrategy();
        
        // Problème très simple: 2 variables avec contrainte différence
        var x = solver.newVar("X", 1, 3);
        var y = solver.newVar("Y", 1, 3);
        solver.addRelation(x, "<>", y);
        
        solver.setVerbose(true);
        long solutions = solver.solve();
        System.out.println("Solutions pour X<>Y dans [1,3]: " + solutions);
    }
    
    public static void main(String[] args) {
        debugReduction();
        debugSimple();
    }
}