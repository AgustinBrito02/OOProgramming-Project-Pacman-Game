package test;

import java.util.LinkedList;
import java.util.Queue;
import java.util.Random;
import java.util.Scanner;
import java.util.ArrayList;
import java.util.List;


public class Main {

    public static void printGrid(char[][] grid, int gridSize, int playerX, 
    		int playerY, List<Enemy> enemies) {
    	
        System.out.println("^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^");

        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {

                if (i == playerX && j == playerY) {
                    System.out.print(" @ ");
                } else if (grid[i][j] == '#') {
                    System.out.print("[H]");
                } else {
                    Enemy visibleEnemy = null;

                    for (Enemy enemy : enemies) {
                        if (enemy.getX() == i && enemy.getY() == j) {
                            visibleEnemy = enemy;
                            break;
                        }
                    }

                    if (visibleEnemy != null &&
                            hasLineOfSight(grid, playerX, playerY, i, j)) {

                        if (visibleEnemy instanceof Guard) {
                            System.out.print(" G ");
                        } else {
                            System.out.print(" C ");
                        }

                    } else if (hasLineOfSight(grid, playerX, playerY, i, j)) {
                        System.out.print("   ");
                    } else {
                        System.out.print(" ? ");
                    }
                }
            }

            System.out.println();
        }

