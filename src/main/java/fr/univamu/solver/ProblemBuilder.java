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
        var constantVar = newConstant(constant);
        addRelation(a, relation, constantVar);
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
        return new Problem(new ArrayList<>(variables), new ArrayList<>(constraints));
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