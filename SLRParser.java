package src;

import java.util.*;

public class SLRParser {
    private Grammar grammar;
    private ParsingTable table = new ParsingTable();
    private List<Set<LR0Item>> states = new ArrayList<>();

    // LR(0) Item representation
    public static class LR0Item {
        public Grammar.Production production;
        public int dotPosition;

        public LR0Item(Grammar.Production p, int dot) {
            this.production = p;
            this.dotPosition = dot;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (o == null || getClass() != o.getClass())
                return false;
            LR0Item lr0Item = (LR0Item) o;
            return dotPosition == lr0Item.dotPosition && Objects.equals(production, lr0Item.production);
        }

        @Override
        public int hashCode() {
            return Objects.hash(production, dotPosition);
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder(production.lhs + " -> ");
            for (int i = 0; i < production.rhs.size(); i++) {
                if (i == dotPosition)
                    sb.append("• ");
                sb.append(production.rhs.get(i)).append(" ");
            }
            if (dotPosition == production.rhs.size())
                sb.append("• ");
            return sb.toString().trim();
        }
    }

    public SLRParser(Grammar g) {
        this.grammar = g;
    }

    // --- Task 1.3: LR(0) Operations ---

    private Set<LR0Item> closure(Set<LR0Item> items) {
        Set<LR0Item> closureSet = new HashSet<>(items);
        boolean changed = true;
        while (changed) {
            changed = false;
            Set<LR0Item> newItems = new HashSet<>();
            for (LR0Item item : closureSet) {
                if (item.dotPosition < item.production.rhs.size()) {
                    String symbolAfterDot = item.production.rhs.get(item.dotPosition);
                    if (grammar.nonTerminals.contains(symbolAfterDot)) {
                        for (Grammar.Production p : grammar.productions) {
                            if (p.lhs.equals(symbolAfterDot)) {
                                LR0Item newItem = new LR0Item(p, 0);
                                if (!closureSet.contains(newItem)) {
                                    newItems.add(newItem);
                                }
                            }
                        }
                    }
                }
            }
            if (closureSet.addAll(newItems))
                changed = true;
        }
        return closureSet;
    }

    private Set<LR0Item> goTo(Set<LR0Item> items, String X) {
        Set<LR0Item> movedItems = new HashSet<>();
        for (LR0Item item : items) {
            if (item.dotPosition < item.production.rhs.size()) {
                if (item.production.rhs.get(item.dotPosition).equals(X)) {
                    movedItems.add(new LR0Item(item.production, item.dotPosition + 1));
                }
            }
        }
        return closure(movedItems);
    }

    // --- Task 1.4: SLR(1) Table Construction ---

    public void buildTable() {
        // Step 1: Initial State I0
        Set<LR0Item> startItems = new HashSet<>();
        startItems.add(new LR0Item(grammar.productions.get(0), 0));
        states.add(closure(startItems));

        List<String> allSymbols = new ArrayList<>();
        allSymbols.addAll(grammar.terminals);
        allSymbols.addAll(grammar.nonTerminals);

        // Step 2: Build Canonical Collection
        for (int i = 0; i < states.size(); i++) {
            for (String X : allSymbols) {
                if (X.equals("@") || X.equals("epsilon"))
                    continue;

                Set<LR0Item> nextState = goTo(states.get(i), X);
                if (nextState.isEmpty())
                    continue;

                int destinationIdx = -1;
                for (int k = 0; k < states.size(); k++) {
                    if (states.get(k).equals(nextState)) {
                        destinationIdx = k;
                        break;
                    }
                }

                if (destinationIdx == -1) {
                    states.add(nextState);
                    destinationIdx = states.size() - 1;
                }

                // Fill Table
                if (grammar.terminals.contains(X)) {
                    table.addAction(i, X, "s" + destinationIdx);
                } else {
                    table.addGoto(i, X, destinationIdx);
                }
            }

            
            for (LR0Item item : states.get(i)) {
               
                if (item.dotPosition == item.production.rhs.size() ||
                        (item.production.rhs.size() == 1 && (item.production.rhs.get(0).equals("@")
                                || item.production.rhs.get(0).equals("epsilon")))) {

                    if (item.production.lhs.equals(grammar.startSymbol)) {
                        table.addAction(i, "$", "acc");
                    } else {
                        Set<String> follow = grammar.followSets.get(item.production.lhs);
                        int prodIndex = grammar.productions.indexOf(item.production);
                        for (String terminal : follow) {
                            table.addAction(i, terminal, "r" + prodIndex);
                        }
                    }
                }
            }
        }
    }

    // --- Task 1.5: Parsing Algorithm ---
public void parse(String inputString) {
        String[] tokens = (inputString.trim() + " $").split("\\s+");
        
        // This is your custom stack for States/Symbols
        src.Stack parseStack = new src.Stack(); 
        
        // FIX: Change <Node.node> to <Node>
        java.util.Stack<Node> nodeStack = new java.util.Stack<>(); 

        int ptr = 0;
        int step = 1;
        // ... rest of the method

        System.out.format("%-5s %-30s %-20s %-15s\n", "Step", "Stack", "Input", "Action");

    while (true) {
    int currentState = parseStack.peekState();
    String currentToken = tokens[ptr];
    String action = table.getAction(currentState, currentToken);

    // Logging the step for your trace table
    System.out.format("%-5d %-30s %-20s %-15s\n", 
        step++, parseStack.toString(), 
        String.join(" ", Arrays.copyOfRange(tokens, ptr, tokens.length)), 
        (action == null ? "ERROR" : action));

    if (action == null) {
        System.err.println("Syntax Error: No transition for " + currentToken + " in state " + currentState);
        return; // Break out of never-ending loop on error
    }

    if (action.equals("acc")) {
        System.out.println("\nSUCCESS: String accepted.");
        if (!nodeStack.isEmpty()) {
            nodeStack.peek().print("", true);
        }
        break; // THE ONLY WAY TO SUCCESSFULLY EXIT
    } 
    
    if (action.startsWith("s")) {
        // SHIFT
        int nextState = Integer.parseInt(action.substring(1));
        parseStack.push(currentToken, nextState);
        nodeStack.push(new Node(currentToken));
        ptr++; // Consume the token
    } 
    else if (action.startsWith("r")) {
        // REDUCE
        int prodIdx = Integer.parseInt(action.substring(1));
        Grammar.Production p = grammar.productions.get(prodIdx);
        
        Node parent = new Node(p.lhs);
        boolean isEpsilon = p.rhs.get(0).equals("@") || p.rhs.get(0).equals("epsilon");
        int symbolsToPop = isEpsilon ? 0 : p.rhs.size();

        for (int i = 0; i < symbolsToPop; i++) {
            if (!nodeStack.isEmpty()) {
                parent.addChild(nodeStack.pop());
            }
        }
        nodeStack.push(parent);
        
        parseStack.pop(symbolsToPop);
        int stateAfterPop = parseStack.peekState();
        
        Integer gotoState = table.getGoto(stateAfterPop, p.lhs);
        if (gotoState != null) {
            parseStack.push(p.lhs, gotoState);
        } else {
            System.err.println("Goto Error: No transition for " + p.lhs);
            return;
        }
        // IMPORTANT: We do NOT ptr++ here. 
        // We stay on the same token to see what to do after the reduction.
    }
}
}

    public void displayTable() {
        // Use a wrapper or direct call to ParsingTable's display logic
        System.out.println("SLR(1) States Count: " + states.size());
    }

    public int getStateCount() {
        return states.size();
    }

    public boolean hasConflicts() {
        return table.hasConflicts();
    }
}