package src;

import java.util.*;

public class LR1Parser {
    private Grammar grammar;
    private List<Set<LR1Item>> states = new ArrayList<>();
    private Map<Integer, Map<String, String>> actionTable = new HashMap<>();
    private Map<Integer, Map<String, Integer>> gotoTable = new HashMap<>();
    private boolean conflictFound = false;

    public static class LR1Item {
        public Grammar.Production production;
        public int dotPosition;
        public String lookahead;

        public LR1Item(Grammar.Production p, int dot, String lookahead) {
            this.production = p;
            this.dotPosition = dot;
            this.lookahead = lookahead;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (o == null || getClass() != o.getClass())
                return false;
            LR1Item lr1Item = (LR1Item) o;
            return dotPosition == lr1Item.dotPosition &&
                    Objects.equals(production, lr1Item.production) &&
                    Objects.equals(lookahead, lr1Item.lookahead);
        }

        @Override
        public int hashCode() {
            return Objects.hash(production, dotPosition, lookahead);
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
            sb.append(", ").append(lookahead);
            return sb.toString();
        }
    }

    public LR1Parser(Grammar g) {
        this.grammar = g;
    }

    // --- Task 2.1: LR(1) Operations ---

    private Set<LR1Item> closure(Set<LR1Item> items) {
        Set<LR1Item> closureSet = new HashSet<>(items);
        boolean changed = true;
        while (changed) {
            changed = false;
            Set<LR1Item> newItems = new HashSet<>();
            for (LR1Item item : closureSet) {
                if (item.dotPosition < item.production.rhs.size()) {
                    String B = item.production.rhs.get(item.dotPosition);
                    if (grammar.nonTerminals.contains(B)) {
                        List<String> betaA = new ArrayList<>(
                                item.production.rhs.subList(item.dotPosition + 1, item.production.rhs.size()));
                        betaA.add(item.lookahead);

                        Set<String> lookaheads = grammar.getFirstOfSequence(betaA);

                        for (Grammar.Production p : grammar.productions) {
                            if (p.lhs.equals(B)) {
                                for (String b : lookaheads) {
                                    LR1Item newItem = new LR1Item(p, 0, b);
                                    if (!closureSet.contains(newItem)) {
                                        newItems.add(newItem);
                                    }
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

    private Set<LR1Item> goTo(Set<LR1Item> items, String X) {
        Set<LR1Item> movedItems = new HashSet<>();
        for (LR1Item item : items) {
            if (item.dotPosition < item.production.rhs.size() && item.production.rhs.get(item.dotPosition).equals(X)) {
                movedItems.add(new LR1Item(item.production, item.dotPosition + 1, item.lookahead));
            }
        }
        return closure(movedItems);
    }

    public void buildTable() {
        Set<LR1Item> startItems = new HashSet<>();
        startItems.add(new LR1Item(grammar.productions.get(0), 0, "$"));
        states.add(closure(startItems));

        List<String> symbols = new ArrayList<>();
        symbols.addAll(grammar.nonTerminals);
        symbols.addAll(grammar.terminals);

        for (int i = 0; i < states.size(); i++) {
            Set<LR1Item> I = states.get(i);
            actionTable.put(i, new HashMap<>());
            gotoTable.put(i, new HashMap<>());

            for (String X : symbols) {
                Set<LR1Item> nextState = goTo(I, X);
                if (nextState.isEmpty())
                    continue;

                int j = -1;
                for (int k = 0; k < states.size(); k++) {
                    if (states.get(k).equals(nextState)) {
                        j = k;
                        break;
                    }
                }
                if (j == -1) {
                    states.add(nextState);
                    j = states.size() - 1;
                }

                if (grammar.terminals.contains(X)) {
                    actionTable.get(i).put(X, "s" + j);
                } else {
                    gotoTable.get(i).put(X, j);
                }
            }

            for (LR1Item item : I) {
                if (item.dotPosition == item.production.rhs.size()) {
                    if (item.production.lhs.equals(grammar.startSymbol)) {
                        actionTable.get(i).put("$", "acc");
                    } else {
                        String actionKey = item.lookahead;
                        String reduceVal = "r" + grammar.productions.indexOf(item.production);

                        if (actionTable.get(i).containsKey(actionKey)) {
                            String existing = actionTable.get(i).get(actionKey);
                            if (!existing.equals(reduceVal)) {
                                conflictFound = true;
                                System.out.println("LR(1) Conflict at state " + i + " on terminal " + actionKey);
                            }
                        }
                        actionTable.get(i).put(actionKey, reduceVal);
                    }
                }
            }
        }
    }

    // --- Task 2.3: Parsing Algorithm ---

    public void parse(String input) {
        String[] tokens = (input.trim() + " $").split("\\s+");
        src.Stack stack = new src.Stack();
        java.util.Stack<Node> nodeStack = new java.util.Stack<>();
        int index = 0;
        int step = 1;

        System.out.format("%-5s %-30s %-20s %-15s\n", "Step", "Stack", "Input", "Action");

        while (true) {
            int s = stack.peekState();
            String a = tokens[index];
            String action = actionTable.get(s).get(a);

            System.out.format("%-5d %-30s %-20s %-15s\n",
                    step++, stack.toString(),
                    String.join(" ", Arrays.copyOfRange(tokens, index, tokens.length)),
                    (action == null ? "ERROR" : action));

            if (action == null) {
                System.out.println("LR(1) Parsing Error.");
                return;
            } else if (action.startsWith("s")) {
                int nextState = Integer.parseInt(action.substring(1));
                stack.push(a, nextState);
                nodeStack.push(new Node(a));
                index++;
            } else if (action.startsWith("r")) {
                int prodIdx = Integer.parseInt(action.substring(1));
                Grammar.Production p = grammar.productions.get(prodIdx);

                Node parent = new Node(p.lhs);
                int rhsSize = (p.rhs.get(0).equals("@") || p.rhs.get(0).equals("epsilon")) ? 0 : p.rhs.size();

                for (int i = 0; i < rhsSize; i++) {
                    parent.addChild(nodeStack.pop());
                }
                nodeStack.push(parent);

                stack.pop(rhsSize);
                int stateTop = stack.peekState();
                stack.push(p.lhs, gotoTable.get(stateTop).get(p.lhs));
            } else if (action.equals("acc")) {
                System.out.println("\nSUCCESS: LR(1) Accepted String.");
                nodeStack.peek().print("", true);
                return;
            }
        }
    }

    public int getStateCount() {
        return states.size();
    }

    public boolean hasConflicts() {
        return conflictFound;
    }

    public void displayTable() {
        if (states.isEmpty()) {
            System.out.println("Table not built yet.");
            return;
        }

        List<String> terminalsList = new ArrayList<>(grammar.terminals);
        Collections.sort(terminalsList);
        List<String> nonTerminalsList = new ArrayList<>(grammar.nonTerminals);
        nonTerminalsList.remove(grammar.startSymbol);
        Collections.sort(nonTerminalsList);

        int width = 10;
        String format = "%-" + width + "s";

        System.out.println("\nLR(1) Parsing Table:");
        System.out.print(String.format(format, "State") + "| ");
        for (String t : terminalsList)
            System.out.print(String.format(format, t));
        System.out.print("| ");
        for (String nt : nonTerminalsList)
            System.out.print(String.format(format, nt));
        System.out.println();

        for (int i = 0; i < states.size(); i++) {
            System.out.print(String.format(format, i) + "| ");
            for (String t : terminalsList)
                System.out.print(String.format(format, actionTable.get(i).getOrDefault(t, "")));
            System.out.print("| ");
            for (String nt : nonTerminalsList) {
                Integer gt = gotoTable.get(i).get(nt);
                System.out.print(String.format(format, gt == null ? "" : gt.toString()));
            }
            System.out.println();
        }
    }
}