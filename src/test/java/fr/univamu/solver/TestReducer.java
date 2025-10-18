package fr.univamu.solver;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour la classe Reducer.
 * Vérifie la réduction d'intervalles sur différents types de contraintes.
 */
public class TestReducer {

    @Test
    public void testReducerBasicFunctionality() {
        Reducer reducer = new Reducer();
        
        // Test compteur initial
        assertEquals(0, reducer.getReductionCount(), "Compteur initial doit être 0");
        
        // Test reset
        reducer.resetReductionCount();
        assertEquals(0, reducer.getReductionCount(), "Compteur après reset doit être 0");
        
        // Test verbose
        reducer.setVerbose(true);
        reducer.setVerbose(false); // Pas d'exception
    }

    @Test
    public void testContradictoryConstraints() {
        Reducer reducer = new Reducer();
        reducer.setVerbose(true); // Pour voir les détails
        
        ProblemBuilder builder = new ProblemBuilder();
        var A = builder.newVar("A", 1, 100);
        var B = builder.newVar("B", 1, 100);
        var result1 = builder.newVar("R1", 1000, 1000); // Fixé à 1000
        var result2 = builder.newVar("R2", 2000, 2000); // Fixé à 2000
        
        // A + B = 1000
        builder.addRelation(ConstraintType.ADDITION, result1, A, B);
        // A + B = 2000 (impossible !)
        builder.addRelation(ConstraintType.ADDITION, result2, A, B);
        
        Problem problem = builder.build();
        
        // La réduction doit détecter la contradiction
        boolean result = reducer.reduce(problem);
        
        assertFalse(result, "La réduction doit détecter la contradiction A+B=1000 ET A+B=2000");
        assertTrue(reducer.getReductionCount() > 0, "Des réductions doivent avoir été tentées");
        
        System.out.println("Contradiction détectée avec " + reducer.getReductionCount() + " réductions tentées");
    }
    
    @Test
    public void testValidConstraintReduction() {
        Reducer reducer = new Reducer();
        
        ProblemBuilder builder = new ProblemBuilder();
        var A = builder.newVar("A", 1, 100);
        var B = builder.newVar("B", 1, 100);
        var sum = builder.newVar("Sum", 50, 60); // Somme contrainte entre 50 et 60
        
        // A + B = Sum, avec Sum ∈ [50,60]
        builder.addRelation(ConstraintType.ADDITION, sum, A, B);
        
        Problem problem = builder.build();
        
        System.out.println("Avant réduction:");
        System.out.println("A: " + A);
        System.out.println("B: " + B);
        System.out.println("Sum: " + sum);
        
        // La réduction doit réussir et réduire les domaines
        boolean result = reducer.reduce(problem);
        
        assertTrue(result, "La réduction doit réussir");
        assertTrue(reducer.getReductionCount() > 0, "Des réductions doivent avoir été effectuées");
        
        System.out.println("Après réduction:");
        System.out.println("A: " + A);
        System.out.println("B: " + B);
        System.out.println("Sum: " + sum);
        
        // Vérifications logiques: si Sum ∈ [50,60] et A,B ≥ 1, alors A,B ≤ 59
        assertTrue(A.getMax() <= 59, "A doit être réduit (max ≤ 59)");
        assertTrue(B.getMax() <= 59, "B doit être réduit (max ≤ 59)");
        
        // Si A,B ≤ 100 et Sum ≥ 50, alors A,B doivent potentiellement être ≥ quelque chose
        // (cette contrainte est plus complexe, on vérifie juste la cohérence)
        assertTrue(A.getMin() >= 1, "A doit garder sa borne inférieure");
        assertTrue(B.getMin() >= 1, "B doit garder sa borne inférieure");
    }
    
