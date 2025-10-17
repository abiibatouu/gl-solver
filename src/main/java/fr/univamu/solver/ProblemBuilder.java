package fr.univamu.solver;

import java.util.ArrayList;
import java.util.List;

/**
 * Builder pour construire un probleme de satisfaction de contraintes.
 * Permet de creer des variables, contraintes et expressions de maniere fluide.
 */
public class ProblemBuilder {
    
    private final List<Variable> variables = new ArrayList<>();
    private final List<Constraint> constraints = new ArrayList<>();
    
    /**
     * Cree une nouvelle variable avec nom et domaine specifies.
     */
    public Variable newVar(String name, int min, int max) {
        var variable = new Variable(name);
        variable.init(min, max);
        variables.add(variable);
        return variable;
    }
    
    /**
     * Cree une variable anonyme avec domaine specifie.
     */
    public Variable newVar(int min, int max) {
        var variable = new Variable();
        variable.init(min, max);
        variables.add(variable);
        return variable;
    }
    
    /**
     * Cree une variable anonyme avec domaine par defaut.
     */
    public Variable newVar() {
        return newVar(Variable.MIN_VALUE, Variable.MAX_VALUE);
    }
    
    /**
     * Cree une variable constante avec la valeur specifiee.
     */
    public Variable newConstant(int value) {
        var variable = new Variable();
        variable.init(value, value);
        variables.add(variable);
        return variable;
    }
    
    /**
     * Ajoute une contrainte all-different sur les variables specifiees.
     */
    public void addAllDiffRelation(Variable... vars) {
        for (int i = 0; i < vars.length; i++) {
            for (int j = i + 1; j < vars.length; j++) {
                constraints.add(new Constraint('#', vars[i], vars[j], null));
            }
        }
    }
    
    /**
     * Ajoute une relation entre une variable et une constante.
     */
    public void addRelation(Variable a, String relation, int constant) {
        // Optimisation directe pour les contraintes de comparaison
        if (canOptimizeDirectly(relation)) {
            optimizeDirectRelation(a, relation, constant);
        } else {
            var constantVar = newConstant(constant);
            addRelation(a, relation, constantVar);
        }
    }
    
    /**
     * Verifie si une relation peut etre optimisee directement.
     */
    private boolean canOptimizeDirectly(String relation) {
        return relation.equals(">") || relation.equals("<") || 
               relation.equals(">=") || relation.equals("<=");
    }
    
    /**
     * Optimise directement une relation en modifiant le domaine de la variable.
     */
    private void optimizeDirectRelation(Variable var, String relation, int constant) {
        int newMin = var.getMin();
        int newMax = var.getMax();
        
        switch (relation) {
            case ">" -> newMin = Math.max(newMin, constant + 1);
            case ">=" -> newMin = Math.max(newMin, constant);
            case "<" -> newMax = Math.min(newMax, constant - 1);
            case "<=" -> newMax = Math.min(newMax, constant);
        }
        
        if (newMin <= newMax) {
            var.init(newMin, newMax);
        } else {
            // Domaine inconsistant - on peut lever une exception ou creer une contrainte impossible
            throw new IllegalArgumentException("Inconsistent constraint: " + var + " " + relation + " " + constant);
        }
    }
    
    /**
     * Ajoute une relation entre deux variables avec un operateur char.
     */
    public void addRelation(char operator, Variable a, Variable b) {
        constraints.add(new Constraint(operator, a, b, null));
    }
    
    /**
     * Ajoute une contrainte arithmetique avec result = a op b.
     */
    public void addRelation(char operator, Variable result, Variable a, Variable b) {
        constraints.add(new Constraint(operator, result, a, b));
    }
    
    /**
     * Ajoute une relation entre deux variables avec un ConstraintType.
     */
    public void addRelation(ConstraintType type, Variable a, Variable b) {
        constraints.add(new Constraint(type, a, b));
    }
    
    /**
     * Ajoute une contrainte arithmetique avec ConstraintType.
     */
    public void addRelation(ConstraintType type, Variable result, Variable a, Variable b) {
        constraints.add(new Constraint(type, result, a, b));
    }
    
