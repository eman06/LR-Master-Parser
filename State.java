package src;

import java.util.*;

/**
 * Represents a state in the Canonical Collection of items.
 * A state is essentially a unique set of items.
 */
public class State<T> {
    private final int id;
    private final Set<T> items;
    private final Map<String, Integer> transitions;

    public State(int id, Set<T> items) {
        this.id = id;
        this.items = Collections.unmodifiableSet(items);
        this.transitions = new HashMap<>();
    }

    public int getId() {
        return id;
    }

    public Set<T> getItems() {
        return items;
    }

    /**
     * Adds a transition from this state to another state via a grammar symbol.
     * 
     * @param symbol      The Terminal or Non-Terminal symbol.
     * @param nextStateId The ID of the resulting state.
     */
    public void addTransition(String symbol, int nextStateId) {
        transitions.put(symbol, nextStateId);
    }

    public Map<String, Integer> getTransitions() {
        return transitions;
    }

   
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        State<?> state = (State<?>) o;
        return Objects.equals(items, state.items);
    }

    @Override
    public int hashCode() {
        return Objects.hash(items);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("State I").append(id).append(":\n");
        for (T item : items) {
            sb.append("  ").append(item.toString()).append("\n");
        }
        return sb.toString();
    }
}