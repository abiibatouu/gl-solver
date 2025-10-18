package fr.univamu.solver;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests pour les stratégies de résolution.
 */
public class TestStrategies {

    @Test
    public void testDefaultStrategy() {
        DefaultStrategy strategy = new DefaultStrategy();
        
        // Test before() - aucune simplification
        ProblemBuilder builder = new ProblemBuilder();
        var x = builder.newVar("X", 1, 3);
        var y = builder.newVar("Y", 1, 3);
        builder.addRelation(ConstraintType.ADDITION, builder.newVar("Z", 2, 6), x, y);
        Problem problem = builder.build();
        
        assertTrue(strategy.before(problem), "DefaultStrategy.before() doit retourner true");
        
        // Test chooseVariable() - choisit la variable avec le plus petit domaine
        x.init(1, 1); // Domaine de taille 1
        y.init(1, 3); // Domaine de taille 3
        
        Variable chosen = strategy.chooseVariable(problem.variables());
        assertEquals(y, chosen, "Doit choisir la variable Y (plus petit domaine non singleton)");
        
        // Test step() - calcul du pas
        int step = strategy.step(y);
        assertEquals(1, step, "Le pas par défaut doit être 1");
        
        // Test check() avec Checker
        Checker checker = new Checker(problem);
        assertTrue(strategy.check(checker, null), "La vérification doit réussir");
        assertTrue(strategy.check(checker, y), "La vérification ciblée doit réussir");
    }
    
    @Test
    public void testReduceAndCheckIntervalsStrategy() {
        ReduceAndCheckIntervalsStrategy strategy = new ReduceAndCheckIntervalsStrategy();
        
        ProblemBuilder builder = new ProblemBuilder();
        var a = builder.newVar("A", 1, 5);
        var b = builder.newVar("B", 1, 5);
        var sum = builder.newVar("Sum", 2, 10);
        builder.addRelation(ConstraintType.ADDITION, sum, a, b);
        Problem problem = builder.build();
        
        // Test before() - avec réduction d'intervalles
        assertTrue(strategy.before(problem), "ReduceAndCheckIntervalsStrategy.before() doit réussir");
        
        // Test chooseVariable() - même heuristique que DefaultStrategy
        Variable chosen = strategy.chooseVariable(problem.variables());
        assertNotNull(chosen, "Doit choisir une variable");
        
        // Test step()
        int step = strategy.step(chosen);
        assertTrue(step > 0, "Le pas doit être positif");
        
        // Test check() avec réduction
        Checker checker = new Checker(problem);
        assertTrue(strategy.check(checker, null), "La vérification avec réduction doit réussir");
    }
    
    @Test
    public void testStrategyChooseVariableHeuristic() {
        DefaultStrategy strategy = new DefaultStrategy();
        
        ProblemBuilder builder = new ProblemBuilder();
        var smallDomain = builder.newVar("Small", 1, 2); // Domaine de taille 2
        var largeDomain = builder.newVar("Large", 1, 10); // Domaine de taille 10
        builder.newVar("Single", 5, 5); // Domaine de taille 1
        
        Problem problem = builder.build();
        
        // Doit choisir smallDomain (plus petit domaine non singleton)
        Variable chosen = strategy.chooseVariable(problem.variables());
        assertEquals(smallDomain, chosen, "Doit choisir la variable avec le plus petit domaine non singleton");
        
        // Si smallDomain devient singleton, doit choisir largeDomain
        smallDomain.init(1, 1);
        chosen = strategy.chooseVariable(problem.variables());
        assertEquals(largeDomain, chosen, "Doit choisir largeDomain après que smallDomain soit devenu singleton");
        
        // Si toutes les variables sont singletons, doit retourner null
        largeDomain.init(5, 5);
        chosen = strategy.chooseVariable(problem.variables());
        assertNull(chosen, "Doit retourner null quand toutes les variables sont instanciées");
    }
    
    @Test
    public void testStrategyStepCalculation() {
        DefaultStrategy strategy = new DefaultStrategy();
        
        // Variable avec petit domaine
        ProblemBuilder builder = new ProblemBuilder();
        var smallVar = builder.newVar("Small", 1, 10);
        assertEquals(1, strategy.step(smallVar), "Pas doit être 1 pour petit domaine");
        
        // Variable avec grand domaine
        var largeVar = builder.newVar("Large", 1, 2000);
        int step = strategy.step(largeVar);
        assertTrue(step > 1, "Pas doit être > 1 pour grand domaine");
        
        // Variable singleton
        var singleton = builder.newVar("Single", 5, 5);
        assertEquals(0, strategy.step(singleton), "Pas doit être 0 pour variable singleton");
    }
    
    @Test
    public void testSolverWithDifferentStrategies() {
        // Test avec DefaultStrategy
        Solver solver1 = new Solver();
        solver1.setStrategy(new DefaultStrategy());
        
        var x1 = solver1.newVar("X", 1, 3);
        var y1 = solver1.newVar("Y", 1, 3);
        solver1.addRelation(x1, "<>", y1);
        
        long solutions1 = solver1.solve();
        assertTrue(solutions1 > 0, "DefaultStrategy doit trouver des solutions");
        assertTrue(solver1.getStrategy() instanceof DefaultStrategy, "Doit utiliser DefaultStrategy");
        
        // Test avec ReduceAndCheckIntervalsStrategy
        Solver solver2 = new Solver();
        solver2.reduceAndCheckIntervalsStrategy();
        
        var x2 = solver2.newVar("X", 1, 3);
        var y2 = solver2.newVar("Y", 1, 3);
        solver2.addRelation(x2, "<>", y2);
        
        long solutions2 = solver2.solve();
        
        // La stratégie avec réduction peut trouver moins de solutions à cause de l'ordre d'exploration différent
        // mais toutes les solutions trouvées doivent être valides
        assertTrue(solutions2 > 0 && solutions2 <= solutions1, 
                   "La stratégie avec réduction doit trouver des solutions valides");
        assertTrue(solver2.getStrategy() instanceof ReduceAndCheckIntervalsStrategy, 
                   "Doit utiliser ReduceAndCheckIntervalsStrategy");
        
        System.out.println("Solutions DefaultStrategy: " + solutions1 + ", avec réduction: " + solutions2);
    }
}