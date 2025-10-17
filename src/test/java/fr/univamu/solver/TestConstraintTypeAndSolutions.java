package fr.univamu.solver;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests pour ConstraintType, Assignment et Solutions.
 * Valide le refactoring des types de contraintes et la gestion des solutions.
 */
public class TestConstraintTypeAndSolutions {

    @Test
    public void testConstraintTypeEnum() {
        // Test des symboles
        assertEquals('+', ConstraintType.ADDITION.getSymbol());
        assertEquals('#', ConstraintType.DIFFERENT.getSymbol());
        assertEquals('=', ConstraintType.EQUALS.getSymbol());
        
        // Test fromSymbol
        assertEquals(ConstraintType.ADDITION, ConstraintType.fromSymbol('+'));
        assertEquals(ConstraintType.MULTIPLICATION, ConstraintType.fromSymbol('*'));
        
        // Test des types
        assertTrue(ConstraintType.ADDITION.isArithmetic());
        assertFalse(ConstraintType.EQUALS.isArithmetic());
        assertTrue(ConstraintType.GREATER_THAN.isComparison());
        assertFalse(ConstraintType.ADDITION.isComparison());
    }
    
    @Test
    public void testConstraintTypeFromSymbolException() {
        assertThrows(IllegalArgumentException.class, () -> {
            ConstraintType.fromSymbol('?');
        });
    }
    
    @Test
    public void testAssignmentRecord() {
        // Creation d'un assignment
        Assignment assignment = new Assignment(java.util.Map.of("A", 5, "B", 3));
        
        // Tests des methodes
        assertEquals(Integer.valueOf(5), assignment.getValue("A"));
        assertEquals(Integer.valueOf(3), assignment.getValue("B"));
        assertNull(assignment.getValue("C"));
        
        assertTrue(assignment.hasValue("A"));
        assertFalse(assignment.hasValue("C"));
        
        assertEquals(java.util.Set.of("A", "B"), assignment.getVariableNames());
        
        // Test toString
        String str = assignment.toString();
        assertTrue(str.contains("A=5"));
        assertTrue(str.contains("B=3"));
    }
    
    @Test
    public void testAssignmentFromVariables() {
        Variable a = new Variable("A");
        a.init(10, 10); // Variable constante
        Variable b = new Variable("B");
        b.init(20, 20); // Variable constante
        Variable anonymous = new Variable(); // Sans nom
        anonymous.init(30, 30);
        
        Assignment assignment = Assignment.from(java.util.List.of(a, b, anonymous));
        
        assertEquals(Integer.valueOf(10), assignment.getValue("A"));
        assertEquals(Integer.valueOf(20), assignment.getValue("B"));
        assertNull(assignment.getValue("anonymous")); // Variable anonyme ignoree
        assertEquals(2, assignment.values().size());
    }
    
    @Test
    public void testSolutionsClass() {
        Solutions solutions = new Solutions();
        
        // Test etat initial
        assertEquals(0, solutions.getCount());
        assertFalse(solutions.hasSolutions());
        assertTrue(solutions.getAll().isEmpty());
        assertNull(solutions.getFirst());
        assertNull(solutions.getLast());
        
        // Ajout de solutions
        Variable x = new Variable("X");
        x.init(1, 1);
        Variable y = new Variable("Y");
        y.init(2, 2);
        
        solutions.addSolution(java.util.List.of(x, y));
        
        assertEquals(1, solutions.getCount());
        assertTrue(solutions.hasSolutions());
        assertEquals(1, solutions.getAll().size());
        
        Assignment first = solutions.getFirst();
        assertNotNull(first);
        assertEquals(Integer.valueOf(1), first.getValue("X"));
        assertEquals(Integer.valueOf(2), first.getValue("Y"));
        
        // Test de la solution par index
        assertEquals(first, solutions.getSolution(0));
    }
    
    @Test
    public void testSolutionsDisplayControl() {
        Solutions solutions = new Solutions();
        
        // Test controle d'affichage
        assertTrue(solutions.isDisplayEnabled()); // Par defaut active
        
        solutions.setDisplayEnabled(false);
        assertFalse(solutions.isDisplayEnabled());
        
        // Ajout solution avec affichage desactive
        Variable x = new Variable("X");
        x.init(42, 42);
        solutions.addSolution(java.util.List.of(x));
        
        assertEquals(1, solutions.getCount());
    }
    
    @Test
    public void testSolutionsFilter() {
        Solutions solutions = new Solutions();
        
        // Ajout de plusieurs solutions
        for (int i = 1; i <= 5; i++) {
            Variable x = new Variable("X");
            x.init(i, i);
            solutions.addSolution(java.util.List.of(x));
        }
        
        // Filtre les solutions avec X > 3
        var filtered = solutions.filter(assignment -> 
            assignment.getValue("X") != null && assignment.getValue("X") > 3);
        
        assertEquals(2, filtered.size()); // 4 et 5
        assertTrue(filtered.stream().allMatch(a -> a.getValue("X") > 3));
    }
    
    @Test
    public void testSolverWithNewSolutionsInterface() {
        Solver solver = new Solver();
        
        Variable a = solver.newVar("A", 1, 2);
        Variable b = solver.newVar("B", 1, 2);
        solver.addAllDiffRelation(a, b);
        
        // Test que getSolutions() renvoie null avant solve()
        assertNull(solver.getSolutions());
        
        long count = solver.solve();
        
        // Test apres solve()
        Solutions solutions = solver.getSolutions();
        assertNotNull(solutions);
        assertEquals(count, solutions.getCount());
        assertTrue(solutions.hasSolutions());
        
        // Verification des solutions trouvees
        assertEquals(2, count); // (A=1,B=2) et (A=2,B=1)
        assertEquals(2, solutions.getAll().size());
        
        // Test que toutes les solutions ont A != B
        for (Assignment assignment : solutions.getAll()) {
            Integer valueA = assignment.getValue("A");
            Integer valueB = assignment.getValue("B");
            assertNotNull(valueA);
            assertNotNull(valueB);
            assertNotEquals(valueA, valueB);
        }
    }
    
    @Test
    public void testConstraintWithNewType() {
        // Test constructeur avec ConstraintType
        Variable a = new Variable("A");
        Variable b = new Variable("B");
        Variable result = new Variable("R");
        
        Constraint c1 = new Constraint(ConstraintType.ADDITION, result, a, b);
        assertEquals(ConstraintType.ADDITION, c1.type());
        assertEquals('+', c1.getTypeSymbol());
        
        Constraint c2 = new Constraint(ConstraintType.DIFFERENT, a, b);
        assertEquals(ConstraintType.DIFFERENT, c2.type());
        assertNull(c2.result());
        
        // Test constructeur deprecated avec char
        @SuppressWarnings("deprecation")
        Constraint c3 = new Constraint('*', result, a, b);
        assertEquals(ConstraintType.MULTIPLICATION, c3.type());
    }
}