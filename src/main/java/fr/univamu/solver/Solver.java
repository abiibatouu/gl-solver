package fr.univamu.solver;

import java.util.LinkedList;
import java.util.List;

public class Solver implements ISolver {

    private static final int CHECK_INTERVALS_STRATEGY = 1;
    private static final int REDUCE_AND_CHECK_INTERVALS_STRATEGY = 2;
    private static final int ALWAYS_REDUCE_STRATEGY = 3;

    private final ProblemBuilder problemBuilder = new ProblemBuilder();
    private Problem problem = null;
    private Solutions solutions = null;
    private Checker checker = null;
    private int strategy = CHECK_INTERVALS_STRATEGY;
    private IStrategy solverStrategy = new DefaultStrategy();

    private long solutionsCounter = 0;
    private long nodesCounter = 0;
    private long maxNodes = 1000_000_000L;
    private boolean verbose = true;
    private boolean modified = false;

    public void reduceAndCheckIntervalsStrategy() {
        setStrategy(new ReduceAndCheckIntervalsStrategy());
        strategy = REDUCE_AND_CHECK_INTERVALS_STRATEGY;
    }

    /**
     * Configure le solver pour utiliser la stratégie AlwaysReduceStrategy.
     * Cette stratégie effectue une réduction à chaque étape de recherche.
     */
    public void alwaysReduceStrategy() {
        setStrategy(new AlwaysReduceStrategy());
        strategy = ALWAYS_REDUCE_STRATEGY;
    }

    private void reduceAddConstraint(Constraint c) {
        modified = c.result().reduce(c.var1().add(c.var2())) || modified;
        modified = c.var1().reduce(c.result().sub(c.var2())) || modified;
        modified = c.var2().reduce(c.result().sub(c.var1())) || modified;
    }

    private void reduceMulConstraint(Constraint c) {
        for (int i = 0; i < 3; i++) {
            modified = c.result().reduce(c.var1().mul(c.var2())) || modified;
            modified = c.var2().reduce(c.result().inverseMul(c.var1())) || modified;
            modified = c.var1().reduce(c.result().inverseMul(c.var2())) || modified;
        }
    }

    private void reduce(Constraint c) {
        switch (c.type()) {
            case ADDITION:
                reduceAddConstraint(c);
                break;
            case MULTIPLICATION:
                reduceMulConstraint(c);
                break;
            default:
                // Autres contraintes non implementees pour la reduction
                break;
        }
    }

    private void reduce() {
        if (verbose && problem != null) {
            System.out.println("Variables before reduction:");
            problem.variables().forEach(System.out::println);
        }

        do {
            modified = false;
            if (problem != null) {
                problem.constraints().forEach(this::reduce);
            }
        } while (modified);

        if (verbose && problem != null) {
            System.out.println("Variables after reduction:");
            problem.variables().forEach(System.out::println);
        }
    }

    private boolean checkConstraints() {
        if (problem == null) return true;
        if (checker == null) {
            checker = new Checker(problem);
        }
        return checker.verifyAll();
    }
    
    /**
     * Verifie les contraintes affectees par une variable modifiee.
     * @param modifiedVariable la variable qui a ete modifiee
     * @return true si toutes les contraintes concernees sont satisfaites
     */
    private boolean checkConstraints(Variable modifiedVariable) {
        if (problem == null || modifiedVariable == null) return true;
        if (checker == null) {
            checker = new Checker(problem);
        }
        return checker.verifyAffectedConstraints(modifiedVariable);
    }

    private Variable findVariable() {
        if (problem == null) return null;
        Variable best = null;
        for (Variable v : problem.variables()) {
            if (v.isOneValue()) continue;
            if (best == null) {
                best = v;
            } else if (v.getSize() < best.getSize()) {
                best = v;
            }
        }
        return best;
    }

    private void findSolutions() {
        if (++nodesCounter > maxNodes) {
            throw new IllegalStateException("too many nodes");
        }
        
        // Utilisation de la stratégie pour la vérification
        if (!solverStrategy.check(checker, null)) {
            return;
        }
        
        // Utilisation de la stratégie pour le choix de variable
        var v = solverStrategy.chooseVariable(problem != null ? problem.variables() : null);
        if (v == null) {
            solutionsCounter++;
            if (solutions != null && problem != null) {
                solutions.addSolution(problem.variables());
            }
            return;
        }

        int min = v.getMin();
        int max = v.getMax();

        // Utilisation de la stratégie pour le pas d'exploration
        int step = solverStrategy.step(v);
        if (step <= 0) {
            return; // Pas d'exploration possible
        }

        // explorer le domaine
        for (int value = min; value <= max; value += step) {
            v.init(value, Math.min(value + step - 1, max));
            // Utilisation de la stratégie pour la vérification après modification
            if (solverStrategy.check(checker, v)) {
                findSolutions();
            }
        }
        v.init(min, max);
    }

    private Variable newVar(int min, int max) {
        return problemBuilder.newVar(min, max);
    }

    private Variable newVar() {
        return problemBuilder.newVar();
    }

    public Variable newVar(String name, int min, int max) {
        return problemBuilder.newVar(name, min, max);
    }

    public Variable newConstant(int value) {
        return problemBuilder.newVar(value, value);
    }

    public void eq(Variable a, Variable b) {
        sub(newConstant(0), a, b); // 0 = A - B
    }

