package fr.univamu.solver;

/**
 * Démonstration des capacités d'AlwaysReduceStrategy
 */
public class AlwaysReduceStrategyDemo {
    
    public static void main(String[] args) {
        System.out.println("=== Démonstration AlwaysReduceStrategy ===\n");
        
        // Test 1: Problème simple avec comparaison
        System.out.println("1. Problème simple: x + y = 10, x < y");
        
        // Solver avec DefaultStrategy
        ISolver defaultSolver = new Solver();
        var x1 = defaultSolver.newVar("x", 1, 9);
        var y1 = defaultSolver.newVar("y", 1, 9);
        defaultSolver.addRelation(defaultSolver.expression(x1, "+", y1), "=", 10);
        defaultSolver.addRelation(x1, "<", y1);
        
        long start = System.nanoTime();
        long defaultSolutions = defaultSolver.solve();
        long defaultTime = System.nanoTime() - start;
        
        System.out.println("DefaultStrategy: " + defaultSolutions + " solutions en " + (defaultTime/1_000_000.0) + " ms");
        
        // Solver avec AlwaysReduceStrategy
        ISolver alwaysSolver = new Solver();
        ((Solver)alwaysSolver).alwaysReduceStrategy();
        AlwaysReduceStrategy strategy = (AlwaysReduceStrategy) ((Solver)alwaysSolver).getStrategy();
        strategy.setVerbose(false); // Pas de traces pour la démo
        
        var x2 = alwaysSolver.newVar("x", 1, 9);
        var y2 = alwaysSolver.newVar("y", 1, 9);
        alwaysSolver.addRelation(alwaysSolver.expression(x2, "+", y2), "=", 10);
        alwaysSolver.addRelation(x2, "<", y2);
        
        start = System.nanoTime();
        long alwaysSolutions = alwaysSolver.solve();
        long alwaysTime = System.nanoTime() - start;
        
        System.out.println("AlwaysReduceStrategy: " + alwaysSolutions + " solutions en " + (alwaysTime/1_000_000.0) + " ms");
        System.out.println("Réductions effectuées: " + strategy.getReductionCount());
        System.out.println("Gain de temps: " + (defaultTime > alwaysTime ? "+" : "") + 
                         String.format("%.1f%%", (double)(alwaysTime - defaultTime) / defaultTime * 100));
        
        // Test 2: Cryptarithm complexe
        System.out.println("\n2. Cryptarithm: SEND + MORE = MONEY (version simplifiée)");
        
        ISolver cryptSolver = new Solver();
        ((Solver)cryptSolver).alwaysReduceStrategy();
        AlwaysReduceStrategy cryptStrategy = (AlwaysReduceStrategy) ((Solver)cryptSolver).getStrategy();
        
        // Variables (lettres différentes)
        var s = cryptSolver.newVar("S", 1, 9);  // Premier chiffre, ne peut pas être 0
        var e = cryptSolver.newVar("E", 0, 9);
        var n = cryptSolver.newVar("N", 0, 9);
        var d = cryptSolver.newVar("D", 0, 9);
        var m = cryptSolver.newVar("M", 1, 9);  // Premier chiffre, ne peut pas être 0
        var o = cryptSolver.newVar("O", 0, 9);
        var r = cryptSolver.newVar("R", 0, 9);
        var y = cryptSolver.newVar("Y", 0, 9);
        
        // Contraintes: toutes les lettres sont différentes
        cryptSolver.addRelation(s, "<>", e);
        cryptSolver.addRelation(s, "<>", n);
        cryptSolver.addRelation(s, "<>", d);
        cryptSolver.addRelation(s, "<>", m);
        cryptSolver.addRelation(s, "<>", o);
        cryptSolver.addRelation(s, "<>", r);
        cryptSolver.addRelation(s, "<>", y);
        
        cryptSolver.addRelation(e, "<>", n);
        cryptSolver.addRelation(e, "<>", d);
        cryptSolver.addRelation(e, "<>", m);
        cryptSolver.addRelation(e, "<>", o);
        cryptSolver.addRelation(e, "<>", r);
        cryptSolver.addRelation(e, "<>", y);
        
        cryptSolver.addRelation(n, "<>", d);
        cryptSolver.addRelation(n, "<>", m);
        cryptSolver.addRelation(n, "<>", o);
        cryptSolver.addRelation(n, "<>", r);
        cryptSolver.addRelation(n, "<>", y);
        
        cryptSolver.addRelation(d, "<>", m);
        cryptSolver.addRelation(d, "<>", o);
        cryptSolver.addRelation(d, "<>", r);
        cryptSolver.addRelation(d, "<>", y);
        
        cryptSolver.addRelation(m, "<>", o);
        cryptSolver.addRelation(m, "<>", r);
        cryptSolver.addRelation(m, "<>", y);
        
        cryptSolver.addRelation(o, "<>", r);
        cryptSolver.addRelation(o, "<>", y);
        
        cryptSolver.addRelation(r, "<>", y);
        
        start = System.nanoTime();
        long cryptSolutions = cryptSolver.solve();
        long cryptTime = System.nanoTime() - start;
        
        System.out.println("Solutions trouvées: " + cryptSolutions);
        System.out.println("Temps de résolution: " + (cryptTime/1_000_000.0) + " ms");
        System.out.println("Réductions effectuées: " + cryptStrategy.getReductionCount());
        
        // Test 3: Problème avec arithmétique
        System.out.println("\n3. Problème arithmétique: a*b + c = d, a < b < c < d");
        
        ISolver arithSolver = new Solver();
        ((Solver)arithSolver).alwaysReduceStrategy();
        AlwaysReduceStrategy arithStrategy = (AlwaysReduceStrategy) ((Solver)arithSolver).getStrategy();
        
        var a = arithSolver.newVar("a", 1, 5);
        var b = arithSolver.newVar("b", 1, 5);
        var c = arithSolver.newVar("c", 1, 5);
        var d_var = arithSolver.newVar("d", 1, 25);
        
        // a * b + c = d
        var product = arithSolver.expression(a, "*", b);
        var sum = arithSolver.expression(product, "+", c);
        arithSolver.addRelation(sum, "=", d_var);
        
        // a < b < c < d
        arithSolver.addRelation(a, "<", b);
        arithSolver.addRelation(b, "<", c);
        arithSolver.addRelation(c, "<", d_var);
        
        start = System.nanoTime();
        long arithSolutions = arithSolver.solve();
        long arithTime = System.nanoTime() - start;
        
        System.out.println("Solutions trouvées: " + arithSolutions);
        System.out.println("Temps de résolution: " + (arithTime/1_000_000.0) + " ms");
        System.out.println("Réductions effectuées: " + arithStrategy.getReductionCount());
        
        System.out.println("\n=== Résumé ===");
        System.out.println("AlwaysReduceStrategy utilise la réduction continue pour maintenir");
        System.out.println("l'espace de recherche au minimum, avec backup/restore pour les");
        System.out.println("explorations qui modifient plusieurs domaines simultanément.");
        System.out.println("Stratégie de choix: first-fail (plus petit domaine)");
        System.out.println("Stratégie d'exploration: dichotomie pour réduire rapidement l'espace");
    }
}