package src;

import java.util.*;

public class Node {
    public String value;
    public List<Node> children = new ArrayList<>();

    public Node(String value) {
        this.value = value;
    }

    
    public void addChild(Node child) {
        if (child != null) {
            this.children.add(0, child);
        }
    }

   
    public void print(String prefix, boolean isTail) {
        System.out.println(prefix + (isTail ? "└── " : "├── ") + value);
        for (int i = 0; i < children.size() - 1; i++) {
            children.get(i).print(prefix + (isTail ? "    " : "│   "), false);
        }
        if (children.size() > 0) {
            children.get(children.size() - 1).print(prefix + (isTail ? "    " : "│   "), true);
        }
    }
}