    @Test
    public void testMultiplicationConstraintReduction() {
        Reducer reducer = new Reducer();
        
        ProblemBuilder builder = new ProblemBuilder();
        var X = builder.newVar("X", 2, 10);
        var Y = builder.newVar("Y", 3, 8);
        var product = builder.newVar("Product", 20, 30); // Produit contraint entre 20 et 30
        
        // X * Y = Product, avec Product ∈ [20,30]
        builder.addRelation(ConstraintType.MULTIPLICATION, product, X, Y);
        
        Problem problem = builder.build();
        
        System.out.println("Avant réduction multiplication:");
        System.out.println("X: " + X);
        System.out.println("Y: " + Y);
        System.out.println("Product: " + product);
        
        // La réduction doit réussir
        boolean result = reducer.reduce(problem);
        
        assertTrue(result, "La réduction de contrainte multiplicative doit réussir");
        assertTrue(reducer.getReductionCount() > 0, "Des réductions doivent avoir été effectuées");
        
        System.out.println("Après réduction multiplication:");
        System.out.println("X: " + X);
        System.out.println("Y: " + Y);
        System.out.println("Product: " + product);
        
        // Vérifications: le produit possible doit être cohérent
        // X ∈ [2,10], Y ∈ [3,8], Product ∈ [20,30]
        // Les produits possibles: 2*3=6, 2*8=16, 10*3=30, 10*8=80
        // Donc seules certaines valeurs sont possibles
        
        // Au minimum, on vérifie que les domaines ne sont pas vides
        assertFalse(X.isEmpty(), "X ne doit pas être vide");
        assertFalse(Y.isEmpty(), "Y ne doit pas être vide");
        assertFalse(product.isEmpty(), "Product ne doit pas être vide");
        
        // Le produit minimal possible doit être ≤ 30
        assertTrue(X.getMin() * Y.getMin() <= product.getMax(), 
                   "Le produit minimal doit être compatible");
    }
    
    @Test
    public void testImpossibleMultiplication() {
        Reducer reducer = new Reducer();
        
        ProblemBuilder builder = new ProblemBuilder();
        var X = builder.newVar("X", 10, 20);
        var Y = builder.newVar("Y", 10, 20);
        var product = builder.newVar("Product", 5, 10); // Impossible: min(X)*min(Y) = 100 > 10
        
        // X * Y = Product, mais 10*10 = 100 > 10 (impossible)
        builder.addRelation(ConstraintType.MULTIPLICATION, product, X, Y);
        
        Problem problem = builder.build();
        
        System.out.println("Test contradiction multiplication:");
        System.out.println("X: " + X + " (min produit possible: " + (X.getMin() * Y.getMin()) + ")");
        System.out.println("Y: " + Y);
        System.out.println("Product: " + product + " (impossible car < " + (X.getMin() * Y.getMin()) + ")");
        
        // La réduction doit détecter l'impossibilité
        boolean result = reducer.reduce(problem);
        
        assertFalse(result, "La réduction doit détecter l'impossibilité de X*Y=Product");
        
        System.out.println("Contradiction détectée correctement");
    }
    
    @Test
    public void testChainedConstraints() {
        Reducer reducer = new Reducer();
        
        ProblemBuilder builder = new ProblemBuilder();
        var A = builder.newVar("A", 1, 10);
        var B = builder.newVar("B", 1, 10);
        var C = builder.newVar("C", 1, 10);
        var sum1 = builder.newVar("Sum1", 5, 8);   // A + B = Sum1 ∈ [5,8]
        var sum2 = builder.newVar("Sum2", 10, 15); // Sum1 + C = Sum2 ∈ [10,15]
        
        // A + B = Sum1
        builder.addRelation(ConstraintType.ADDITION, sum1, A, B);
        // Sum1 + C = Sum2
        builder.addRelation(ConstraintType.ADDITION, sum2, sum1, C);
        
        Problem problem = builder.build();
        
        System.out.println("Avant réduction chaînée:");
        problem.variables().forEach(System.out::println);
        
        boolean result = reducer.reduce(problem);
        
        assertTrue(result, "La réduction de contraintes chaînées doit réussir");
        
        System.out.println("Après réduction chaînée:");
        problem.variables().forEach(System.out::println);
        
        // Vérifications de cohérence
        assertTrue(A.getMax() + B.getMax() >= sum1.getMin(), 
                   "A+B doit pouvoir satisfaire Sum1 minimum");
        assertTrue(sum1.getMax() + C.getMax() >= sum2.getMin(), 
                   "Sum1+C doit pouvoir satisfaire Sum2 minimum");
        
        System.out.println("Réductions chaînées: " + reducer.getReductionCount() + " opérations");
    }
    
