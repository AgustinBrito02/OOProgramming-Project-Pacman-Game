package test;

public class Guard extends Enemy {

    private int direction;

    // 0 = Up, 1 = Right, 2 = Down, 3 = Left
    private final int[] dx = {-1, 0, 1, 0};
    private final int[] dy = {0, 1, 0, -1};

    public Guard(String enemyName, int x, int y) {
        super(enemyName, x, y);
        direction = 0;
    }

    //The guard checks every direction for a wall then hugs the wall to patrol
    @Override
    public void move(char[][] grid) {

        int size = grid.length;

        //Check right, straight, left, then backwards
        int[] turns = {1, 0, 3, 2};

        for (int turn : turns) {

            int newDirection = (direction + turn) % 4;

            int nextX = getX() + dx[newDirection];
            int nextY = getY() + dy[newDirection];

            //Check map boundaries and walls
            if (nextX >= 0 && nextX < size &&
                nextY >= 0 && nextY < grid[nextX].length &&
                grid[nextX][nextY] != '#') {

                direction = newDirection;
                setPosition(nextX, nextY);
                return;
            }
        }
    }
}
