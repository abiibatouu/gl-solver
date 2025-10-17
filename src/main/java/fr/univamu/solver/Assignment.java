package fr.univamu.solver;

import java.util.*;

/**
 * Record representant une solution (affectation de valeurs aux variables).
 */
public record Assignment(Map<String, Integer> values) {
    
    /**
     * Constructeur avec validation.
     */
    public Assignment {
        values = Map.copyOf(values); // Immutable copy
    }
    
    /**
     * Cree une nouvelle affectation a partir d'une liste de variables.
     */
    public static Assignment from(List<Variable> variables) {
        Map<String, Integer> assignment = new HashMap<>();
        for (Variable var : variables) {
            if (var.isNamed() && var.isOneValue()) {
                assignment.put(var.getName(), var.getMin());
            }
        }
        return new Assignment(assignment);
    }
    
    /**
     * Retourne la valeur assignee a une variable.
     */
    public Integer getValue(String variableName) {
        return values.get(variableName);
    }
    
    /**
     * Verifie si une variable a une valeur assignee.
     */
    public boolean hasValue(String variableName) {
        return values.containsKey(variableName);
    }
    
    /**
     * Retourne l'ensemble des noms de variables.
     */
    public Set<String> getVariableNames() {
        return values.keySet();
    }
    
    @Override
    public String toString() {
        if (values.isEmpty()) {
            return "{}";
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        boolean first = true;
        for (Map.Entry<String, Integer> entry : values.entrySet()) {
            if (!first) sb.append(", ");
            sb.append(entry.getKey()).append("=").append(entry.getValue());
            first = false;
        }
        sb.append("}");
        return sb.toString();
    }
}