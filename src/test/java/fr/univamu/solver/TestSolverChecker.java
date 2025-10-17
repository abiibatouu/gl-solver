package fr.univamu.solver;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests de verification de l'integration de Checker dans Solver.
 */
public class TestSolverChecker {

    @Test
    public void testVerificationCounter() {
        Solver solver = new Solver();
        var a = solver.newVar("A", 0, 2);
        var b = solver.newVar("B", 0, 2);
        solver.addRelation(a, "<>", b);
        
        long solutionCount = solver.solve();
        long verificationCount = solver.getVerificationCount();
        
        // Il doit y avoir des solutions (2*2-2=6 solutions: a!=b)
        assertTrue(solutionCount > 0, "Il doit y avoir des solutions pour a != b");
        
        // Il doit y avoir eu des verifications
        assertTrue(verificationCount > 0, "Il doit y avoir eu des verifications de contraintes");
        
        System.out.println("Solutions trouvees: " + solutionCount);
        System.out.println("Verifications effectuees: " + verificationCount);
    }
    
    @Test
    public void testCheckerIntegration() {
        Solver solver = new Solver();
        var x = solver.newVar("X", 1, 3);
        var y = solver.newVar("Y", 1, 3);
        var z = solver.newVar("Z", 1, 9);
        
        // x + y = z
        solver.addRelation(z, "=", solver.expression(x, "+", y));
        
        long solutions = solver.solve();
        long verifications = solver.getVerificationCount();
        
        System.out.println("Solutions reelles: " + solutions);
        System.out.println("Verifications: " + verifications);
        
        // Les solutions possibles pour x+y=z avec x,y in [1,3] et z in [1,9]:
        // (1,1,2), (1,2,3), (1,3,4), (2,1,3), (2,2,4), (2,3,5), (3,1,4), (3,2,5), (3,3,6)
        assertEquals(9, solutions, "Il doit y avoir 9 solutions pour x+y=z avec x,y in [1,3] et z in [1,9]");
        assertTrue(verifications > 0, "Des verifications doivent avoir ete effectuees");
        
        // Affichage des solutions pour verification manuelle
        if (solver.getSolutions() != null) {
            System.out.println("\nSolutions trouvees:");
            solver.getSolutions().getAll().forEach(System.out::println);
        }
    }
}