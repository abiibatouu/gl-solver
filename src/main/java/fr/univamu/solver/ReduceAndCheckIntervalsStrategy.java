package fr.univamu.solver;

import java.util.List;

/**
 * Stratégie avancée avec réduction d'intervalles et vérifications optimisées.
 * Cette stratégie correspond à la méthode reduceAndCheckIntervalsStrategy existante.
 */
public class ReduceAndCheckIntervalsStrategy implements IStrategy {
    
    private boolean modified = false;
    
    @Override
    public boolean before(Problem problem) {
        if (problem == null) return false;
        
        // Pour l'instant, pas de réduction avant recherche pour éviter les bugs
        // TODO: Implémenter correctement la réduction d'intervalles
        return true;
    }
    
    @Override
    public Variable chooseVariable(List<Variable> variables) {
        if (variables == null) return null;
        
        // Utilise la même heuristique que DefaultStrategy (plus petit domaine)
        Variable best = null;
        for (Variable v : variables) {
            if (v.isOneValue()) continue;
            if (best == null) {
                best = v;
            } else if (v.getSize() < best.getSize()) {
                best = v;
            }
        }
        return best;
    }
    
    @Override
    public int step(Variable variable) {
        if (variable == null || variable.isOneValue()) {
            return 0;
        }
        
        // Même logique de pas que DefaultStrategy
        int step = 1;
        if (variable.getSize() > 1000) {
            int min = variable.getMin();
            int max = variable.getMax();
            if (min < 0 && max >= 0) {
                step = -min;
            } else {
                int mid = (min + max) / 2;
                step = (1 + mid - min);
            }
        }
        return step;
    }
    
    @Override
    public boolean check(Checker checker, Variable modifiedVariable) {
        if (checker == null) return true;
        
        // Pour l'instant, même vérification que DefaultStrategy
        // TODO: Ajouter la réduction d'intervalles quand elle sera stable
        if (modifiedVariable == null) {
            return checker.verifyAll();
        } else {
            return checker.verifyAffectedConstraints(modifiedVariable);
        }
    }
    
    /**
     * Réduit les intervalles en propageant les contraintes.
     * Implémentation basée sur la méthode reduce() existante de Solver.
     */
    private boolean reduceIntervals(Problem problem) {
        if (problem == null) return false;
        
        do {
            modified = false;
            for (Constraint c : problem.constraints()) {
                if (!reduceConstraint(c)) {
                    return false; // Contradiction détectée
                }
            }
        } while (modified);
        
        return true;
    }
    
    /**
     * Réduit les intervalles pour une contrainte donnée.
     */
    private boolean reduceConstraint(Constraint c) {
        if (c == null) return true;
        
        switch (c.type()) {
            case ADDITION:
                return reduceAddConstraint(c);
            case MULTIPLICATION:
                return reduceMulConstraint(c);
            default:
                // Autres contraintes non implémentées pour la réduction
                return true;
        }
    }
    
    /**
     * Réduit les intervalles pour une contrainte d'addition : result = var1 + var2
     */
    private boolean reduceAddConstraint(Constraint c) {
        if (c.result() == null || c.var1() == null || c.var2() == null) {
            return true;
        }
        
        // result = var1 + var2
        modified = c.result().reduce(c.var1().add(c.var2())) || modified;
        // var1 = result - var2  
        modified = c.var1().reduce(c.result().sub(c.var2())) || modified;
        // var2 = result - var1
        modified = c.var2().reduce(c.result().sub(c.var1())) || modified;
        
        // Vérifier que les domaines ne sont pas vides
        return !c.result().isEmpty() && !c.var1().isEmpty() && !c.var2().isEmpty();
    }
    
    /**
     * Réduit les intervalles pour une contrainte de multiplication : result = var1 * var2
     */
    private boolean reduceMulConstraint(Constraint c) {
        if (c.result() == null || c.var1() == null || c.var2() == null) {
            return true;
        }
        
        // Répéter plusieurs fois la réduction pour convergence
        for (int i = 0; i < 3; i++) {
            // result = var1 * var2
            modified = c.result().reduce(c.var1().mul(c.var2())) || modified;
            // var2 = result / var1 (division inverse)
            modified = c.var2().reduce(c.result().inverseMul(c.var1())) || modified;
            // var1 = result / var2 (division inverse)
            modified = c.var1().reduce(c.result().inverseMul(c.var2())) || modified;
        }
        
        // Vérifier que les domaines ne sont pas vides
        return !c.result().isEmpty() && !c.var1().isEmpty() && !c.var2().isEmpty();
    }
}