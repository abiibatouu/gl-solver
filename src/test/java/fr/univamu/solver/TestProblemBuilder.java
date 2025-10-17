package fr.univamu.solver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

public class TestProblemBuilder {

    @Test
    void testNewVar() {
        var builder = new ProblemBuilder();
        var x = builder.newVar("X", 1, 10);
        
        assertEquals("X", x.getName());
        assertEquals(1, x.getMin());
        assertEquals(10, x.getMax());
        assertEquals(1, builder.getVariableCount());
    }

    @Test
    void testNewConstant() {
        var builder = new ProblemBuilder();
        var five = builder.newConstant(5);
        
        assertEquals(5, five.getMin());
        assertEquals(5, five.getMax());
        assertTrue(five.isOneValue());
        assertEquals(1, builder.getVariableCount());
    }

    @Test
    void testAddAllDiffRelation() {
        var builder = new ProblemBuilder();
        var a = builder.newVar("A", 1, 3);
        var b = builder.newVar("B", 1, 3);
        var c = builder.newVar("C", 1, 3);
        
        builder.addAllDiffRelation(a, b, c);
        
        // Pour 3 variables, on doit avoir 3 contraintes all-diff: A#B, A#C, B#C
        assertEquals(3, builder.getConstraintCount());
    }

    @Test
    void testAddRelationVariableConstant() {
        var builder = new ProblemBuilder();
        var x = builder.newVar("X", 1, 10);
        
        builder.addRelation(x, "=", 5);
        
        assertEquals(2, builder.getVariableCount()); // x + constante 5
        assertEquals(1, builder.getConstraintCount());
    }

    @Test
    void testAddRelationVariables() {
        var builder = new ProblemBuilder();
        var x = builder.newVar("X", 1, 10);
        var y = builder.newVar("Y", 1, 10);
        
        builder.addRelation(x, "<>", y);
        
        assertEquals(2, builder.getVariableCount());
        assertEquals(1, builder.getConstraintCount());
    }

    @Test
    void testSimpleExpression() {
        var builder = new ProblemBuilder();
        var a = builder.newVar("A", 1, 5);
        var b = builder.newVar("B", 2, 6);
        
        var result = builder.expression(a, "+", b);
        
        assertEquals(3, builder.getVariableCount()); // a, b, result
        assertEquals(1, builder.getConstraintCount()); // a + b = result
    }

    @Test
    void testComplexExpression() {
        var builder = new ProblemBuilder();
        var a = builder.newVar("A", 1, 5);
        var b = builder.newVar("B", 2, 6);
        
        // a + b * 3
        var result = builder.expression(a, "+", b, "*", 3);
        
        assertEquals(5, builder.getVariableCount()); // a, b, constante 3, intermediaire, result
        assertEquals(2, builder.getConstraintCount()); // b * 3 = temp, a + temp = result
    }

    @Test
    void testExpressionWithInteger() {
        var builder = new ProblemBuilder();
        var x = builder.newVar("X", 1, 10);
        
        var result = builder.expression(x, "*", 2);
        
        assertEquals(3, builder.getVariableCount()); // x, constante 2, result
        assertEquals(1, builder.getConstraintCount());
    }

    @Test
    void testInvalidExpression() {
        var builder = new ProblemBuilder();
        var x = builder.newVar("X", 1, 10);
        
        // Expression invalide (nombre pair de termes)
        assertThrows(IllegalArgumentException.class, () -> {
            builder.expression(x, "+");
        });
    }

    @Test
    void testInvalidOperator() {
        var builder = new ProblemBuilder();
        var x = builder.newVar("X", 1, 10);
        var y = builder.newVar("Y", 1, 10);
        
        assertThrows(IllegalArgumentException.class, () -> {
            builder.expression(x, "%", y);
        });
    }

    @Test
    void testInvalidRelation() {
        var builder = new ProblemBuilder();
        var x = builder.newVar("X", 1, 10);
        var y = builder.newVar("Y", 1, 10);
        
        assertThrows(IllegalArgumentException.class, () -> {
            builder.addRelation(x, "!=", y);
        });
    }

    @Test
    void testBuildProblem() {
        var builder = new ProblemBuilder();
        var x = builder.newVar("X", 1, 10);
        var y = builder.newVar("Y", 1, 10);
        builder.addRelation(x, "=", y);
        
        var problem = builder.build();
        
        assertEquals(2, problem.getVariableCount());
        assertEquals(1, problem.getConstraintCount());
        assertEquals("Problem[2 variables, 1 constraints]", problem.toString());
    }

    @Test
    void testProblemValidation() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Problem(null, List.of());
        });
        
        assertThrows(IllegalArgumentException.class, () -> {
            new Problem(List.of(), null);
        });
    }
}