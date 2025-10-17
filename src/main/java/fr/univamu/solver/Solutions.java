package fr.univamu.solver;

import java.util.*;

/**
 * Classe de gestion des solutions d'un probleme de contraintes.
 * Permet le comptage, la memorisation et l'affichage des solutions.
 */
public class Solutions {
    
    private final List<Assignment> solutions = new ArrayList<>();
    private boolean displayEnabled = true;
    private long solutionCount = 0;
    
    /**
     * Active ou desactive l'affichage des solutions.
     */
    public void setDisplayEnabled(boolean enabled) {
        this.displayEnabled = enabled;
    }
    
    /**
     * Retourne si l'affichage est active.
     */
    public boolean isDisplayEnabled() {
        return displayEnabled;
    }
    
    /**
     * Ajoute une nouvelle solution.
     */
    public void addSolution(List<Variable> variables) {
        solutionCount++;
        
        if (displayEnabled) {
            displaySolution(variables, solutionCount);
        }
        
        // Memorise la solution
        Assignment assignment = Assignment.from(variables);
        solutions.add(assignment);
    }
    
    /**
     * Affiche une solution.
     */
    private void displaySolution(List<Variable> variables, long solutionNumber) {
        // Affiche seulement les variables nommees
        boolean hasNamedVars = variables.stream().anyMatch(Variable::isNamed);
        
        if (hasNamedVars) {
            variables.stream()
                    .filter(Variable::isNamed)
                    .forEach(System.out::println);
            System.out.println();
        }
    }
    
    /**
     * Retourne le nombre total de solutions trouvees.
     */
    public long getCount() {
        return solutionCount;
    }
    
    /**
     * Retourne la liste des solutions memorisees.
     */
    public List<Assignment> getAll() {
        return new ArrayList<>(solutions);
    }
    
    /**
     * Retourne une solution specifique par son index.
     */
    public Assignment getSolution(int index) {
        if (index < 0 || index >= solutions.size()) {
            throw new IndexOutOfBoundsException("Solution index: " + index);
        }
        return solutions.get(index);
    }
    
    /**
     * Retourne la premiere solution trouvee, ou null si aucune.
     */
    public Assignment getFirst() {
        return solutions.isEmpty() ? null : solutions.get(0);
    }
    
    /**
     * Retourne la derniere solution trouvee, ou null si aucune.
     */
    public Assignment getLast() {
        return solutions.isEmpty() ? null : solutions.get(solutions.size() - 1);
    }
    
    /**
     * Verifie s'il y a des solutions.
     */
    public boolean hasSolutions() {
        return solutionCount > 0;
    }
    
    /**
     * Vide toutes les solutions.
     */
    public void clear() {
        solutions.clear();
        solutionCount = 0;
    }
    
    /**
     * Affiche un resume des solutions.
     */
    public void displaySummary() {
        System.out.println("Solutions found: " + solutionCount);
        if (!solutions.isEmpty() && solutions.size() < solutionCount) {
            System.out.println("(showing first " + solutions.size() + " solutions)");
        }
    }
    
    /**
     * Filtre les solutions selon un critere.
     */
    public List<Assignment> filter(java.util.function.Predicate<Assignment> criteria) {
        return solutions.stream()
                       .filter(criteria)
                       .toList();
    }
    
    @Override
    public String toString() {
        return String.format("Solutions{count=%d, stored=%d, displayEnabled=%b}", 
                           solutionCount, solutions.size(), displayEnabled);
    }
}