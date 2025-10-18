package fr.univamu.solver;

import java.util.List;

/**
 * Stratégie de résolution qui effectue une réduction des intervalles à chaque étape.
 * Contrairement aux autres stratégies, celle-ci modifie potentiellement plusieurs 
 * domaines à chaque étape, nécessitant un système de sauvegarde/restauration.
 * 
 * Cette stratégie devrait être plus efficace car elle maintient constamment
 * l'espace de recherche réduit au minimum.
 */
public class AlwaysReduceStrategy implements IStrategy {
    
    private final Reducer reducer;
    private final Backup backup;
    private boolean verbose = false;
    
    /**
     * Constructeur par défaut.
     */
    public AlwaysReduceStrategy() {
        this.reducer = new Reducer();
        this.backup = new Backup();
    }
    
    /**
     * Active ou désactive le mode verbose pour le debugging.
     * 
     * @param verbose true pour activer les traces
     */
    public void setVerbose(boolean verbose) {
        this.verbose = verbose;
        this.reducer.setVerbose(verbose);
    }
    
    /**
     * Obtient le nombre de réductions effectuées.
     * 
     * @return le compteur de réductions
     */
    public long getReductionCount() {
        return reducer.getReductionCount();
    }
    
    @Override
    public boolean before(Problem problem) {
        if (verbose) {
            System.out.println("=== AlwaysReduceStrategy: Réduction initiale ===");
        }
        
        // Effectuer une réduction complète avant de commencer la recherche
        boolean result = reducer.reduce(problem);
        
        if (verbose) {
            if (result) {
                System.out.println("Réduction initiale réussie");
            } else {
                System.out.println("Problème impossible détecté lors de la réduction initiale");
            }
        }
        
        return result;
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
            System.out.println("=== AlwaysReduceStrategy: Vérification avec réduction ===");
            if (modifiedVariable != null) {
                System.out.println("Variable modifiée: " + modifiedVariable);
            }
        }
        
        // D'abord vérifier les contraintes avec le checker
        boolean valid = (modifiedVariable != null) ? 
            checker.verifyAffectedConstraints(modifiedVariable) : 
            checker.verifyAll();
        
        if (!valid) {
            if (verbose) {
                System.out.println("Contraintes non satisfaites");
            }
            return false;
        }
        
        // Ensuite effectuer une réduction pour propager les changements
        Problem problem = checker.getProblem();
        boolean reductionSuccessful = reducer.reduce(problem);
        
        if (!reductionSuccessful) {
            if (verbose) {
                System.out.println("Contradiction détectée lors de la réduction");
            }
            return false;
        }
        
        if (verbose) {
            System.out.println("Vérification et réduction réussies");
        }
        
        return true;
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
                System.out.println("Restauration réussie");
            } else {
                System.out.println("Échec de la restauration");
            }
        }
        
        return result;
    }
    
    /**
     * Obtient une référence au système de backup utilisé.
     * 
     * @return l'objet Backup
     */
    public Backup getBackup() {
        return backup;
    }
    
    /**
     * Obtient une référence au reducer utilisé.
     * 
     * @return l'objet Reducer
     */
    public Reducer getReducer() {
        return reducer;
    }
    
    @Override
    public String toString() {
        return "AlwaysReduceStrategy[reductions=" + getReductionCount() + 
               ", backups=" + backup.size() + "]";
    }
}