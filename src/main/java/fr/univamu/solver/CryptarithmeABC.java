package fr.univamu.solver;

public class CryptarithmeABC {
    public static void main(String[] args) {
        System.out.println("=== Cryptarithme: AB + B = CC ===");
        System.out.println("Où AB = 10*A + B et CC = 11*C");
        System.out.println("Équation: 10*A + 2*B = 11*C");
        System.out.println("Contraintes: A∈[1,9], B∈[0,9], C∈[1,9], tous différents");
        System.out.println();
        
        // Créer le solver
        ISolver solver = new Solver();
        solver.setVerbose(true);
        
        // Définir les variables
        var a = solver.newVar("A", 1, 9);  // A ne peut pas être 0
        var b = solver.newVar("B", 0, 9);  // B peut être 0
        var c = solver.newVar("C", 1, 9);  // C ne peut pas être 0
        
        // Contrainte all-different: A, B, C doivent être distincts
        solver.addAllDiffRelation(a, b, c);
        
        // Construire les expressions
        var ab = solver.expression(a, "*", 10, "+", b);    // AB = 10*A + B
        var cc = solver.expression(c, "*", 11);            // CC = 11*C
        var abPlusB = solver.expression(ab, "+", b);       // AB + B
        
        // Ajouter la contrainte: AB + B = CC
        solver.addRelation(abPlusB, "=", cc);
        
        System.out.println("=== Résolution avec stratégie de base ===");
        long solutions = solver.solve();
        long nodes = solver.getNodesCounter();
        System.out.println("Nombre de solutions trouvées: " + solutions);
        System.out.println("Nœuds explorés: " + nodes);
        
        if (solutions > 0) {
            System.out.println("\nVérification des solutions trouvées:");
            // Les solutions ont été affichées par le solver verbose
        }
        
        System.out.println("\n=== Résolution avec stratégie optimisée ===");
        solver.reduceAndCheckIntervalsStrategy();
        long solutionsOptimized = solver.solve();
        long nodesOptimized = solver.getNodesCounter();
        System.out.println("Nombre de solutions trouvées: " + solutionsOptimized);
        System.out.println("Nœuds explorés: " + nodesOptimized);
        
        // Calcul de l'amélioration
        if (nodes > 0) {
            double improvement = (double) nodes / nodesOptimized;
            System.out.println("Amélioration: " + String.format("%.1f", improvement) + "x plus rapide");
        }
    }
}