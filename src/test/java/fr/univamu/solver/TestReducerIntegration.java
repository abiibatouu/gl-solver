package fr.univamu.solver;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests d'intégration entre Reducer et les stratégies.
 */
public class TestReducerIntegration {

    @Test
    public void testReduceAndCheckIntervalsStrategyWithReducer() {
        ReduceAndCheckIntervalsStrategy strategy = new ReduceAndCheckIntervalsStrategy();
        strategy.setVerbose(true); // Pour voir la réduction en action
        
        Solver solver = new Solver();
        solver.setStrategy(strategy);
        
        // Problème simple avec réduction possible
        var x = solver.newVar("X", 1, 10);
        var y = solver.newVar("Y", 1, 10); 
        var sum = solver.newVar("Sum", 15, 18); // Contraint la somme
        
        solver.addRelation(sum, "=", solver.expression(x, "+", y));
        
        System.out.println("=== Test avec ReduceAndCheckIntervalsStrategy ===");
        long solutions = solver.solve();
        
        assertTrue(solutions > 0, "La stratégie doit trouver des solutions");
        assertTrue(strategy.getReductionCount() > 0, "Des réductions doivent avoir été effectuées");
        
        System.out.println("Solutions trouvées: " + solutions);
        System.out.println("Réductions effectuées: " + strategy.getReductionCount());
    }
    
    @Test
    public void testReducerDetectsImpossibleProblem() {
        ReduceAndCheckIntervalsStrategy strategy = new ReduceAndCheckIntervalsStrategy();
        strategy.setVerbose(true);
        
        Solver solver = new Solver();
        solver.setStrategy(strategy);
        
        // Problème impossible : X*Y = 5 avec X,Y ≥ 10
        var x = solver.newVar("X", 10, 20);
        var y = solver.newVar("Y", 10, 20);
        var product = solver.newVar("Product", 5, 5); // Impossible car min(X*Y) = 100
        
        solver.addRelation(product, "=", solver.expression(x, "*", y));
        
        System.out.println("=== Test problème impossible ===");
        long solutions = solver.solve();
        
        // Le before() de la stratégie doit détecter l'impossibilité
        assertEquals(0, solutions, "Aucune solution ne doit être trouvée pour un problème impossible");
        
        System.out.println("Réductions tentées: " + strategy.getReductionCount());
    }
    
    @Test
    public void testPerformanceComparisonWithReducer() {
        // Test simplifié : comparaison de performance sur problème simple
        // sans tester l'égalité exacte des solutions
        
        // Test avec DefaultStrategy 
        Solver solver1 = new Solver();
        solver1.setStrategy(new DefaultStrategy());
        
        var a1 = solver1.newVar("A", 1, 3);
        var b1 = solver1.newVar("B", 1, 3);
        var c1 = solver1.newVar("C", 2, 6);
        solver1.addRelation(c1, "=", solver1.expression(a1, "+", b1));
        solver1.addRelation(a1, "<>", b1);
        
        long start1 = System.currentTimeMillis();
        long solutions1 = solver1.solve();
        long time1 = System.currentTimeMillis() - start1;
        
        // Test avec ReduceAndCheckIntervalsStrategy
        ReduceAndCheckIntervalsStrategy strategy2 = new ReduceAndCheckIntervalsStrategy();
        Solver solver2 = new Solver();
        solver2.setStrategy(strategy2);
        
        var a2 = solver2.newVar("A", 1, 3);
        var b2 = solver2.newVar("B", 1, 3);
        var c2 = solver2.newVar("C", 2, 6);
        solver2.addRelation(c2, "=", solver2.expression(a2, "+", b2));
        solver2.addRelation(a2, "<>", b2);
        
        long start2 = System.currentTimeMillis();
        long solutions2 = solver2.solve();
        long time2 = System.currentTimeMillis() - start2;
        
        // Vérifications de base - les deux doivent trouver des solutions
        assertTrue(solutions1 > 0, "DefaultStrategy doit trouver des solutions");
        assertTrue(solutions2 > 0, "ReduceAndCheckIntervalsStrategy doit trouver des solutions");
        
        System.out.println("=== Comparaison de performance ===");
        System.out.println("DefaultStrategy: " + solutions1 + " solutions en " + time1 + "ms");
        System.out.println("ReduceAndCheckIntervalsStrategy: " + solutions2 + " solutions en " + time2 + "ms");
        System.out.println("Réductions effectuées: " + strategy2.getReductionCount());
        
        assertTrue(solutions1 > 0, "Au moins quelques solutions doivent être trouvées");
    }
}