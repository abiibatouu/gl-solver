package fr.univamu.solver;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests pour la simplification des problemes.
 * Verifie que l'analyseur evite les variables et contraintes inutiles.
 */
public class TestProblemSimplification {

    @Test
    public void testSimpleExpressionAPlusTwoEqualsB() {
        ProblemBuilder builder = new ProblemBuilder();
        
        // Variables principales
        Variable A = builder.newVar("A", 1, 10);
        Variable B = builder.newVar("B", 1, 10);
        
        // Expression A + 2 = B
        Variable expr = builder.expression(A, "+", 2);
        builder.addRelation(expr, "=", B);
        
        Problem problem = builder.build();
        
        System.out.println("=== Probleme A + 2 = B ===");
        System.out.println("Variables: " + problem.variables().size());
        problem.variables().forEach(v -> System.out.println("  " + v));
        System.out.println("Contraintes: " + problem.constraints().size());
        problem.constraints().forEach(c -> System.out.println("  " + c));
        
        // Après optimisation: devrait avoir 3 variables et 1 contrainte
        // A, B, T1 (constante 2) - T2 éliminée
        // Contrainte: B = A + T1
        assertEquals(3, problem.variables().size(), "Devrait avoir exactement 3 variables après optimisation");
        assertEquals(1, problem.constraints().size(), "Devrait avoir exactement 1 contrainte après optimisation");
    }
    
    @Test
    public void testComplexExpressionNeedsSimplification() {
        ProblemBuilder builder = new ProblemBuilder();
        
        Variable X = builder.newVar("X", 1, 5);
        Variable Y = builder.newVar("Y", 1, 5);
        Variable Z = builder.newVar("Z", 1, 5);
        
        // Expression complexe: X + Y + 3 = Z
        Variable expr = builder.expression(X, "+", Y, "+", 3);
        builder.addRelation(expr, "=", Z);
        
        Problem problem = builder.build();
        
        System.out.println("=== Probleme X + Y + 3 = Z ===");
        System.out.println("Variables: " + problem.variables().size());
        problem.variables().forEach(v -> System.out.println("  " + v));
        System.out.println("Contraintes: " + problem.constraints().size());
        problem.constraints().forEach(c -> System.out.println("  " + c));
        
        // Avant optimisation: beaucoup de variables intermediaires
        assertTrue(problem.variables().size() > 3, "Variables intermediaires crees");
    }
    
    @Test
    public void testDirectConstraintWithConstant() {
        ProblemBuilder builder = new ProblemBuilder();
        
        Variable X = builder.newVar("X", 1, 20);
        
        // Contrainte directe avec constante: X > 10
        builder.addRelation(X, ">", 10);
        
        Problem problem = builder.build();
        
        System.out.println("=== Probleme X > 10 ===");
        System.out.println("Variables: " + problem.variables().size());
        problem.variables().forEach(v -> System.out.println("  " + v));
        System.out.println("Contraintes: " + problem.constraints().size());
        problem.constraints().forEach(c -> System.out.println("  " + c));
        
        // Après optimisation: 1 variable avec domaine réduit, 0 contrainte
        assertEquals(1, problem.variables().size(), "Devrait avoir 1 variable après optimisation");
        assertEquals(0, problem.constraints().size(), "Devrait avoir 0 contrainte après optimisation");
        
        // Vérifier que le domaine de X a été réduit
        Variable optimizedX = problem.variables().get(0);
        assertTrue(optimizedX.getMin() >= 11, "X devrait avoir min >= 11");
        assertEquals(20, optimizedX.getMax(), "X devrait avoir max = 20");
    }
    
    @Test
    public void testSolverWithSimplifiedProblem() {
        Solver solver = new Solver();
        
        Variable A = solver.newVar("A", 1, 10);
        Variable B = solver.newVar("B", 1, 15);
        
        // A + 2 = B --> B doit etre dans [3, 12]
        Variable expr = solver.expression(A, "+", 2);
        solver.eq(expr, B);
        
        long solutions = solver.solve();
        
        System.out.println("=== Solutions A + 2 = B ===");
        System.out.println("Solutions trouvees: " + solutions);
        System.out.println("Noeuds explores: " + solver.getNodesCounter());
        
        // Devrait trouver 10 solutions: (1,3), (2,4), ..., (10,12)
        assertEquals(10, solutions);
    }
}