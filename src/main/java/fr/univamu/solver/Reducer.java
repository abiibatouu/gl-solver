package fr.univamu.solver;

import java.util.*;
import java.util.function.Consumer;

/**
 * Classe responsable de la réduction d'intervalles.
 * Permet de réduire l'espace de recherche en propageant les contraintes
 * et d'identifier les impasses (domaines vides).
 */
public class Reducer {
    
    private boolean modified = false;
    private boolean verbose = false;
    private long reductionCount = 0;
    
    // Structures pour l'optimisation avec observateurs
    private Map<Variable, Set<Constraint>> variableToConstraints = new HashMap<>();
    private Set<Constraint> constraintsToProcess = new HashSet<>();
    
    /**
     * Constructeur par défaut.
     */
    public Reducer() {
        this.modified = false;
        this.verbose = false;
        this.reductionCount = 0;
    }
    
    /**
     * Active ou désactive le mode verbose pour le débogage.
     * @param verbose true pour activer les messages de débogage
     */
    public void setVerbose(boolean verbose) {
        this.verbose = verbose;
    }
    
    /**
     * Retourne le nombre de réductions effectuées.
     * @return le compteur de réductions
     */
    public long getReductionCount() {
        return reductionCount;
    }
    
    /**
     * Remet à zéro le compteur de réductions.
     */
    public void resetReductionCount() {
        this.reductionCount = 0;
    }
    
    /**
     * Initialise les observateurs sur les variables pour détecter les changements.
     * 
     * @param problem le problème pour lequel initialiser les observateurs
     */
    private void initializeObservers(Problem problem) {
        // Nettoyer les anciennes associations
        variableToConstraints.clear();
        constraintsToProcess.clear();
        
        // Construire le mapping variable -> contraintes
        for (Constraint constraint : problem.constraints()) {
            if (constraint.var1() != null) {
                variableToConstraints.computeIfAbsent(constraint.var1(), k -> new HashSet<>()).add(constraint);
            }
            if (constraint.var2() != null) {
                variableToConstraints.computeIfAbsent(constraint.var2(), k -> new HashSet<>()).add(constraint);
            }
            if (constraint.result() != null) {
                variableToConstraints.computeIfAbsent(constraint.result(), k -> new HashSet<>()).add(constraint);
            }
        }
        
        // Créer l'observateur qui ajoute les contraintes affectées à la liste de traitement
        Consumer<Variable> observer = variable -> {
            Set<Constraint> affectedConstraints = variableToConstraints.get(variable);
            if (affectedConstraints != null) {
                constraintsToProcess.addAll(affectedConstraints);
            }
        };
        
        // Ajouter l'observateur à toutes les variables
        for (Variable variable : problem.variables()) {
            variable.addObserver(observer);
        }
    }
    
    /**
     * Nettoie les observateurs après la réduction.
     * 
     * @param problem le problème pour lequel nettoyer les observateurs
     */
    private void cleanupObservers(Problem problem) {
        // Pour simplifier, on va garder une référence à l'observateur
        // Pour l'instant, nous laisserons les observateurs (ils seront nettoyés à la prochaine utilisation)
    }
    
    /**
     * Effectue la réduction d'intervalles sur un problème complet.
     * Répète la réduction jusqu'à convergence (point fixe).
     * 
     * @param problem le problème sur lequel effectuer la réduction
     * @return true si la réduction a réussi, false s'il y a contradiction
     */
    public boolean reduce(Problem problem) {
        if (problem == null) {
            return true;
        }
        
        // Initialiser les observateurs
        initializeObservers(problem);
        
        if (verbose) {
            System.out.println("=== DÉBUT RÉDUCTION ===");
            System.out.println("Variables avant réduction:");
            problem.variables().forEach(System.out::println);
        }
        
        // Au début, toutes les contraintes doivent être étudiées
        constraintsToProcess.addAll(problem.constraints());
        
        // Boucle optimisée : ne traiter que les contraintes affectées par les changements
        while (!constraintsToProcess.isEmpty()) {
            // Prendre une contrainte à traiter
            Constraint constraint = constraintsToProcess.iterator().next();
            constraintsToProcess.remove(constraint);
            
            if (verbose) {
                System.out.println("Traitement de la contrainte: " + constraint);
            }
            
            if (!reduceConstraint(constraint)) {
                if (verbose) {
                    System.out.println("Contradiction détectée sur contrainte: " + constraint);
                }
                cleanupObservers(problem);
                return false; // Contradiction détectée
            }
        }
        
        if (verbose) {
            System.out.println("Variables après réduction:");
            problem.variables().forEach(System.out::println);
            System.out.println("=== FIN RÉDUCTION ===");
        }
        
        return true;
    }
    
    /**
     * Effectue la réduction pour une contrainte spécifique.
     * 
     * @param constraint la contrainte à traiter
     * @return true si la réduction a réussi, false s'il y a contradiction
     */
    public boolean reduceConstraint(Constraint constraint) {
        if (constraint == null) {
            return true;
        }
        
        reductionCount++;
        
        switch (constraint.type()) {
            case ADDITION:
                return reduceAdditionConstraint(constraint);
            case MULTIPLICATION:
                return reduceMultiplicationConstraint(constraint);
            case SUBTRACTION:
                return reduceSubtractionConstraint(constraint);
            case DIVISION:
                return reduceDivisionConstraint(constraint);
            case DIFFERENT:
                return reduceDiffConstraint(constraint);
            default:
                // Autres contraintes non implémentées pour la réduction
                return true;
        }
    }
    
