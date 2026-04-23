package src;

import java.util.*;
import java.io.*;

public class Grammar {
    public String startSymbol;
    public List<Production> productions = new ArrayList<>();
    public Set<String> terminals = new HashSet<>();
    public Set<String> nonTerminals = new HashSet<>();
    public Map<String, Set<String>> firstSets = new HashMap<>();
    public Map<String, Set<String>> followSets = new HashMap<>();

    public static class Production {
        public String lhs;
        public List<String> rhs;

        public Production(String lhs, List<String> rhs) {
            this.lhs = lhs;
            this.rhs = rhs;
        }

        @Override
        public String toString() {
            return lhs + " -> " + String.join(" ", rhs);
        }
    }

    public void loadGrammar(String filename) throws IOException {
        BufferedReader br = new BufferedReader(new FileReader(filename));
        String line;
        while ((line = br.readLine()) != null) {
            if (line.trim().isEmpty())
                continue;
            String[] parts = line.split("->");
            String lhs = parts[0].trim();
            nonTerminals.add(lhs);
            if (startSymbol == null)
                startSymbol = lhs;

            String[] rhsSides = parts[1].split("\\|");
            for (String side : rhsSides) {
                List<String> rhs = new ArrayList<>();
                for (String s : side.trim().split("\\s+")) {
                    rhs.add(s);
                    // If it doesn't start with Uppercase and isn't epsilon, it's a terminal
                    if (!Character.isUpperCase(s.charAt(0)) && !s.equals("epsilon") && !s.equals("@")) {
                        terminals.add(s);
                    }
                }
                productions.add(new Production(lhs, rhs));
            }
        }
        br.close();
        terminals.add("$");
        augment();
        computeFirstSets();
        computeFollowSets();
    }

    private void augment() {
        String newStart = startSymbol + "Prime";
        Production p = new Production(newStart, Collections.singletonList(startSymbol));
        productions.add(0, p);
        nonTerminals.add(newStart);
        startSymbol = newStart;
    }

    private void computeFirstSets() {
        for (String t : terminals) {
            Set<String> set = new HashSet<>();
            set.add(t);
            firstSets.put(t, set);
        }
        for (String nt : nonTerminals) {
            firstSets.put(nt, new HashSet<>());
        }

        boolean changed = true;
        while (changed) {
            changed = false;
            for (Production p : productions) {
                Set<String> targetSet = firstSets.get(p.lhs);
                int beforeSize = targetSet.size();

                // Case: A -> epsilon
                if (p.rhs.size() == 1 && (p.rhs.get(0).equals("epsilon") || p.rhs.get(0).equals("@"))) {
                    targetSet.add("@");
                } else {
                    // Case: A -> Y1 Y2 ... Yn
                    boolean canBeEpsilon = true;
                    for (String symbol : p.rhs) {
                        Set<String> symbolFirst = getFirstOfSymbol(symbol);
                        for (String s : symbolFirst) {
                            if (!s.equals("@"))
                                targetSet.add(s);
                        }
                        if (!symbolFirst.contains("@")) {
                            canBeEpsilon = false;
                            break;
                        }
                    }
                    if (canBeEpsilon)
                        targetSet.add("@");
                }
                if (targetSet.size() > beforeSize)
                    changed = true;
            }
        }
    }

    private Set<String> getFirstOfSymbol(String symbol) {
        if (firstSets.containsKey(symbol))
            return firstSets.get(symbol);
        Set<String> set = new HashSet<>();
        if (!Character.isUpperCase(symbol.charAt(0)))
            set.add(symbol);
        return set;
    }

    public Set<String> getFirstOfSequence(List<String> sequence) {
        Set<String> result = new HashSet<>();
        boolean canBeEpsilon = true;
        for (String symbol : sequence) {
            Set<String> first = getFirstOfSymbol(symbol);
            for (String s : first) {
                if (!s.equals("@"))
                    result.add(s);
            }
            if (!first.contains("@")) {
                canBeEpsilon = false;
                break;
            }
        }
        if (canBeEpsilon)
            result.add("@");
        return result;
    }

    private void computeFollowSets() {
        for (String nt : nonTerminals) {
            followSets.put(nt, new HashSet<>());
        }
        followSets.get(startSymbol).add("$");

        boolean changed = true;
        while (changed) {
            changed = false;
            for (Production p : productions) {
                String A = p.lhs;
                for (int i = 0; i < p.rhs.size(); i++) {
                    String B = p.rhs.get(i);
                    if (nonTerminals.contains(B)) {
                        Set<String> followB = followSets.get(B);
                        int beforeSize = followB.size();

                        if (i < p.rhs.size() - 1) {
                            // A -> alpha B beta
                            List<String> beta = p.rhs.subList(i + 1, p.rhs.size());
                            Set<String> firstBeta = getFirstOfSequence(beta);
                            for (String s : firstBeta) {
                                if (!s.equals("@"))
                                    followB.add(s);
                            }
                            if (firstBeta.contains("@")) {
                                followB.addAll(followSets.get(A));
                            }
                        } else {
                            // A -> alpha B
                            followB.addAll(followSets.get(A));
                        }
                        if (followB.size() > beforeSize)
                            changed = true;
                    }
                }
            }
        }
    }

    public void displayAugmented() {
        System.out.println("Augmented Grammar:");
        for (Production p : productions) {
            System.out.println(p);
        }
    }
}