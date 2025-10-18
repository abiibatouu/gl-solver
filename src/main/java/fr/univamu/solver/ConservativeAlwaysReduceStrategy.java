package fr.univamu.solver;

import java.util.List;

/**
 * Version conservative d'AlwaysReduceStrategy pour diagnostiquer le problème des N-Reines.
 * Cette version n'effectue pas de réduction initiale agressive.
 */
public class ConservativeAlwaysReduceStrategy implements IStrategy {
    
    private final Reducer reducer;
    private final Backup backup;
    private boolean verbose = false;
    
    public ConservativeAlwaysReduceStrategy() {
        this.reducer = new Reducer();
        this.backup = new Backup();
    }
    
    public void setVerbose(boolean verbose) {
        this.verbose = verbose;
        this.reducer.setVerbose(verbose);
    }
    
    public long getReductionCount() {
        return reducer.getReductionCount();
    }
    
    @Override
    public boolean before(Problem problem) {
        if (verbose) {
            System.out.println("=== ConservativeAlwaysReduceStrategy: Pas de réduction initiale ===");
        }
        
        // NE PAS faire de réduction initiale - laisser le solveur explorer normalement
        return true; // Toujours OK
    }
    
    @Override
    public Variable chooseVariable(List<Variable> variables) {
        if (variables.isEmpty()) {
            return null;
        }
        
        // Stratégie : choisir la variable avec le plus petit domaine (first-fail principle)
        Variable chosen = null;
        int minDomainSize = Integer.MAX_VALUE;
        
        for (Variable variable : variables) {
            if (!variable.isOneValue()) {
                int domainSize = variable.getSize();
                if (domainSize < minDomainSize) {
                    minDomainSize = domainSize;
                    chosen = variable;
                }
            }
        }
        
        if (verbose && chosen != null) {
            System.out.println("Variable choisie: " + chosen + " (taille domaine: " + minDomainSize + ")");
        }
        
        return chosen;
    }
    
    @Override
    public int step(Variable variable) {
        if (variable == null || variable.isEmpty()) {
            return 0;
        }
        
        // Exploration par dichotomie pour réduire l'espace de recherche plus rapidement
        int domainSize = variable.getSize();
        if (domainSize <= 1) {
            return 0; // Variable déjà fixée
        }
        
        // Prendre la moitié inférieure du domaine
        int step = Math.max(1, domainSize / 2);
        
        if (verbose) {
            System.out.println("Exploration de " + variable + " avec step=" + step + 
                             " (domaine divisé en deux)");
        }
        
        return step;
    }
    
    @Override
    public boolean check(Checker checker, Variable modifiedVariable) {
        if (verbose) {
            System.out.println("=== ConservativeAlwaysReduceStrategy: Vérification simple ===");
            if (modifiedVariable != null) {
                System.out.println("Variable modifiée: " + modifiedVariable);
            }
        }
        
        // Seulement vérifier les contraintes, PAS de réduction automatique
        boolean valid = (modifiedVariable != null) ? 
            checker.verifyAffectedConstraints(modifiedVariable) : 
            checker.verifyAll();
        
        if (verbose) {
            if (valid) {
                System.out.println("Contraintes satisfaites");
            } else {
                System.out.println("Contraintes non satisfaites");
            }
        }
        
        return valid;
    }
    
    @Override
    public void backup(Problem problem) {
        if (verbose) {
            System.out.println("=== Sauvegarde de l'état du problème ===");
        }
        
        backup.save(problem);
        
        if (verbose) {
            System.out.println("Sauvegarde effectuée pour " + backup.size() + " variables");
        }
    }
    
    @Override
    public boolean restore() {
        if (verbose) {
            System.out.println("=== Restauration de l'état du problème ===");
        }
        
        boolean result = backup.restore();
        
        if (verbose) {
            if (result) {
                System.out.println("Restauration terminée");
            } else {
                System.out.println("Échec de la restauration");
            }
        }
        
        return result;
    }
    
    public Backup getBackup() {
        return backup;
    }
    
    public Reducer getReducer() {
        return reducer;
    }
    
    @Override
    public String toString() {
        return "ConservativeAlwaysReduceStrategy[reductions=" + getReductionCount() + 
               ", backups=" + backup.size() + "]";
    }
}