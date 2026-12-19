package test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class Guard extends Enemy {

    private int direction;

    // 0 = Up, 1 = Right, 2 = Down, 3 = Left
    private final int[] dx = {-1, 0, 1, 0};
    private final int[] dy = {0, 1, 0, -1};

    public Guard(String enemyName, int x, int y) {
        super(enemyName, x, y);
        direction = 0;
    }

    // Moves straight until blocked, then picks another open direction (avoiding reverse if possible)
    @Override
    public void move(char[][] grid) {
        if (grid == null || grid.length == 0) {
            return;
        }

        int currentX = getX();
        int currentY = getY();

        // 1. Try continuing straight
        int straightX = currentX + dx[direction];
        int straightY = currentY + dy[direction];
        if (isWalkable(grid, straightX, straightY)) {
            setPosition(straightX, straightY);
            return;
        }

        // 2. Collect all valid alternative directions
        int oppositeDirection = (direction + 2) % 4;
        List<Integer> alternatives = new ArrayList<>();
        boolean canGoBack = false;

        for (int dir = 0; dir < 4; dir++) {
            if (dir == direction) {
                continue;
            }
            int nextX = currentX + dx[dir];
            int nextY = currentY + dy[dir];
            if (isWalkable(grid, nextX, nextY)) {
                if (dir == oppositeDirection) {
                    canGoBack = true;
                } else {
                    alternatives.add(dir);
                }
            }
        }

        // 3. Prefer non-reverse directions; fall back to backwards only in a dead end
        if (alternatives.isEmpty() && canGoBack) {
            alternatives.add(oppositeDirection);
        }

        if (alternatives.isEmpty()) {
            return; // Completely boxed in
        }

        Collections.shuffle(alternatives, ThreadLocalRandom.current());
        int chosenDirection = alternatives.get(0);
        direction = chosenDirection;
        setPosition(currentX + dx[chosenDirection], currentY + dy[chosenDirection]);
    }

    private boolean isWalkable(char[][] grid, int x, int y) {
        return x >= 0 && x < grid.length &&
               y >= 0 && y < grid[x].length &&
               grid[x][y] != '#';
    }
}
