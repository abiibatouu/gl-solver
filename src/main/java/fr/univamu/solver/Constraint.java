package fr.univamu.solver;

/**
 * Record representant une contrainte dans le systeme de resolution.
 * Une contrainte lie des variables avec une operation specifique.
 */
public record Constraint(char type, Variable result, Variable var1, Variable var2) {
    
    @Override
    public String toString() {
        return String.format("%s(%s,%s,%s)", type, result, var1, var2);
    }
}