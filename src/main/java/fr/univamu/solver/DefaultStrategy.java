package fr.univamu.solver;

import java.util.List;

/**
 * Stratégie par défaut du solver.
 * Implémente les choix de base actuels sans optimisations particulières.
 */
public class DefaultStrategy implements IStrategy {
    
    @Override
    public boolean before(Problem problem) {
        // Aucune simplification par défaut
        return problem != null;
    }
    
    @Override
    public Variable chooseVariable(List<Variable> variables) {
        if (variables == null) return null;
        
        // Choisit la variable avec le plus petit domaine (heuristique actuelle de Solver)
        Variable best = null;
        for (Variable v : variables) {
            if (v.isOneValue()) continue; // Ignore les variables déjà instanciées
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
            return 0; // Pas d'exploration possible
        }
        
        // Logique de calcul du pas identique à celle de Solver actuel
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
        
        // Utilise la vérification ciblée si une variable a été modifiée
        if (modifiedVariable == null) {
            return checker.verifyAll();
        } else {
            return checker.verifyAffectedConstraints(modifiedVariable);
        }
    }
}