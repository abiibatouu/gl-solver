package fr.univamu.solver;

public class TestCryptarithm {
    public static void main(String[] args) {
        System.out.println("=== Test du cryptarithme AB + BA = CBC ===");
        
        // Créer le solver
        ISolver solver = new Solver();
        solver.setVerbose(true); 
        
        // Définir les variables
        var a = solver.newVar("A", 1, 9);
        var b = solver.newVar("B", 1, 9);
        var c = solver.newVar("C", 1, 9);
        
        // Construire les expressions
        var ab = solver.expression(a, "*", 10, "+", b);    // AB = 10*A + B
        var ba = solver.expression(b, "*", 10, "+", a);    // BA = 10*B + A
        var cbc = solver.expression(c, "*", 100, "+", b, "*", 10, "+", c); // CBC = 100*C + 10*B + C
        var abPlusBa = solver.expression(ab, "+", ba);     // AB + BA
        
        // Ajouter la contrainte
        solver.addRelation(abPlusBa, "=", cbc);
        
        System.out.println("Résolution en cours...");
        long solutions = solver.solve();
        System.out.println("Nombre de solutions trouvées: " + solutions);
        System.out.println("Nœuds explorés: " + solver.getNodesCounter());
        
        System.out.println("\n=== Avec stratégie optimisée ===");
        solver.reduceAndCheckIntervalsStrategy();
        solutions = solver.solve();
        System.out.println("Nombre de solutions trouvées: " + solutions);
        System.out.println("Nœuds explorés: " + solver.getNodesCounter());
    }
}