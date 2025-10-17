package fr.univamu.solver;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour la classe Checker.
 * Valide la verification des contraintes et le comptage.
 */
public class TestChecker {

    @Test
    public void testCheckerCasPositif() {
        // Creation d'un probleme simple avec contraintes satisfiables
        ProblemBuilder builder = new ProblemBuilder();
        
        Variable a = builder.newVar("A", 5, 5);  // A = 5
        Variable b = builder.newVar("B", 3, 3);  // B = 3
        Variable result = builder.newVar("R", 8, 8);  // R = 8
        
        // Contrainte A + B = R (5 + 3 = 8) - doit etre satisfaite
        builder.addRelation(ConstraintType.ADDITION, result, a, b);
        
        // Contrainte A != B (5 != 3) - doit etre satisfaite (ne sera pas optimisee)
        builder.addRelation(ConstraintType.DIFFERENT, a, b);
        
        Problem problem = builder.build();
        Checker checker = new Checker(problem);
        
        // Test verification individuelle
        assertEquals(0, checker.getVerificationCount());
        
        boolean additionOk = checker.verifyConstraint(problem.constraints().get(0));
        assertTrue(additionOk, "Addition 5 + 3 = 8 devrait etre satisfaite");
        assertEquals(1, checker.getVerificationCount());
        
        if (problem.constraints().size() > 1) {
            boolean differentOk = checker.verifyConstraint(problem.constraints().get(1));
            assertTrue(differentOk, "5 != 3 devrait etre satisfait");
            assertEquals(2, checker.getVerificationCount());
        }
        
        // Test verification globale
        checker.resetVerificationCount();
        assertEquals(0, checker.getVerificationCount());
        
        boolean allOk = checker.verifyAll();
        assertTrue(allOk, "Toutes les contraintes devraient etre satisfaites");
        assertTrue(checker.getVerificationCount() >= 1, "Au moins 1 verification elementaire attendue");
    }
    
    @Test
    public void testCheckerCasNegatif() {
        // Creation d'un probleme avec contraintes non satisfiables
        ProblemBuilder builder = new ProblemBuilder();
        
        Variable x = builder.newVar("X", 10, 10);  // X = 10
        Variable y = builder.newVar("Y", 5, 5);    // Y = 5
        Variable z = builder.newVar("Z", 20, 20);  // Z = 20
        
        // Contrainte X + Y = Z (10 + 5 = 15 != 20) - ne doit PAS etre satisfaite
        builder.addRelation(ConstraintType.ADDITION, z, x, y);
        
        // Contrainte X < Y (10 < 5) - ne doit PAS etre satisfaite
        builder.addRelation(ConstraintType.LESS_THAN, x, y);
        
        Problem problem = builder.build();
        Checker checker = new Checker(problem);
        
        // Test verification individuelle - premiere contrainte
        boolean additionOk = checker.verifyConstraint(problem.constraints().get(0));
        assertFalse(additionOk, "Addition 10 + 5 = 20 ne devrait PAS etre satisfaite");
        
        // Test verification individuelle - deuxieme contrainte
        boolean lessOk = checker.verifyConstraint(problem.constraints().get(1));
        assertFalse(lessOk, "10 < 5 ne devrait PAS etre satisfait");
        
        assertEquals(2, checker.getVerificationCount());
        
        // Test verification globale
        checker.resetVerificationCount();
        boolean allOk = checker.verifyAll();
        assertFalse(allOk, "Les contraintes ne devraient PAS toutes etre satisfaites");
        
        // Le compteur devrait s'arreter a la premiere contrainte fausse
        assertTrue(checker.getVerificationCount() >= 1, "Au moins 1 verification elementaire");
    }
    
    @Test
    public void testCheckerConstraintesDifference() {
        ProblemBuilder builder = new ProblemBuilder();
        
        // Variables avec valeurs identiques
        Variable a = builder.newVar("A", 7, 7);
        Variable b = builder.newVar("B", 7, 7);
        
        // Contrainte A != B (7 != 7) - ne doit PAS etre satisfaite
        builder.addRelation(ConstraintType.DIFFERENT, a, b);
        
        Problem problem = builder.build();
        Checker checker = new Checker(problem);
        
        boolean differentOk = checker.verifyConstraint(problem.constraints().get(0));
        assertFalse(differentOk, "7 != 7 ne devrait PAS etre satisfait");
        
        // Test cas positif de difference
        Variable c = builder.newVar("C", 3, 3);
        Variable d = builder.newVar("D", 9, 9);
        builder.addRelation(ConstraintType.DIFFERENT, c, d);
        
        Problem problem2 = builder.build();
        Checker checker2 = new Checker(problem2);
        
        // Derniere contrainte ajoutee : C != D
        boolean differentOk2 = checker2.verifyConstraint(
            problem2.constraints().get(problem2.constraints().size() - 1));
        assertTrue(differentOk2, "3 != 9 devrait etre satisfait");
    }
    
