package fr.univamu.solver;

import java.util.List;

/**
 * Stratégie avancée avec réduction d'intervalles et vérifications optimisées.
 * Utilise la classe Reducer pour une réduction robuste et testée.
 */
public class ReduceAndCheckIntervalsStrategy implements IStrategy {
    
    private final Reducer reducer = new Reducer();
    
    @Override
    public boolean before(Problem problem) {
        if (problem == null) return false;
        
        // Active le mode verbose pour debug
        reducer.setVerbose(true);
        
        // Utilise Reducer pour la simplification avant recherche
        return reducer.reduce(problem);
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
        
        // Vérification avec réduction d'intervalles après modification
        boolean constraintsOk;
        if (modifiedVariable == null) {
            constraintsOk = checker.verifyAll();
        } else {
            constraintsOk = checker.verifyAffectedConstraints(modifiedVariable);
        }
        
        // Applique la réduction d'intervalles si les contraintes de base sont satisfaites
        if (constraintsOk && checker.getProblem() != null) {
            return reducer.reduce(checker.getProblem());
        }
        
        return constraintsOk;
    }
    
    /**
     * Retourne le nombre de réductions effectuées par cette stratégie.
     */
    public long getReductionCount() {
        return reducer.getReductionCount();
    }
    
    /**
     * Active/désactive le mode verbose pour la réduction.
     */
    public void setVerbose(boolean verbose) {
        reducer.setVerbose(verbose);
    }
}