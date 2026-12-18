package test;

import java.util.Random;

public class Chaos extends Enemy {

    private Random random;

    public Chaos(String enemyName, int x, int y) {
        super(enemyName, x, y);
        random = new Random();
    }

    @Override
    public void move(char[][] grid) {

        int[] dx = {-1, 1, 0, 0};
        int[] dy = {0, 0, -1, 1};

        //Chaos just chooses a random direction
        int direction = random.nextInt(4);

        int nextX = getX() + dx[direction];
        int nextY = getY() + dy[direction];

        //Checks for boundaries and walls
        if (nextX >= 0 && nextX < grid.length &&
            nextY >= 0 && nextY < grid[nextX].length &&
            grid[nextX][nextY] != '#') {

            setPosition(nextX, nextY);
        }
    }
}