        System.out.println("∨∨∨∨∨∨∨∨∨∨∨∨∨∨∨∨∨∨∨∨∨∨∨∨∨∨∨∨∨∨∨∨∨∨∨∨∨∨∨∨∨∨∨");
    }

    private static boolean hasLineOfSight(char[][] grid, int x0, int y0, int x1, int y1) {
        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;
        int err = dx - dy;

        int currX = x0;
        int currY = y0;

        while (true) {
            if (currX == x1 && currY == y1) {
                return true;
            }

            if ((currX != x0 || currY != y0) && grid[currX][currY] == '#') {
                return false;
            }

            int e2 = 2 * err;
            if (e2 > -dy) {
                err -= dy;
                currX += sx;
            }
            if (e2 < dx) {
                err += dx;
                currY += sy;
            }
        }
    }

    public static char[][] generateGrid(int gridSize, int spawnX, int spawnY, double wallChance) {
        Random random = new Random();
        char[][] grid = new char[gridSize][gridSize];

        while (true) {
            int totalFloors = 0;

            for (int i = 0; i < gridSize; i++) {
                for (int j = 0; j < gridSize; j++) {
                    if (i == 0 || i == gridSize - 1 || j == 0 || j == gridSize - 1) {
                        grid[i][j] = '#';
                    } else if (i == spawnX && j == spawnY) {
                        grid[i][j] = '*';
                        totalFloors++;
                    } else if (random.nextDouble() < wallChance) {
                        grid[i][j] = '#';
                    } else {
                        grid[i][j] = '*';
                        totalFloors++;
                    }
                }
            }

            if (countReachable(grid, spawnX, spawnY) == totalFloors) {
                return grid;
            }
        }
    }

    private static int countReachable(char[][] grid, int startX, int startY) {
        int size = grid.length;
        boolean[][] visited = new boolean[size][size];
        Queue<int[]> queue = new LinkedList<>();

        queue.add(new int[]{startX, startY});
        visited[startX][startY] = true;
        int reachable = 0;

        int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

        while (!queue.isEmpty()) {
            int[] curr = queue.poll();
            reachable++;

            for (int[] d : dirs) {
                int nx = curr[0] + d[0];
                int ny = curr[1] + d[1];

                if (nx >= 0 && nx < size && ny >= 0 && ny < size
                        && !visited[nx][ny] && grid[nx][ny] == '*') {
                    visited[nx][ny] = true;
                    queue.add(new int[]{nx, ny});
                }
            }
        }
        return reachable;
    }
    
    public static int[] getRandomPosition(char[][] grid,
            int playerX, int playerY, List<Enemy> enemies) {

        Random random = new Random();

        while (true) {
            int x = random.nextInt(grid.length);
            int y = random.nextInt(grid[x].length);

            if (grid[x][y] != '*') {
                continue;
            }

            if (x == playerX && y == playerY) {
                continue;
            }

            boolean occupied = false;

            for (Enemy enemy : enemies) {
                if (enemy.getX() == x && enemy.getY() == y) {
                    occupied = true;
                    break;
                }
            }

            if (!occupied) {
                return new int[]{x, y};
            }
        }
    }

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        
        //Adding a play again feature.
        boolean playAgain = true;

        while (playAgain) {
        	
        	//Resetting player position
        	int GRID_SIZE = 16;
            int CUR_X = 7;
            int CUR_Y = 7;
            
            //Generating a new map for every replay
            char[][] gridMain = generateGrid(GRID_SIZE, CUR_X, CUR_Y, 0.28);
              
            List<Enemy> enemies = new ArrayList<>();

            int[] guardPosition = getRandomPosition(
                      gridMain, CUR_X, CUR_Y, enemies);

            Enemy guard = new Guard(
                      "Guard", guardPosition[0], guardPosition[1]);

            enemies.add(guard);

            int[] chaosPosition = getRandomPosition(
                      gridMain, CUR_X, CUR_Y, enemies);

            Enemy chaos = new Chaos(
                      "Chaos", chaosPosition[0], chaosPosition[1]);

            enemies.add(chaos);
            
            Boolean gameOver = false;
            
            System.out.println("Controls: W (up), A (left), S (down), D (right). Type Q for exit.");
        	
            while (!gameOver) {

                printGrid(gridMain, GRID_SIZE, CUR_X, CUR_Y, enemies);

                String input = scanner.nextLine().trim().toLowerCase();

                int nextX = CUR_X;
                int nextY = CUR_Y;

                switch (input) {
                    case "w" -> nextX--;
                    case "s" -> nextX++;
                    case "a" -> nextY--;
                    case "d" -> nextY++;

                    case "q" -> {
                        playAgain = false;
                        gameOver = true;
                    }

                    default -> {
                        System.out.println("Unknown move. Use W, A, S, D or Q.");
                        continue;
                    }
                }

                if (gameOver) {
                    break;
                }

                if (gridMain[nextX][nextY] != '#') {

                    CUR_X = nextX;
                    CUR_Y = nextY;

                    //Check if player has been caught
                    for (Enemy enemy : enemies) {
                        if (enemy.killPlayer(CUR_X, CUR_Y)) {
                            System.out.println("You were caught by "
                                    + enemy.getEnemyName() + "!");
                            gameOver = true;
                            break;
                        }
                    }

                    if (gameOver) {
                        break;
                    }

                    //Enemy movement
                    for (Enemy enemy : enemies) {

                        int oldX = enemy.getX();
                        int oldY = enemy.getY();

                        enemy.move(gridMain);

                        //Prevent enemies bumping into each other
                        for (Enemy other : enemies) {
                            if (enemy != other &&
                                    enemy.getX() == other.getX() &&
                                    enemy.getY() == other.getY()) {

                                enemy.setPosition(oldX, oldY);
                                break;
                            }
                        }

                        //Check if enemy has caught player
                        if (enemy.killPlayer(CUR_X, CUR_Y)) {
                            System.out.println("You were caught by "
                                    + enemy.getEnemyName() + "!");
                            gameOver = true;
                            break;
                        }
                    }

                    if (gameOver) {
                        System.out.println("GAME OVER!");
                    }

                } else {
                    System.out.println("You can't move here. There is a wall!");
                }
            }

            //Play again option
            if (playAgain) {
                System.out.println("Play again? (Y/N)");
                String answer = scanner.nextLine().trim();

                playAgain = answer.equalsIgnoreCase("Y");
            }
        }

        System.out.println("Thanks for playing!");
        scanner.close();
 
    }
}

