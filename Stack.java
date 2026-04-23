package src;

import java.util.*;

/**
 * A custom Stack implementation for LR parsing.
 * This stack manages the current state of the parser (integers) 
 * and the grammar symbols (strings).
 */
public class Stack {
    // We use an internal java.util.Stack to hold both Integers and Strings
    private java.util.Stack<Object> internalStack = new java.util.Stack<>();

    public Stack() {
        // According to the LR algorithm, the stack always starts with State 0
        internalStack.push(0);
    }

    /**
     * Returns the current state at the top of the stack.
     */
    public int peekState() {
        Object top = internalStack.peek();
        if (top instanceof Integer) {
            return (int) top;
        }
        throw new IllegalStateException("Top of stack is not a state! Found: " + top);
    }

    /**
     * Performs a 'Shift' operation by pushing a symbol and the resulting state.
     */
    public void push(String symbol, int state) {
        internalStack.push(symbol);
        internalStack.push(state);
    }

    /**
     * Performs a 'Reduce' operation by popping 'n' symbols.
     * Since every symbol is paired with a state, we pop 2 * n elements.
     */
    public void pop(int n) {
        // A reduction of A -> alpha means we remove |alpha| symbols.
        // Each symbol has a state above it, so we pop 2 elements per symbol.
        for (int i = 0; i < 2 * n; i++) {
            if (!internalStack.isEmpty()) {
                internalStack.pop();
            }
        }
    }

    /**
     * Returns a string representation for the trace table.
     */
    @Override
    public String toString() {
        return internalStack.toString();
    }
}