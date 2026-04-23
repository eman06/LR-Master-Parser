package src;

import java.util.*;

public class ParsingTable {
    // Outer Map Key: State Index, Inner Map Key: Symbol (Terminal/Non-Terminal)
    private final Map<Integer, Map<String, String>> actionTable;
    private final Map<Integer, Map<String, Integer>> gotoTable;
    private boolean hasConflict = false;

    public ParsingTable() {
        this.actionTable = new HashMap<>();
        this.gotoTable = new HashMap<>();
    }

    /**
     * Adds an action (shift, reduce, or accept) to the table.
     * Detects Shift/Reduce and Reduce/Reduce conflicts.
     */
    public void addAction(int state, String terminal, String action) {
        actionTable.putIfAbsent(state, new HashMap<>());
        Map<String, String> row = actionTable.get(state);

        if (row.containsKey(terminal)) {
            String existing = row.get(terminal);
            if (!existing.equals(action)) {
                hasConflict = true;
                System.err.println("CONFLICT at State " + state + " on symbol '" + terminal + "': " +
                        "Existing: " + existing + ", New: " + action);

                // Typical resolution: prioritize Shift over Reduce for Dangling Else
                // Or simply keep the first one and report the grammar is not SLR(1)/LR(1)
            }
        } else {
            row.put(terminal, action);
        }
    }

    /**
     * Adds a transition for non-terminals.
     */
    public void addGoto(int state, String nonTerminal, int nextState) {
        gotoTable.putIfAbsent(state, new HashMap<>());
        gotoTable.get(state).put(nonTerminal, nextState);
    }

    public String getAction(int state, String terminal) {
        if (actionTable.containsKey(state)) {
            return actionTable.get(state).get(terminal);
        }
        return null;
    }

    public Integer getGoto(int state, String nonTerminal) {
        if (gotoTable.containsKey(state)) {
            return gotoTable.get(state).get(nonTerminal);
        }
        return null;
    }

    public boolean hasConflicts() {
        return hasConflict;
    }

    // Helper for display logic
    public Map<Integer, Map<String, String>> getActionTable() {
        return actionTable;
    }

    public Map<Integer, Map<String, Integer>> getGotoTable() {
        return gotoTable;
    }
}