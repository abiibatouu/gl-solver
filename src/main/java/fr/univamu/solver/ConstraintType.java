package fr.univamu.solver;

/**
 * Enumeration des types de contraintes supportes par le solver.
 * Remplace l'utilisation de caracteres pour une meilleure type safety.
 */
public enum ConstraintType {
    
    /** Contrainte d'egalite : A = B */
    EQUALS('='),
    
    /** Contrainte d'addition : R = A + B */
    ADDITION('+'),
    
    /** Contrainte de soustraction : R = A - B */
    SUBTRACTION('-'),
    
    /** Contrainte de multiplication : R = A * B */
    MULTIPLICATION('*'),
    
    /** Contrainte de division : R = A / B */
    DIVISION('/'),
    
    /** Contrainte de difference : A != B */
    DIFFERENT('#'),
    
    /** Contrainte inferieur : A < B */
    LESS_THAN('<'),
    
    /** Contrainte superieur : A > B */
    GREATER_THAN('>'),
    
    /** Contrainte inferieur ou egal : A <= B */
    LESS_THAN_OR_EQUAL('≤'),
    
    /** Contrainte superieur ou egal : A >= B */
    GREATER_THAN_OR_EQUAL('≥');
    
    private final char symbol;
    
    /**
     * Constructeur de l'enum avec le symbole associe.
     */
    ConstraintType(char symbol) {
        this.symbol = symbol;
    }
    
    /**
     * Retourne le caractere symbole associe a ce type de contrainte.
     */
    public char getSymbol() {
        return symbol;
    }
    
    /**
     * Trouve le type de contrainte correspondant a un caractere.
     * @param symbol le caractere symbole
     * @return le type de contrainte correspondant
     * @throws IllegalArgumentException si le symbole n'est pas reconnu
     */
    public static ConstraintType fromSymbol(char symbol) {
        for (ConstraintType type : values()) {
            if (type.symbol == symbol) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown constraint symbol: " + symbol);
    }
    
    /**
     * Verifie si le type de contrainte est arithmetique (necessite un resultat).
     */
    public boolean isArithmetic() {
        return this == ADDITION || this == SUBTRACTION || 
               this == MULTIPLICATION || this == DIVISION;
    }
    
    /**
     * Verifie si le type de contrainte est une comparaison.
     */
    public boolean isComparison() {
        return this == EQUALS || this == DIFFERENT || 
               this == LESS_THAN || this == GREATER_THAN ||
               this == LESS_THAN_OR_EQUAL || this == GREATER_THAN_OR_EQUAL;
    }
    
    @Override
    public String toString() {
        return String.valueOf(symbol);
    }
}