package fr.univamu.solver;

import java.util.HashMap;
import java.util.Map;

/**
 * Classe responsable de la sauvegarde et restauration des domaines des variables.
 * Permet de revenir à un état antérieur lors du backtracking dans les stratégies
 * qui modifient plusieurs domaines à chaque étape.
 */
public class Backup {
    
    private final Map<Variable, Interval> savedDomains = new HashMap<>();
    
    /**
     * Constructeur par défaut.
     */
    public Backup() {
    }
    
    /**
     * Sauvegarde les domaines actuels de toutes les variables du problème.
     * 
     * @param problem le problème dont sauvegarder les variables
     */
    public void save(Problem problem) {
        savedDomains.clear();
        for (Variable variable : problem.variables()) {
            // Créer une copie de l'intervalle actuel
            savedDomains.put(variable, new Interval(variable.getMin(), variable.getMax()));
        }
    }
    
    /**
     * Sauvegarde le domaine d'une variable spécifique.
     * 
     * @param variable la variable à sauvegarder
     */
    public void save(Variable variable) {
        savedDomains.put(variable, new Interval(variable.getMin(), variable.getMax()));
    }
    
    /**
     * Restaure les domaines sauvegardés pour toutes les variables.
     * 
     * @return true si la restauration a réussi, false sinon
     */
    public boolean restore() {
        try {
            for (Map.Entry<Variable, Interval> entry : savedDomains.entrySet()) {
                Variable variable = entry.getKey();
                Interval savedInterval = entry.getValue();
                
                // Restaurer le domaine de la variable
                variable.reduce(savedInterval.getMin(), savedInterval.getMax());
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Restaure le domaine d'une variable spécifique.
     * 
     * @param variable la variable à restaurer
     * @return true si la restauration a réussi, false sinon
     */
    public boolean restore(Variable variable) {
        Interval savedInterval = savedDomains.get(variable);
        if (savedInterval != null) {
            try {
                variable.reduce(savedInterval.getMin(), savedInterval.getMax());
                return true;
            } catch (Exception e) {
                return false;
            }
        }
        return false;
    }
    
    /**
     * Vérifie si une sauvegarde existe pour une variable.
     * 
     * @param variable la variable à vérifier
     * @return true si une sauvegarde existe, false sinon
     */
    public boolean hasSave(Variable variable) {
        return savedDomains.containsKey(variable);
    }
    
    /**
     * Nettoie toutes les sauvegardes.
     */
    public void clear() {
        savedDomains.clear();
    }
    
    /**
     * Retourne le nombre de variables sauvegardées.
     * 
     * @return le nombre de sauvegardes
     */
    public int size() {
        return savedDomains.size();
    }
    
    /**
     * Obtient le domaine sauvegardé d'une variable.
     * 
     * @param variable la variable
     * @return l'intervalle sauvegardé ou null si pas de sauvegarde
     */
    public Interval getSavedDomain(Variable variable) {
        return savedDomains.get(variable);
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Backup[");
        boolean first = true;
        for (Map.Entry<Variable, Interval> entry : savedDomains.entrySet()) {
            if (!first) sb.append(", ");
            sb.append(entry.getKey().getName()).append("=").append(entry.getValue());
            first = false;
        }
        sb.append("]");
        return sb.toString();
    }
}