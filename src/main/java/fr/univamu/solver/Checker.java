package fr.univamu.solver;

/**
 * Classe responsable de la verification des contraintes.
 * Isole la logique de verification du solveur principal.
 */
public class Checker {
    
    private final Problem problem;
    private long verificationCounter = 0;
    
    /**
     * Constructeur pour un probleme a verifier.
     * @param problem le probleme contenant les contraintes a verifier
     */
    public Checker(Problem problem) {
        this.problem = problem;
        this.verificationCounter = 0;
    }
    
    /**
     * Verifie toutes les contraintes du probleme.
     * @return true si toutes les contraintes sont satisfaites, false sinon
     */
    public boolean verifyAll() {
        if (problem == null) return true;
        
        for (Constraint constraint : problem.constraints()) {
            if (!verifyConstraint(constraint)) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * Verifie une contrainte specifique.
     * @param constraint la contrainte a verifier
     * @return true si la contrainte est satisfaite, false sinon
     */
    public boolean verifyConstraint(Constraint constraint) {
        verificationCounter++;
        
        return switch (constraint.type()) {
            case ADDITION -> verifyAdditionConstraint(constraint);
            case SUBTRACTION -> verifySubtractionConstraint(constraint);
            case MULTIPLICATION -> verifyMultiplicationConstraint(constraint);
            case DIVISION -> verifyDivisionConstraint(constraint);
            case EQUALS -> verifyEqualsConstraint(constraint);
            case DIFFERENT -> verifyDifferentConstraint(constraint);
            case LESS_THAN -> verifyLessThanConstraint(constraint);
            case GREATER_THAN -> verifyGreaterThanConstraint(constraint);
            case LESS_THAN_OR_EQUAL -> verifyLessThanOrEqualConstraint(constraint);
            case GREATER_THAN_OR_EQUAL -> verifyGreaterThanOrEqualConstraint(constraint);
        };
    }
    
    /**
     * Verifie une contrainte d'addition : result = var1 + var2
     */
    private boolean verifyAdditionConstraint(Constraint c) {
        if (c.result() == null || c.var1() == null || c.var2() == null) {
            return false;
        }
        return c.var1().add(c.var2()).inter(c.result()).isNotEmpty();
    }
    
    /**
     * Verifie une contrainte de soustraction : result = var1 - var2
     */
    private boolean verifySubtractionConstraint(Constraint c) {
        if (c.result() == null || c.var1() == null || c.var2() == null) {
            return false;
        }
        return c.var1().sub(c.var2()).inter(c.result()).isNotEmpty();
    }
    
    /**
     * Verifie une contrainte de multiplication : result = var1 * var2
     */
    private boolean verifyMultiplicationConstraint(Constraint c) {
        if (c.result() == null || c.var1() == null || c.var2() == null) {
            return false;
        }
        return c.var1().mul(c.var2()).inter(c.result()).isNotEmpty();
    }
    
    /**
     * Verifie une contrainte de division : result = var1 / var2
     */
    private boolean verifyDivisionConstraint(Constraint c) {
        if (c.result() == null || c.var1() == null || c.var2() == null) {
            return false;
        }
        return c.var1().div(c.var2()).inter(c.result()).isNotEmpty();
    }
    
    /**
     * Verifie une contrainte d'egalite : var1 = var2
     */
    private boolean verifyEqualsConstraint(Constraint c) {
        if (c.var1() == null || c.var2() == null) {
            return false;
        }
        return c.var1().inter(c.var2()).isNotEmpty();
    }
    
    /**
     * Verifie une contrainte de difference : var1 != var2
     */
    private boolean verifyDifferentConstraint(Constraint c) {
        if (c.var1() == null || c.var2() == null) {
            return false;
        }
        
        // Si les variables sont des singletons et identiques, c'est faux
        if (c.var1().isOneValue() && c.var2().isOneValue()) {
            return c.var1().getMin() != c.var2().getMin();
        }
        
        // Sinon, on verifie qu'il existe des valeurs differentes possibles
        return !(c.var1().isOneValue() && c.var2().isOneValue() && 
                 c.var1().getMin() == c.var2().getMin());
    }
    
    /**
     * Verifie une contrainte inferieur strict : var1 < var2
     */
    private boolean verifyLessThanConstraint(Constraint c) {
        if (c.var1() == null || c.var2() == null) {
            return false;
        }
        // Il doit exister au moins une valeur de var1 < une valeur de var2
        return c.var1().getMin() < c.var2().getMax();
    }
    
    /**
     * Verifie une contrainte superieur strict : var1 > var2
     */
    private boolean verifyGreaterThanConstraint(Constraint c) {
        if (c.var1() == null || c.var2() == null) {
            return false;
        }
        // Il doit exister au moins une valeur de var1 > une valeur de var2
        return c.var1().getMax() > c.var2().getMin();
    }
    
    /**
     * Verifie une contrainte inferieur ou egal : var1 <= var2
     */
    private boolean verifyLessThanOrEqualConstraint(Constraint c) {
        if (c.var1() == null || c.var2() == null) {
            return false;
        }
        // Il doit exister au moins une valeur de var1 <= une valeur de var2
        return c.var1().getMin() <= c.var2().getMax();
    }
    
    /**
     * Verifie une contrainte superieur ou egal : var1 >= var2
     */
    private boolean verifyGreaterThanOrEqualConstraint(Constraint c) {
        if (c.var1() == null || c.var2() == null) {
            return false;
        }
        // Il doit exister au moins une valeur de var1 >= une valeur de var2
        return c.var1().getMax() >= c.var2().getMin();
    }
    
    /**
     * Retourne le nombre de verifications elementaires effectuees.
     * @return le compteur de verifications
     */
    public long getVerificationCount() {
        return verificationCounter;
    }
    
    /**
     * Remet a zero le compteur de verifications.
     */
    public void resetVerificationCount() {
        this.verificationCounter = 0;
    }
    
    /**
     * Retourne le probleme associe a ce checker.
     * @return le probleme a verifier
     */
    public Problem getProblem() {
        return problem;
    }
    
    @Override
    public String toString() {
        return String.format("Checker{problem=%s, verifications=%d}", 
                           problem != null ? problem.constraints().size() + " constraints" : "null", 
                           verificationCounter);
    }
}