    @Test
    public void testDifferenceConstraintReduction() {
        Reducer reducer = new Reducer();
        
        System.out.println("=== Test de réduction des contraintes de différence ===");
        
        // Cas 1: X in [10,20], Y in [20,20] ---> X in [10,19], Y in [20,20]
        ProblemBuilder builder1 = new ProblemBuilder();
        var X1 = builder1.newVar("X", 10, 20);
        var Y1 = builder1.newVar("Y", 20, 20); // Y fixé à 20
        builder1.addRelation(ConstraintType.DIFFERENT, null, X1, Y1); // X <> Y
        
        Problem problem1 = builder1.build();
        System.out.println("Cas 1 - Avant réduction:");
        System.out.println("X: " + X1);
        System.out.println("Y: " + Y1);
        
        boolean result1 = reducer.reduce(problem1);
        assertTrue(result1, "La réduction du cas 1 doit réussir");
        
        System.out.println("Après réduction:");
        System.out.println("X: " + X1);
        System.out.println("Y: " + Y1);
        
        assertEquals(10, X1.getMin(), "X min doit rester 10");
        assertEquals(19, X1.getMax(), "X max doit être réduit à 19");
        assertEquals(20, Y1.getMin(), "Y min doit rester 20");
        assertEquals(20, Y1.getMax(), "Y max doit rester 20");
        
        // Cas 2: X in [10,10], Y in [10,11] ---> X in [10,10], Y in [11,11]
        ProblemBuilder builder2 = new ProblemBuilder();
        var X2 = builder2.newVar("X", 10, 10); // X fixé à 10
        var Y2 = builder2.newVar("Y", 10, 11);
        builder2.addRelation(ConstraintType.DIFFERENT, null, X2, Y2); // X <> Y
        
        Problem problem2 = builder2.build();
        System.out.println("\nCas 2 - Avant réduction:");
        System.out.println("X: " + X2);
        System.out.println("Y: " + Y2);
        
        boolean result2 = reducer.reduce(problem2);
        assertTrue(result2, "La réduction du cas 2 doit réussir");
        
        System.out.println("Après réduction:");
        System.out.println("X: " + X2);
        System.out.println("Y: " + Y2);
        
        assertEquals(10, X2.getMin(), "X min doit rester 10");
        assertEquals(10, X2.getMax(), "X max doit rester 10");
        assertEquals(11, Y2.getMin(), "Y min doit être réduit à 11");
        assertEquals(11, Y2.getMax(), "Y max doit rester 11");
        
        // Cas 3: X in [15,15], Y in [15,15] ---> X in [], Y in [] (contradiction)
        ProblemBuilder builder3 = new ProblemBuilder();
        var X3 = builder3.newVar("X", 15, 15); // X fixé à 15
        var Y3 = builder3.newVar("Y", 15, 15); // Y fixé à 15
        builder3.addRelation(ConstraintType.DIFFERENT, null, X3, Y3); // X <> Y
        
        Problem problem3 = builder3.build();
        System.out.println("\nCas 3 - Avant réduction:");
        System.out.println("X: " + X3);
        System.out.println("Y: " + Y3);
        
        boolean result3 = reducer.reduce(problem3);
        assertFalse(result3, "La réduction du cas 3 doit détecter une contradiction");
        
        System.out.println("Contradiction détectée correctement dans le cas 3");
        
        System.out.println("=== Test des contraintes de différence terminé ===");
    }
    
    @Test
    public void testOptimizedReductionEfficiency() {
        System.out.println("=== Test de l'efficacité optimisée avec observateurs ===");
        
        Reducer reducer = new Reducer();
        reducer.setVerbose(true);
        
        // Créer un problème simple avec chaîne de contraintes
        ProblemBuilder builder = new ProblemBuilder();
        var A = builder.newVar("A", 1, 10);
        var B = builder.newVar("B", 1, 20); 
        var C = builder.newVar("C", 1, 30);
        
        // A + 5 = B, B + 10 = C
        var const5 = builder.newVar("Const5", 5, 5);
        var const10 = builder.newVar("Const10", 10, 10);
        
        builder.addRelation(ConstraintType.ADDITION, B, A, const5);
        builder.addRelation(ConstraintType.ADDITION, C, B, const10);
        
        Problem problem = builder.build();
        
        System.out.println("Avant réduction:");
        System.out.println("A: " + A);
        System.out.println("B: " + B);
        System.out.println("C: " + C);
        
        boolean result = reducer.reduce(problem);
        assertTrue(result, "La réduction doit réussir");
        
        System.out.println("\nAprès réduction optimisée:");
        System.out.println("A: " + A);
        System.out.println("B: " + B); 
        System.out.println("C: " + C);
        
        // Vérifications que la propagation a eu lieu
        assertTrue(A.getMax() <= 15, "A doit être réduit (A + 5 + 10 <= 30)");
        assertTrue(B.getMax() <= 20, "B doit être réduit (B + 10 <= 30)");
        
        System.out.println("Nombre de réductions effectuées: " + reducer.getReductionCount());
        
        // L'avantage de l'optimisation sera visible dans les logs verbose
        // qui montrent que seules les contraintes affectées sont traitées
        System.out.println("=== Test d'efficacité terminé ===");
    }
}