    /**
     * Ajoute une relation entre deux variables.
     */
    public void addRelation(Variable a, String relation, Variable b) {
        switch (relation) {
            case "=" -> constraints.add(new Constraint('=', a, b, null));
            case "<" -> constraints.add(new Constraint('<', a, b, null));
            case ">" -> constraints.add(new Constraint('>', a, b, null));
            case "<=" -> constraints.add(new Constraint('≤', a, b, null));
            case ">=" -> constraints.add(new Constraint('≥', a, b, null));
            case "<>" -> constraints.add(new Constraint('#', a, b, null));
            default -> throw new IllegalArgumentException("Unknown relation: " + relation);
        }
    }
    
    /**
     * Cree une expression arithmetique a partir des termes specifies.
     */
    public Variable expression(Object... terms) {
        if (terms.length < 3 || terms.length % 2 == 0) {
            throw new IllegalArgumentException("Invalid expression format");
        }
        
        Variable result = convertToVariable(terms[0]);
        
        for (int i = 1; i < terms.length; i += 2) {
            String operator = (String) terms[i];
            Variable operand = convertToVariable(terms[i + 1]);
            
            Variable newResult = new Variable();
            variables.add(newResult);
            
            switch (operator) {
                case "+" -> constraints.add(new Constraint('+', newResult, result, operand));
                case "-" -> constraints.add(new Constraint('-', newResult, result, operand));
                case "*" -> constraints.add(new Constraint('*', newResult, result, operand));
                case "/" -> constraints.add(new Constraint('/', newResult, result, operand));
                default -> throw new IllegalArgumentException("Unknown operator: " + operator);
            }
            
            result = newResult;
        }
        
        return result;
    }
    
    /**
     * Convertit un objet en Variable (Integer ou Variable).
     */
    private Variable convertToVariable(Object obj) {
        if (obj instanceof Variable var) {
            return var;
        } else if (obj instanceof Integer value) {
            return newConstant(value);
        } else {
            throw new IllegalArgumentException("Invalid term type: " + obj.getClass());
        }
    }
    
    /**
     * Construit le probleme final avec toutes les variables et contraintes.
     */
    public Problem build() {
        simplifyProblem();
        return new Problem(new ArrayList<>(variables), new ArrayList<>(constraints));
    }
    
    /**
     * Simplifie le probleme en eliminant les variables et contraintes inutiles.
     */
    private void simplifyProblem() {
        eliminateUnnecessaryIntermediateVariables();
        optimizeDirectConstraintsWithConstants();
    }
    
    /**
     * Elimine les variables intermediaires inutiles.
     * Par exemple: A + 2 = B cree T1=2, T2=A+T1, T2=B
     * Optimise vers: T1=2, B=A+T1 (elimine T2)
     */
    private void eliminateUnnecessaryIntermediateVariables() {
        boolean changed = true;
        while (changed) {
            changed = false;
            
            // Cherche les variables qui ne sont que des aliases d'autres variables
            for (int i = 0; i < variables.size(); i++) {
                Variable var = variables.get(i);
                
                // Ignore les variables nommees (pas anonymes)
                if (var.isNamed()) continue;
                
                // Cherche si cette variable est seulement un alias (contrainte =)
                Variable replacement = findAliasReplacement(var);
                if (replacement != null) {
                    replaceVariableInConstraints(var, replacement);
                    variables.remove(i);
                    i--; // Ajuste l'index apres suppression
                    changed = true;
                }
            }
        }
    }
    
    /**
     * Trouve si une variable est un simple alias d'une autre via une contrainte d'egalite.
     */
    private Variable findAliasReplacement(Variable var) {
        for (Constraint c : constraints) {
            // Cherche contrainte de type = avec var comme result et var2 = null
            if (c.type() == ConstraintType.EQUALS && c.result() == var && c.var2() == null && c.var1() != null) {
                // var = var1 --> remplace var par var1
                removeConstraint(c);
                return c.var1();
            }
            // Cherche contrainte de type = avec var comme var1 et var2 = null
            if (c.type() == ConstraintType.EQUALS && c.var1() == var && c.var2() == null && c.result() != null) {
                // result = var --> remplace var par result  
                removeConstraint(c);
                return c.result();
            }
        }
        return null;
    }
    
    /**
     * Remplace toutes les occurrences d'une variable par une autre dans les contraintes.
     */
    private void replaceVariableInConstraints(Variable oldVar, Variable newVar) {
        for (int i = 0; i < constraints.size(); i++) {
            Constraint c = constraints.get(i);
            Constraint newConstraint = replaceVariableInConstraint(c, oldVar, newVar);
            if (newConstraint != c) {
                constraints.set(i, newConstraint);
            }
        }
    }
    
