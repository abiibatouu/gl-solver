package fr.univamu.solver;

import java.util.List;

/**
 * Interface définissant une stratégie de résolution pour le solver.
 * Une stratégie contrôle quatre aspects de la résolution :
 * - Simplification avant recherche
 * - Choix de la variable à instancier  
 * - Exploration du domaine
 * - Vérification après exploration
 */
public interface IStrategy {
    
    /**
     * Travail de simplification du problème à faire avant la recherche.
     * @param problem le problème à simplifier
     * @return true si la simplification permet de continuer, false si le problème est impossible
     */
    boolean before(Problem problem);
    
    /**
     * Choix de la prochaine variable à instancier.
     * @param variables liste des variables disponibles
     * @return la variable choisie pour l'instanciation, ou null si toutes sont instanciées
     */
    Variable chooseVariable(List<Variable> variables);
    
    /**
     * Manière d'explorer le domaine de cette variable.
     * Retourne le pas d'exploration pour découper le domaine.
     * @param variable la variable dont on explore le domaine
     * @return la taille du pas pour l'exploration, ou 0 si exploration impossible
     */
    int step(Variable variable);
    
    /**
     * Travail de vérification à faire après chaque exploration d'un domaine.
     * @param checker le vérificateur de contraintes
     * @param modifiedVariable la variable qui vient d'être modifiée (peut être null)
     * @return true si les contraintes sont satisfaites, false sinon
     */
    boolean check(Checker checker, Variable modifiedVariable);
    
    /**
     * Effectue une sauvegarde de l'état actuel du problème.
     * Cette méthode est appelée avant d'explorer une branche de l'arbre de recherche
     * dans les stratégies qui modifient plusieurs domaines simultanément.
     * 
     * @param problem le problème à sauvegarder
     */
    default void backup(Problem problem) {
        // Implémentation par défaut vide pour compatibilité avec stratégies existantes
    }
    
    /**
     * Restaure l'état du problème à partir de la dernière sauvegarde.
     * Cette méthode est appelée lors du backtracking pour revenir à un état antérieur.
     * 
     * @return true si la restauration a réussi, false sinon
     */
    default boolean restore() {
        // Implémentation par défaut vide pour compatibilité avec stratégies existantes
        return true;
    }
}