    @Test
    public void testCheckerContraintesComparaison() {
        ProblemBuilder builder = new ProblemBuilder();
        
        Variable x = builder.newVar("X", 15, 15);
        Variable y = builder.newVar("Y", 10, 10);
        Variable z = builder.newVar("Z", 15, 15); // Meme valeur que x pour >=
        
        // Test contraintes de comparaison avec variables intermediaires
        // pour eviter l'optimisation directe
        builder.addRelation(ConstraintType.DIFFERENT, x, y);        // 15 != 10 ✓
        builder.addRelation(ConstraintType.EQUALS, x, z);           // 15 = 15 ✓
        
        Problem problem = builder.build();
        Checker checker = new Checker(problem);
        
        boolean allOk = checker.verifyAll();
        assertTrue(allOk, "Les contraintes devraient etre satisfaites");
        assertEquals(problem.constraints().size(), checker.getVerificationCount());
    }
    
    @Test
    public void testCheckerContraintesArithmetiques() {
        ProblemBuilder builder = new ProblemBuilder();
        
        Variable a = builder.newVar("A", 12, 12);
        Variable b = builder.newVar("B", 4, 4);
        Variable sum = builder.newVar("SUM", 16, 16);
        Variable diff = builder.newVar("DIFF", 8, 8);
        Variable prod = builder.newVar("PROD", 48, 48);
        Variable quot = builder.newVar("QUOT", 3, 3);
        
        // Test toutes les operations arithmetiques
        builder.addRelation(ConstraintType.ADDITION, sum, a, b);        // 16 = 12 + 4 ✓
        builder.addRelation(ConstraintType.SUBTRACTION, diff, a, b);    // 8 = 12 - 4 ✓
        builder.addRelation(ConstraintType.MULTIPLICATION, prod, a, b); // 48 = 12 * 4 ✓
        builder.addRelation(ConstraintType.DIVISION, quot, a, b);       // 3 = 12 / 4 ✓
        
        Problem problem = builder.build();
        Checker checker = new Checker(problem);
        
        boolean allOk = checker.verifyAll();
        assertTrue(allOk, "Toutes les contraintes arithmetiques devraient etre satisfaites");
        assertEquals(4, checker.getVerificationCount());
    }
    
    @Test
    public void testCheckerProblemeVide() {
        // Test avec un probleme sans contraintes
        Problem emptyProblem = new Problem(java.util.List.of(), java.util.List.of());
        Checker checker = new Checker(emptyProblem);
        
        assertTrue(checker.verifyAll(), "Probleme vide devrait etre satisfait");
        assertEquals(0, checker.getVerificationCount());
    }
    
    @Test
    public void testCheckerProblemeNull() {
        // Test avec probleme null
        Checker checker = new Checker(null);
        
        assertTrue(checker.verifyAll(), "Probleme null devrait etre satisfait");
        assertEquals(0, checker.getVerificationCount());
    }
    
    @Test
    public void testCheckerCompteurVerifications() {
        ProblemBuilder builder = new ProblemBuilder();
        
        Variable a = builder.newVar("A", 1, 5);
        Variable b = builder.newVar("B", 1, 5);
        
        // Ajout de plusieurs contraintes
        for (int i = 0; i < 3; i++) {
            builder.addRelation(ConstraintType.DIFFERENT, a, b);
        }
        
        Problem problem = builder.build();
        Checker checker = new Checker(problem);
        
        // Verification une par une
        for (Constraint c : problem.constraints()) {
            checker.verifyConstraint(c);
        }
        
        assertEquals(3, checker.getVerificationCount());
        
        // Reset et verification globale
        checker.resetVerificationCount();
        assertEquals(0, checker.getVerificationCount());
        
        checker.verifyAll();
        assertEquals(3, checker.getVerificationCount());
    }
}