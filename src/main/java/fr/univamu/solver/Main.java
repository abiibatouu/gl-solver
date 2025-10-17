package fr.univamu.solver;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Cryptarithmetic AB+BA=CBC ===");
        solveCryptarithmABBA();
        
        System.out.println("\n=== Cryptarithmetic AB+B=CC ===");
        solveCryptarithmABB();
    }
    
    private static void solveCryptarithmABBA() {
        var solver = new Solver();
        
        // Variables pour les chiffres A, B, C
        var A = solver.newVar("A", 1, 9);  // A ne peut pas être 0 (premier chiffre)
        var B = solver.newVar("B", 0, 9);
        var C = solver.newVar("C", 1, 9);  // C ne peut pas être 0 (premier chiffre)
        
        // AB + BA = CBC
        // 10*A + B + 10*B + A = 100*C + 10*B + C
        // 11*A + 11*B = 101*C
        // 11*(A + B) = 101*C
        
        var AB = solver.expression(10, "*", A, "+", B);
        var BA = solver.expression(10, "*", B, "+", A);
        var CBC = solver.expression(100, "*", C, "+", 10, "*", B, "+", C);
        
        var sum = solver.expression(AB, "+", BA);
        solver.eq(sum, CBC);
        
        System.out.println("Solutions found: " + solver.solve());
        
        // Demonstration de l'interface Solutions
        Solutions solutions = solver.getSolutions();
        if (solutions != null && solutions.hasSolutions()) {
            System.out.println("First solution: " + solutions.getFirst());
        }
    }
    
    private static void solveCryptarithmABB() {
        var solver = new Solver();
        
        // Variables pour les chiffres A, B, C
        var A = solver.newVar("A", 1, 9);  // A ne peut pas être 0 (premier chiffre)
        var B = solver.newVar("B", 0, 9);
        var C = solver.newVar("C", 1, 9);  // C ne peut pas être 0 (premier chiffre)
        
        // AB + B = CC
        // 10*A + B + B = 10*C + C
        // 10*A + 2*B = 11*C
        
        var AB = solver.expression(10, "*", A, "+", B);
        var CC = solver.expression(10, "*", C, "+", C);
        var left = solver.expression(AB, "+", B);
        
        solver.eq(left, CC);
        
        System.out.println("Solutions found: " + solver.solve());
    }
}