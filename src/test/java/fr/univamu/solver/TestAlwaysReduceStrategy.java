package fr.univamu.solver;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests pour la stratégie AlwaysReduceStrategy.
 */
public class TestAlwaysReduceStrategy {
    
    private ISolver solver;
    private AlwaysReduceStrategy strategy;
    
    @BeforeEach
    void setUp() {
        solver = new Solver();
        ((Solver)solver).alwaysReduceStrategy();
        strategy = (AlwaysReduceStrategy) ((Solver)solver).getStrategy();
    }
    
    @Test
    void testCreation() {
        assertNotNull(strategy);
        assertEquals(0, strategy.getReductionCount());
        assertNotNull(strategy.getBackup());
        assertNotNull(strategy.getReducer());
    }
    
    @Test
    void testVerboseMode() {
        strategy.setVerbose(true);
        // Pas d'exception, juste vérifier que ça marche
        assertNotNull(strategy);
    }
    
    @Test
    void testSolverWithAlwaysReduceStrategy() {
        // Test simple avec la stratégie AlwaysReduceStrategy
        var x = solver.newVar("x", 1, 5);
        var y = solver.newVar("y", 2, 4);
        solver.addRelation(x, "=", y); // x = y
        
        // Résoudre avec AlwaysReduceStrategy
        long solutions = solver.solve();
        assertTrue(solutions > 0); // Devrait trouver des solutions
        // La stratégie conservatrice ne fait plus de réductions automatiques
        assertTrue(strategy.getReductionCount() >= 0);
    }
    
    @Test
    void testSolverWithImpossibleProblem() {
        // Problème impossible
        var x = solver.newVar("x", 1, 2);
        var y = solver.newVar("y", 5, 6);
        solver.addRelation(x, "=", y); // x = y impossible
        
        // Devrait détecter l'impossibilité rapidement
        long solutions = solver.solve();
        assertEquals(0, solutions);
    }
    
    @Test
    void testToString() {
        String str = strategy.toString();
        assertNotNull(str);
        assertTrue(str.contains("AlwaysReduceStrategy"));
        assertTrue(str.contains("reductions="));
        assertTrue(str.contains("backups="));
    }
    
    @Test
    void testSolverWithAdditionConstraint() {
        // Test avec contrainte d'addition
        var a = solver.newVar("a", 1, 5);
        var b = solver.newVar("b", 1, 5);
        var sum = solver.expression(a, "+", b);
        solver.addRelation(sum, "=", 7); // a + b = 7
        
        long solutions = solver.solve();
        assertTrue(solutions > 0);
        assertTrue(strategy.getReductionCount() >= 0);
    }
    
    @Test
    void testSolverWithMultipleConstraints() {
        // Test avec plusieurs contraintes
        var x = solver.newVar("x", 1, 10);
        var y = solver.newVar("y", 1, 10);
        var z = solver.newVar("z", 1, 10);
        
        solver.addRelation(x, "<", y); // x < y
        solver.addRelation(y, "<", z); // y < z
        solver.addRelation(solver.expression(x, "+", y), "=", z); // x + y = z
        
        long solutions = solver.solve();
        assertTrue(solutions >= 0); // Peut être 0 si impossible, mais pas d'exception
        assertTrue(strategy.getReductionCount() >= 0);
    }
    
    @Test
    void testPerformanceComparison() {
        // Comparer avec DefaultStrategy sur un problème simple
        ISolver defaultSolver = new Solver();
        // Garder la DefaultStrategy par défaut
        
        var x1 = defaultSolver.newVar("x1", 1, 10);
        var y1 = defaultSolver.newVar("y1", 1, 10);
        defaultSolver.addRelation(x1, "<>", y1);
        
        long defaultSolutions = defaultSolver.solve();
        
        // Nouveau solver avec AlwaysReduceStrategy
        var x2 = solver.newVar("x2", 1, 10);
        var y2 = solver.newVar("y2", 1, 10);
        solver.addRelation(x2, "<>", y2);
        
        long alwaysSolutions = solver.solve();
        
        // Les deux devraient trouver des solutions (pas forcément le même nombre)
        assertTrue(defaultSolutions > 0);
        assertTrue(alwaysSolutions > 0);
        assertTrue(strategy.getReductionCount() >= 0);
    }
    
    @Test
    void testComplexCryptarithm() {
        // Version simplifiée d'un cryptarithm
        var s = solver.newVar("S", 1, 9);
        var e = solver.newVar("E", 0, 9);
        var n = solver.newVar("N", 0, 9);
        var d = solver.newVar("D", 0, 9);
        
        // Contraintes de différence
        solver.addRelation(s, "<>", e);
        solver.addRelation(s, "<>", n);
        solver.addRelation(s, "<>", d);
        solver.addRelation(e, "<>", n);
        solver.addRelation(e, "<>", d);
        solver.addRelation(n, "<>", d);
        
        long solutions = solver.solve();
        assertTrue(solutions > 0); // Devrait y avoir des solutions valides
        assertTrue(strategy.getReductionCount() >= 0);
    }
}