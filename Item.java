package src;
import java.util.*;

public class Item {
    public Grammar.Production production;
    public int dotPosition;
    public String lookahead; 

    public Item(Grammar.Production p, int dot, String lookahead) {
        this.production = p;
        this.dotPosition = dot;
        this.lookahead = lookahead;
    }

    @Override
    public boolean equals(Object o) {
        Item item = (Item) o;
        return dotPosition == item.dotPosition && 
               production.equals(item.production) && 
               Objects.equals(lookahead, item.lookahead);
    }

    @Override
    public int hashCode() {
        return Objects.hash(production, dotPosition, lookahead);
    }
}