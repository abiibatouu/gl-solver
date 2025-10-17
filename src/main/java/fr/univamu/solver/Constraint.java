package fr.univamu.solver;

/**
 * Record representant une contrainte dans le systeme de resolution.
 * Une contrainte lie des variables avec une operation specifique.
 * Migre pour utiliser ConstraintType au lieu de char.
 */
public record Constraint(ConstraintType type, Variable result, Variable var1, Variable var2) {

    /**
     * Constructeur pour contraintes arithmetiques avec resultat.
     */
    public Constraint(ConstraintType type, Variable result, Variable var1, Variable var2) {
        this.type = type;
        this.result = result;
        this.var1 = var1;
        this.var2 = var2;
    }
    
    /**
     * Constructeur pour contraintes de comparaison sans resultat.
     */
    public Constraint(ConstraintType type, Variable var1, Variable var2) {
        this(type, null, var1, var2);
    }
    
    /**
     * Constructeur de compatibilite avec char (deprecated).
     */
    @Deprecated
    public Constraint(char typeChar, Variable result, Variable var1, Variable var2) {
        this(ConstraintType.fromSymbol(typeChar), result, var1, var2);
    }
    
    /**
     * Constructeur de compatibilite avec char pour comparaisons (deprecated).
     */
    @Deprecated
    public Constraint(char typeChar, Variable var1, Variable var2) {
        this(ConstraintType.fromSymbol(typeChar), null, var1, var2);
    }
    
    /**
     * Retourne le symbole de la contrainte pour compatibilite.
     */
    public char getTypeSymbol() {
        return type.getSymbol();
    }

    @Override
    public String toString() {
        return String.format("%s(%s,%s,%s)", type, result, var1, var2);
    }
}