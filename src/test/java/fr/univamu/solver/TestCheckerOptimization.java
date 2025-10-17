package fr.univamu.solver;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests pour l'optimisation de Checker avec verification ciblee.
 */
public class TestCheckerOptimization {

    @Test
    public void testVariableConstraintsMapping() {
        ProblemBuilder builder = new ProblemBuilder();
        var x = builder.newVar("X", 1, 3);
        var y = builder.newVar("Y", 1, 3);
        var z = builder.newVar("Z", 1, 9);
        
        // x + y = z
        builder.addRelation(ConstraintType.ADDITION, z, x, y);
        // x != y
        builder.addRelation(ConstraintType.DIFFERENT, x, y);
        
        Problem problem = builder.build();
        Checker checker = new Checker(problem);
        
        // x doit être dans 2 contraintes (addition et different)
        assertEquals(2, checker.getAffectedConstraintsCount(x));
        
        // y doit être dans 2 contraintes (addition et different)
        assertEquals(2, checker.getAffectedConstraintsCount(y));
        
        // z doit être dans 1 contrainte (addition seulement)
        assertEquals(1, checker.getAffectedConstraintsCount(z));
        
        System.out.println("Contraintes affectant X: " + checker.getAffectedConstraintsCount(x));
        System.out.println("Contraintes affectant Y: " + checker.getAffectedConstraintsCount(y));
        System.out.println("Contraintes affectant Z: " + checker.getAffectedConstraintsCount(z));
    }
    
    @Test
    public void testTargetedVerification() {
        ProblemBuilder builder = new ProblemBuilder();
        var a = builder.newVar("A", 1, 2);
        var b = builder.newVar("B", 1, 2);
        var c = builder.newVar("C", 1, 2);
        var d = builder.newVar("D", 1, 4);
        
        // a + b = d
        builder.addRelation(ConstraintType.ADDITION, d, a, b);
        // a != c (contrainte independante)
        builder.addRelation(ConstraintType.DIFFERENT, a, c);
        
        Problem problem = builder.build();
        Checker checker = new Checker(problem);
        
        // Configuration initiale valide
        a.init(1, 1);
        b.init(1, 1);
        c.init(2, 2);
        d.init(2, 2);
        
        assertTrue(checker.verifyAll(), "Configuration initiale doit être valide");
        
        // Modifier seulement c (qui n'affecte que la contrainte a != c)
        c.init(1, 1); // Maintenant a == c, donc contrainte violée
        assertFalse(checker.verifyAffectedConstraints(c), "Contrainte a != c doit être violée");
        
        // Mais la vérification ciblée sur d ne devrait pas détecter de problème
        assertTrue(checker.verifyAffectedConstraints(d), "Les contraintes affectant d sont toujours valides");
        
        // La vérification complète doit détecter le problème
        assertFalse(checker.verifyAll(), "Vérification complète doit détecter la violation");
    }
    
    @Test
    public void testPerformanceImprovement() {
        ProblemBuilder builder = new ProblemBuilder();
        var x = builder.newVar("X", 1, 10);
        var y = builder.newVar("Y", 1, 10);
        var z = builder.newVar("Z", 1, 10);
        var result = builder.newVar("Result", 1, 100);
        
        // Plusieurs contraintes
        builder.addRelation(ConstraintType.ADDITION, result, x, y);
        builder.addRelation(ConstraintType.DIFFERENT, x, y);
        builder.addRelation(ConstraintType.DIFFERENT, y, z);
        builder.addRelation(ConstraintType.DIFFERENT, x, z);
        
        Problem problem = builder.build();
        Checker checker = new Checker(problem);
        
        // Configuration valide
        x.init(1, 1);
        y.init(2, 2);
        z.init(3, 3);
        result.init(3, 3);
        
        // Compter les vérifications avec vérification complète
        checker.resetVerificationCount();
        assertTrue(checker.verifyAll());
        long fullVerifications = checker.getVerificationCount();
        
        // Compter les vérifications avec vérification ciblée sur x
        checker.resetVerificationCount();
        assertTrue(checker.verifyAffectedConstraints(x));
        long targetedVerifications = checker.getVerificationCount();
        
        System.out.println("Vérifications complètes: " + fullVerifications);
        System.out.println("Vérifications ciblées (x): " + targetedVerifications);
        
        // La vérification ciblée doit être plus efficace
        assertTrue(targetedVerifications < fullVerifications, 
                   "La vérification ciblée doit être plus efficace");
        assertTrue(targetedVerifications > 0, "Des vérifications doivent avoir lieu");
    }
    
    @Test
    public void testIsolatedVariableModification() {
        ProblemBuilder builder = new ProblemBuilder();
        var a = builder.newVar("A", 1, 5);
        var b = builder.newVar("B", 1, 5);
        var c = builder.newVar("C", 1, 5);
        var d = builder.newVar("D", 1, 5);
        
        // Deux contraintes indépendantes : a != b et c != d
        builder.addRelation(ConstraintType.DIFFERENT, a, b);
        builder.addRelation(ConstraintType.DIFFERENT, c, d);
        
        Problem problem = builder.build();
        Checker checker = new Checker(problem);
        
        // Configuration valide
        a.init(1, 1);
        b.init(2, 2);
        c.init(3, 3);
        d.init(4, 4);
        
        assertTrue(checker.verifyAll(), "Configuration initiale valide");
        
        // Modifier a pour violer a != b
        a.init(2, 2); // Maintenant a == b
        
        // La vérification ciblée sur a doit détecter le problème
        assertFalse(checker.verifyAffectedConstraints(a), "Contrainte a != b violée");
        
        // La vérification ciblée sur c ne doit pas détecter de problème
        assertTrue(checker.verifyAffectedConstraints(c), "Contraintes sur c toujours valides");
        
        // Mais la vérification complète doit détecter le problème
        assertFalse(checker.verifyAll(), "Vérification complète détecte la violation");
    }
}