    /**
     * Remplace une variable dans une contrainte specifique.
     */
    private Constraint replaceVariableInConstraint(Constraint c, Variable oldVar, Variable newVar) {
        Variable newResult = (c.result() == oldVar) ? newVar : c.result();
        Variable newVar1 = (c.var1() == oldVar) ? newVar : c.var1();
        Variable newVar2 = (c.var2() == oldVar) ? newVar : c.var2();
        
        if (newResult != c.result() || newVar1 != c.var1() || newVar2 != c.var2()) {
            return new Constraint(c.type(), newResult, newVar1, newVar2);
        }
        return c;
    }
    
    /**
     * Supprime une contrainte de la liste.
     */
    private void removeConstraint(Constraint c) {
        constraints.remove(c);
    }
    
    /**
     * Optimise les contraintes directes avec des constantes.
     * Par exemple: X > 10 peut reduire directement le domaine de X.
     */
    private void optimizeDirectConstraintsWithConstants() {
        for (int i = 0; i < constraints.size(); i++) {
            Constraint c = constraints.get(i);
            
            // Optimise les contraintes de comparaison avec constantes
            if (isDirectConstraintWithConstant(c)) {
                if (applyDirectConstraintToVariable(c)) {
                    constraints.remove(i);
                    i--; // Ajuste l'index apres suppression
                }
            }
        }
    }
    
    /**
     * Verifie si c'est une contrainte directe avec une constante.
     */
    private boolean isDirectConstraintWithConstant(Constraint c) {
        return (c.type() == ConstraintType.GREATER_THAN || c.type() == ConstraintType.LESS_THAN || 
                c.type() == ConstraintType.GREATER_THAN_OR_EQUAL || c.type() == ConstraintType.LESS_THAN_OR_EQUAL) &&
               c.var1() != null && c.var2() != null &&
               (isConstantVariable(c.var1()) || isConstantVariable(c.var2()));
    }
    
    /**
     * Verifie si une variable est une constante (domaine d'un seul element).
     */
    private boolean isConstantVariable(Variable v) {
        return v.getMin() == v.getMax();
    }
    
    /**
     * Applique directement la contrainte au domaine de la variable.
     */
    private boolean applyDirectConstraintToVariable(Constraint c) {
        Variable var, constVar;
        ConstraintType op = c.type();
        
        if (isConstantVariable(c.var2())) {
            var = c.var1();
            constVar = c.var2();
        } else if (isConstantVariable(c.var1())) {
            var = c.var2();
            constVar = c.var1();
            // Inverse l'operateur car on inverse les operandes
            op = switch (op) {
                case GREATER_THAN -> ConstraintType.LESS_THAN;
                case LESS_THAN -> ConstraintType.GREATER_THAN;
                case GREATER_THAN_OR_EQUAL -> ConstraintType.LESS_THAN_OR_EQUAL;
                case LESS_THAN_OR_EQUAL -> ConstraintType.GREATER_THAN_OR_EQUAL;
                default -> op;
            };
        } else {
            return false;
        }
        
        int constValue = constVar.getMin();
        int newMin = var.getMin();
        int newMax = var.getMax();
        
        switch (op) {
            case GREATER_THAN -> newMin = Math.max(newMin, constValue + 1);
            case GREATER_THAN_OR_EQUAL -> newMin = Math.max(newMin, constValue);
            case LESS_THAN -> newMax = Math.min(newMax, constValue - 1);
            case LESS_THAN_OR_EQUAL -> newMax = Math.min(newMax, constValue);
            default -> {
                // Autres types de contraintes non supportes pour optimisation directe
                return false;
            }
        }
        
        if (newMin <= newMax) {
            var.init(newMin, newMax);
            return true; // Contrainte appliquee, peut etre supprimee
        }
        
        return false; // Contrainte inconsistante
    }
    
    /**
     * Retourne le nombre de variables actuellement dans le builder.
     */
    public int getVariableCount() {
        return variables.size();
    }
    
    /**
     * Retourne le nombre de contraintes actuellement dans le builder.
     */
    public int getConstraintCount() {
        return constraints.size();
    }
}