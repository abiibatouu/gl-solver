package fr.univamu.solver;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests d'integration entre Solver et ProblemBuilder.
 * Verifie que l'utilisation de ProblemBuilder dans Solver preserve la compatibilite.
 */
public class TestSolverProblemBuilder {

    @Test
    public void testSolverWithSimpleProblem() {
        Solver solver = new Solver();
        
        // Cree des variables comme avant
        Variable a = solver.newVar("A", 1, 3);
        Variable b = solver.newVar("B", 1, 3);
        Variable c = solver.newVar("C", 1, 3);
        
        // Ajoute des contraintes comme avant
        solver.addAllDiffRelation(a, b, c);
        
        // Resout le probleme
        long solutions = solver.solve();
        
        // Verifie qu'on trouve des solutions (3! = 6)
        assertEquals(6, solutions);
    }
    
    @Test
    public void testSolverCompatibilityWithExistingAPI() {
        Solver solver = new Solver();
        
        // Test exact du cryptarithm AB + BA = CBC
        Variable A = solver.newVar("A", 1, 9);
        Variable B = solver.newVar("B", 0, 9);
        Variable C = solver.newVar("C", 1, 9);
        
        // AB + BA = CBC (pas de contrainte A != B)
        Variable AB = solver.expression(A, "*", 10, "+", B);
        Variable BA = solver.expression(B, "*", 10, "+", A);
        Variable CBC = solver.expression(C, "*", 100, "+", B, "*", 10, "+", C);
        Variable sum = solver.expression(AB, "+", BA);
        solver.eq(sum, CBC);
        
        long solutions = solver.solve();
        
        // Doit trouver exactement 1 solution : A=9, B=2, C=1
        assertEquals(1, solutions);
    }
    
    @Test
    public void testSolverNodeCounter() {
        Solver solver = new Solver();
        
        Variable x = solver.newVar("X", 1, 2);
        Variable y = solver.newVar("Y", 1, 2);
        
        // Contrainte simple pour forcer l'exploration
        solver.addAllDiffRelation(x, y);
        
        solver.solve();
        
        // Verifie que le compteur de noeuds fonctionne
        assertTrue(solver.getNodesCounter() > 0);
    }
    
    @Test
    public void testEmptyProblem() {
        Solver solver = new Solver();
        
        // Resout un probleme sans variables ni contraintes
        long solutions = solver.solve();
        
        // Doit trouver 1 solution (probleme vide)
        assertEquals(1, solutions);
    }
    
    @Test
    public void testProblemWithOnlyConstants() {
        Solver solver = new Solver();
        
        Variable five = solver.newConstant(5);
        Variable ten = solver.expression(five, "*", 2);
        Variable result = solver.expression(ten, "+", five);
        
        // Contrainte pour verifier la coherence: result = 15
        Variable fifteen = solver.newConstant(15);
        solver.eq(result, fifteen);
        
        // Le probleme doit etre coherent mais sans variable libre
        long solutions = solver.solve();
        
        assertEquals(1, solutions);
    }
}