    private void gt(Variable a, Variable b) {
        sub(newVar(1, Variable.MAX_VALUE), a, b); // Z=A-B,Z>0
    }

    private void get(Variable a, Variable b) {
        sub(newVar(0, Variable.MAX_VALUE), a, b); // Z=A-B, Z>=0
    }

    private void lt(Variable a, Variable b) {
        gt(b, a);
    }

    private void let(Variable a, Variable b) {
        get(b, a);
    }

    private void diff(Variable a, Variable b) {
        problemBuilder.addRelation(ConstraintType.DIFFERENT, a, b);
    }

    public void addAllDiffRelation(Variable... variables) {
        for (int i = 0; i < variables.length; i++)
            for (int j = i + 1; j < variables.length; j++) {
                diff(variables[i], variables[j]);
            }
    }

    private void add(Variable result, Variable a, Variable b) {
        problemBuilder.addRelation('+', result, a, b);
    }

    private void sub(Variable result, Variable a, Variable b) {
        add(a, result, b);
    }

    private void mul(Variable result, Variable a, Variable b) {
        problemBuilder.addRelation('*', result, a, b);
    }

    private void div(Variable result, Variable a, Variable b) {
        problemBuilder.addRelation('/', result, a, b);
    }

    private Variable parseSimpleTerm(List<Object> terms) {
        var first = terms.removeFirst();
        if (first instanceof Variable var) {
            return var;
        }
        if (first instanceof Integer cst) {
            return this.newConstant(cst);
        }
        throw new IllegalArgumentException("bad expression: " + first);
    }

    private boolean parseToken(String token, List<Object> terms) {
        if (!terms.isEmpty()) {
            if (token.equals(terms.getFirst())) {
                terms.removeFirst();
                return true;
            }
        }
        return false;
    }

    private Variable parseMultiplicationTerm(List<Object> terms) {
        var first = parseSimpleTerm(terms);
        if (parseToken("*", terms)) {
            var second = parseMultiplicationTerm(terms);
            var result = newVar();
            mul(result, first, second);
            return result;
        }
        if (parseToken("/", terms)) {
            var second = parseMultiplicationTerm(terms);
            var result = newVar();
            div(result, first, second);
            return result;
        }
        return first;
    }

    private Variable parseAdditionTerm(List<Object> terms) {
        var first = parseMultiplicationTerm(terms);
        if (parseToken("+", terms)) {
            var second = parseAdditionTerm(terms);
            var result = newVar();
            add(result, first, second);
            return result;
        }
        if (parseToken("-", terms)) {
            var second = parseAdditionTerm(terms);
            var result = newVar();
            add(first, result, second);
            return result;
        }
        return first;
    }

    public void addRelation(Variable a, String relation, int constant) {
        addRelation(a, relation, newConstant(constant));
    }

    public void addRelation(Variable a, String relation, Variable b) {
        switch (relation) {
            case "=":
                eq(a, b);
                return;
            case ">":
                gt(a, b);
                return;
            case ">=":
                get(a, b);
                return;
            case "<":
                lt(a, b);
                return;
            case "<=":
                let(a, b);
                return;
            case "<>":
                diff(a, b);
                return;
        }
        throw new IllegalArgumentException("bad relation: " + relation);
    }

    public Variable expression(Object... terms) {
        var termsList = new LinkedList<>(List.of(terms));
        var result = parseAdditionTerm(termsList);
        if (!termsList.isEmpty()) {
            throw new IllegalArgumentException("bad expression: " + termsList);
        }
        return result;
    }

    public long solve() {
        problem = problemBuilder.build();
        solutions = new Solutions();
        checker = new Checker(problem);
        this.solutionsCounter = 0;
        this.nodesCounter = 0;
        
        System.out.println("Résolution du problème...");
        System.out.println("Stratégie de résolution : " + solverStrategy.getClass().getSimpleName());
        
        long start = System.currentTimeMillis();
        
        // Utilisation de la stratégie pour la phase avant recherche
        if (!solverStrategy.before(problem)) {
            System.out.println("La stratégie a détecté un problème impossible à résoudre.");
            return 0;
        }
        
        findSolutions();
        
        long end = System.currentTimeMillis();
        
        // Affichage des résultats
        System.out.println("\n=== RÉSULTATS ===");
        System.out.println("Nombre de contraintes vérifiées : " + checker.getVerificationCount());
        System.out.println("Nombre de solutions trouvées : " + solutions.getCount());
        System.out.println("Temps d'exécution : " + (end - start) + " ms");
        
        return solutionsCounter;
    }

    public long getNodesCounter() {
        return nodesCounter;
    }

    public void setMaxNodes(long maxNodes) {
        this.maxNodes = maxNodes;
    }

    public void setVerbose(boolean verbose) {
        this.verbose = verbose;
    }
    
    public Solutions getSolutions() {
        return solutions;
    }
    
    public long getVerificationCount() {
        return checker != null ? checker.getVerificationCount() : 0;
    }
    
    /**
     * Définit la stratégie à utiliser pour la résolution.
     * @param strategy la stratégie à utiliser
     */
    public void setStrategy(IStrategy strategy) {
        this.solverStrategy = strategy != null ? strategy : new DefaultStrategy();
    }
    
    /**
     * Obtient la stratégie actuellement utilisée.
     * @return la stratégie actuelle
     */
    public IStrategy getStrategy() {
        return solverStrategy;
    }
    


}

