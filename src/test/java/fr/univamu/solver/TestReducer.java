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
}