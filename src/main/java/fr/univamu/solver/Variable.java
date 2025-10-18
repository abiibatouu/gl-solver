package fr.univamu.solver;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class Variable extends Interval {

    static private long anonymousCounter = 0;
	final private String name;
	final private boolean named;
	private final List<Consumer<Variable>> observers = new ArrayList<>();

	public Variable() {
		named = false;
		name = "_" + (++anonymousCounter);
	}

	public Variable(String _name) {
		named = true;
		name = _name;
	}

	public int getFixedValue() {
		if (isOneValue()) {
			return (getMin());
		}
		throw new IllegalStateException("variable not fixed: " + this);
	}

	public String toString() {
		return (String.format("%s%s", this.name, super.toString()));
	}

	@Override
	public boolean equals(Object obj) {
		return super.equals(obj);
	}

	public String getName() {
		return name;
	}

	public boolean isNamed() {
		return named;
	}
	
	/**
	 * Ajoute un observateur qui sera notifié lors des changements de domaine.
	 * 
	 * @param observer L'observateur à ajouter
	 */
	public void addObserver(Consumer<Variable> observer) {
		observers.add(observer);
	}
	
	/**
	 * Supprime un observateur.
	 * 
	 * @param observer L'observateur à supprimer
	 */
	public void removeObserver(Consumer<Variable> observer) {
		observers.remove(observer);
	}
	
	/**
	 * Notifie tous les observateurs d'un changement de domaine.
	 */
	private void notifyObservers() {
		for (Consumer<Variable> observer : observers) {
			observer.accept(this);
		}
	}
	
	/**
	 * Override de la méthode reduce pour notifier les observateurs des changements.
	 */
	@Override
	public boolean reduce(int newMin, int newMax) {
		boolean changed = super.reduce(newMin, newMax);
		if (changed) {
			notifyObservers();
		}
		return changed;
	}

}