    /**
     * Réduit une contrainte d'addition : result = var1 + var2
     */
    private boolean reduceAdditionConstraint(Constraint c) {
        if (c.result() == null || c.var1() == null || c.var2() == null) {
            return true;
        }
        
        // result = var1 + var2
        modified = c.result().reduce(c.var1().add(c.var2())) || modified;
        // var1 = result - var2  
        modified = c.var1().reduce(c.result().sub(c.var2())) || modified;
        // var2 = result - var1
        modified = c.var2().reduce(c.result().sub(c.var1())) || modified;
        
        // Vérifier qu'aucun domaine n'est devenu vide
        return !c.result().isEmpty() && !c.var1().isEmpty() && !c.var2().isEmpty();
    }
    
    /**
     * Réduit une contrainte de multiplication : result = var1 * var2
     */
    private boolean reduceMultiplicationConstraint(Constraint c) {
        if (c.result() == null || c.var1() == null || c.var2() == null) {
            return true;
        }
        
        // Répéter plusieurs fois pour convergence
        for (int i = 0; i < 3; i++) {
            // result = var1 * var2
            modified = c.result().reduce(c.var1().mul(c.var2())) || modified;
            // var2 = result / var1 (division inverse)
            modified = c.var2().reduce(c.result().inverseMul(c.var1())) || modified;
            // var1 = result / var2 (division inverse)
            modified = c.var1().reduce(c.result().inverseMul(c.var2())) || modified;
        }
        
        // Vérifier qu'aucun domaine n'est devenu vide
        return !c.result().isEmpty() && !c.var1().isEmpty() && !c.var2().isEmpty();
    }
    
    /**
     * Réduit une contrainte de soustraction : result = var1 - var2
     */
    private boolean reduceSubtractionConstraint(Constraint c) {
        if (c.result() == null || c.var1() == null || c.var2() == null) {
            return true;
        }
        
        // result = var1 - var2
        modified = c.result().reduce(c.var1().sub(c.var2())) || modified;
        // var1 = result + var2
        modified = c.var1().reduce(c.result().add(c.var2())) || modified;
        // var2 = var1 - result
        modified = c.var2().reduce(c.var1().sub(c.result())) || modified;
        
        // Vérifier qu'aucun domaine n'est devenu vide
        return !c.result().isEmpty() && !c.var1().isEmpty() && !c.var2().isEmpty();
    }
    
    /**
     * Réduit une contrainte de division : result = var1 / var2
     */
    private boolean reduceDivisionConstraint(Constraint c) {
        if (c.result() == null || c.var1() == null || c.var2() == null) {
            return true;
        }
        
        // result = var1 / var2
        modified = c.result().reduce(c.var1().div(c.var2())) || modified;
        // var1 = result * var2
        modified = c.var1().reduce(c.result().mul(c.var2())) || modified;
        // var2 = var1 / result (si result != 0)
        if (!c.result().contains(0)) {
            modified = c.var2().reduce(c.var1().div(c.result())) || modified;
        }
        
        // Vérifier qu'aucun domaine n'est devenu vide
        return !c.result().isEmpty() && !c.var1().isEmpty() && !c.var2().isEmpty();
    }
    
    /**
     * Réduit une contrainte de différence : var1 <> var2
     * La réduction n'est possible que si l'une des variables est fixée 
     * et si sa valeur correspond au min/max de l'autre variable.
     */
    private boolean reduceDiffConstraint(Constraint c) {
        if (c.var1() == null || c.var2() == null) {
            return true;
        }
        
        Variable var1 = c.var1();
        Variable var2 = c.var2();
        
        // Cas 1: var1 est fixée (domaine à une seule valeur)
        if (var1.getMin() == var1.getMax()) {
            int fixedValue = var1.getMin();
            
            // Si var1 égale le min de var2, exclure cette valeur de var2
            if (var2.getMin() == fixedValue) {
                if (var2.getMin() == var2.getMax()) {
                    // Contradiction : les deux variables ont la même valeur fixe
                    return false;
                }
                // Réduire var2 en excluant le min
                modified = var2.reduce(new Interval(var2.getMin() + 1, var2.getMax())) || modified;
            }
            // Si var1 égale le max de var2, exclure cette valeur de var2
            else if (var2.getMax() == fixedValue) {
                if (var2.getMin() == var2.getMax()) {
                    // Contradiction : les deux variables ont la même valeur fixe
                    return false;
                }
                // Réduire var2 en excluant le max
                modified = var2.reduce(new Interval(var2.getMin(), var2.getMax() - 1)) || modified;
            }
        }
        
        // Cas 2: var2 est fixée (domaine à une seule valeur)
        if (var2.getMin() == var2.getMax()) {
            int fixedValue = var2.getMin();
            
            // Si var2 égale le min de var1, exclure cette valeur de var1
            if (var1.getMin() == fixedValue) {
                if (var1.getMin() == var1.getMax()) {
                    // Contradiction : les deux variables ont la même valeur fixe
                    return false;
                }
                // Réduire var1 en excluant le min
                modified = var1.reduce(new Interval(var1.getMin() + 1, var1.getMax())) || modified;
            }
            // Si var2 égale le max de var1, exclure cette valeur de var1
            else if (var1.getMax() == fixedValue) {
                if (var1.getMin() == var1.getMax()) {
                    // Contradiction : les deux variables ont la même valeur fixe
                    return false;
                }
                // Réduire var1 en excluant le max
                modified = var1.reduce(new Interval(var1.getMin(), var1.getMax() - 1)) || modified;
            }
        }
        
        // Vérifier qu'aucun domaine n'est devenu vide
        return !var1.isEmpty() && !var2.isEmpty();
    }
}