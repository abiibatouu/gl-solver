package fr.univamu.solver;

import java.util.List;

/**
 * Record representant un probleme de satisfaction de contraintes.
 * Contient les variables et contraintes qui definissent le probleme.
 */
public record Problem(List<Variable> variables, List<Constraint> constraints) {
    
    public Problem {
        // Validation des parametres
        if (variables == null) {
            throw new IllegalArgumentException("Variables cannot be null");
        }
        if (constraints == null) {
            throw new IllegalArgumentException("Constraints cannot be null");
        }
    }
    
    /**
     * Retourne le nombre de variables dans le probleme.
     */
    public int getVariableCount() {
        return variables.size();
    }
    
    /**
     * Retourne le nombre de contraintes dans le probleme.
     */
    public int getConstraintCount() {
        return constraints.size();
    }
    
    /**
     * Verifie si le probleme est vide (aucune variable).
     */
    public boolean isEmpty() {
        return variables.isEmpty();
    }
    
    @Override
    public String toString() {
        return String.format("Problem[%d variables, %d constraints]", 
                           getVariableCount(), getConstraintCount());
    }
}