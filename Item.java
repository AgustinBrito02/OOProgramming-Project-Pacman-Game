package test;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public abstract class Item extends Entity implements Comparable<Item> {

    //Nested types

    public interface Modificable {
        boolean comprobarModificacion();
        void modifica();
    }

    public interface GameContext {
        void addScore(int points);
        void freezeEnemies(int turns);
    }

    public static class ItemFileException extends Exception {
        private static final long serialVersionUID = 1L;
        public ItemFileException(String msg) { super(msg); }
        public ItemFileException(String msg, Throwable cause) { super(msg, cause); }
    }

    // Score and freeze state. Enemies only need isEnemiesFrozen(); call tick() once per turn
    public static class GameState implements GameContext {
        private int score, frozenTurns;
        private final int targetScore;

        public GameState(int targetScore) { this.targetScore = targetScore; }

        @Override public void addScore(int points) { score += points; }
        @Override public void freezeEnemies(int turns) { frozenTurns += turns; }

        public boolean isEnemiesFrozen() { return frozenTurns > 0; }
        public boolean hasWon() { return score >= targetScore; }
        public void tick() { if (frozenTurns > 0) frozenTurns--; }

        @Override
        public String toString() {
            return "Score: " + score + "/" + targetScore
                    + (isEnemiesFrozen() ? " | Enemies frozen: " + frozenTurns + " turns" : "");
        }
    }

    //Item

    private final String name;
    private final char symbol;
    private boolean collected;

    protected Item() { this("Unknown item", '?'); }
    protected Item(String name, char symbol) { this(name, symbol, -1, -1); }
    protected Item(String name, char symbol, int x, int y) {
    	super(x,y);
        this.name = name;
        this.symbol = symbol;
    }

    protected abstract void apply(GameContext ctx);
    public abstract String getDescription();

    //Points this item adds to the score (0 for items that give none)
    public int getPointValue() { return 0; }

    //Picks up the item; it can only be collected once. 
    public final void collect(GameContext ctx) {
        if (collected) return;
        collected = true;
        apply(ctx);
    }

    public String getName() { return name; }
    public char getSymbol() { return symbol; }
    public boolean isCollected() { return collected; }

    @Override
    public String toString() {
        return getClass().getSimpleName() + " '" + name + "' [" + symbol + "] at ("
                + getX() + "," + getY() + ") - " + getDescription();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Item other = (Item) o;
        return getX() == other.getX() && getY() == other.getY() && name.equals(other.name);
    }

    @Override
    public int hashCode() { return Objects.hash(getClass(), name, getX(), getY()); }

    // Order: name, then row, then column. 
    @Override
    public int compareTo(Item other) {
        int c = name.compareTo(other.name);
        if (c == 0) c = Integer.compare(getX(), other.getX());
        if (c == 0) c = Integer.compare(getY(), other.getY());
        return c;
    }

    //Static file reading, placement and queries 
    // File format, one item per line ('#' = comment):  TYPE;name;value;quantity
    // Example:  POINT;Dot;10;20   GOLDEN;Cherry;50;3   FREEZE;Ice;3;2

    public static List<Item> loadItems(String path) throws ItemFileException {
        List<Item> items = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            int n = 0;
            while ((line = br.readLine()) != null) {
                n++;
                line = line.trim();
                if (!line.isEmpty() && !line.startsWith("#")) {
                    parseLine(line, n, items);
                }
            }
        } catch (IOException e) {
            throw new ItemFileException("Could not read item file: " + path, e);
        }
        if (items.isEmpty()) {
            throw new ItemFileException("The item file contains no items: " + path);
        }
        return items;
    }

    private static void parseLine(String line, int n, List<Item> out) throws ItemFileException {
        String[] p = line.split(";");
        if (p.length != 4) {
            throw new ItemFileException("Line " + n + ": expected TYPE;name;value;quantity");
        }
        int value, quantity;
        try {
            value = Integer.parseInt(p[2].trim());
            quantity = Integer.parseInt(p[3].trim());
        } catch (NumberFormatException e) {
            throw new ItemFileException("Line " + n + ": value and quantity must be numbers", e);
        }
        if (value <= 0 || quantity <= 0) {
            throw new ItemFileException("Line " + n + ": value and quantity must be positive");
        }
        String type = p[0].trim().toUpperCase();
        String name = p[1].trim();
        for (int i = 0; i < quantity; i++) {
            out.add(switch (type) {
                case "POINT" -> new PointItem(name, value);
                case "GOLDEN" -> new GoldenPointItem(name, value);
                case "FREEZE" -> new FreezeItem(name, value);
                default -> throw new ItemFileException("Line " + n + ": unknown type '" + type + "'");
            });
        }
    }

    // Used when the item file is missing or broken
    public static List<Item> defaultItems() {
        List<Item> items = new ArrayList<>();
        for (int i = 0; i < 20; i++) items.add(new PointItem());
        for (int i = 0; i < 3; i++) items.add(new GoldenPointItem());
        for (int i = 0; i < 2; i++) items.add(new FreezeItem());
        return items;
    }

    //Puts each item on a random free floor cell ('*'), never on the spawn point. 
    public static void placeItems(
            char[][] grid,
            List<Item> items,
            int spawnX,
            int spawnY,
            List<Enemy> enemies) throws ItemFileException {

        List<int[]> free = new ArrayList<>();

        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[i].length; j++) {

                if (grid[i][j] != '*' || (i == spawnX && j == spawnY)) {
                    continue;
                }
                
                //Making sure the items only spawn in the free slots
                boolean occupied = false;

                for (Enemy enemy : enemies) {
                    if (enemy.getX() == i && enemy.getY() == j) {
                        occupied = true;
                        break;
                    }
                }

                if (!occupied) {
                    free.add(new int[]{i, j});
                }
            }
        }
        
        //Error message in case the randomly generated map doesn't have enough cell for every item
        if (items.size() > free.size()) {
            throw new ItemFileException("Not enough free cells for all items.");
        }

        Collections.shuffle(free);

        for (int i = 0; i < items.size(); i++) {
            items.get(i).setPosition(free.get(i)[0], free.get(i)[1]);
        }
    }

    // Returns the uncollected item at (x,y), or null. 
    public static Item getItemAt(List<Item> items, int x, int y) {
        for (Item item : items)
            if (!item.collected && item.getX() == x && item.getY() == y) return item;
        return null;
    }

    // Total points of all items; used to pick the target score. 
    public static int totalPoints(List<Item> items) {
        int total = 0;
        for (Item item : items) total += item.getPointValue();
        return total;
    }
}