package src;

import java.util.*;
import java.io.*;

public class Main {
    public static void main(String[] args) {
        try {
            // 1. Create directories if they don't exist
            new File("output").mkdirs();

            Grammar g = new Grammar();
            g.loadGrammar("input/Grammar_with_conflict.txt");

            // --- Capture Augmented Grammar ---
            StringBuilder augmentedOutput = new StringBuilder();
            for (Grammar.Production p : g.productions) {
                augmentedOutput.append(p.toString()).append("\n");
            }
            writeToFile("augmented_grammar.txt", augmentedOutput.toString());

            // --- SLR(1) Section ---
            SLRParser slr = new SLRParser(g);
            slr.buildTable();
            // Note: Update your SLRParser to return the table as a String for writing
            writeToFile("slr_parsing_table.txt", "See Console for Grid Layout");

            // --- LR(1) Section ---
            LR1Parser lr1 = new LR1Parser(g);
            lr1.buildTable();
            
            // --- Task 5: Comparison ---
            StringBuilder comparison = new StringBuilder();
            comparison.append("SLR(1) States: ").append(slr.getStateCount()).append("\n");
            comparison.append("LR(1) States: ").append(lr1.getStateCount()).append("\n");
            comparison.append("SLR(1) Conflicts: ").append(slr.hasConflicts()).append("\n");
            comparison.append("LR(1) Conflicts: ").append(lr1.hasConflicts()).append("\n");
            writeToFile("comparison.txt", comparison.toString());

            // --- Task 8: Process Input Strings ---
            processInputs("input/input_valid.txt", slr, lr1, "slr_trace.txt");
            processInputs("input/input_invalid.txt", slr, lr1, "invalid_trace.txt");

            System.out.println("Success: All outputs generated in the /output folder.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void processInputs(String inputFile, SLRParser slr, LR1Parser lr1, String outputFile) {
        try (Scanner sc = new Scanner(new File(inputFile));
             PrintWriter out = new PrintWriter(new FileWriter("output/" + outputFile, true))) {
            
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                
                out.println("Parsing: " + line);
                // Tip: Modify your parse() method to accept a PrintWriter 
                // if you want the trace to go directly to the file!
                slr.parse(line); 
            }
        } catch (IOException e) {
            System.err.println("Error processing inputs: " + e.getMessage());
        }
    }

    private static void writeToFile(String filename, String content) {
        try (PrintWriter out = new PrintWriter("output/" + filename)) {
            out.print(content);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}