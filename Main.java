package test;

import java.util.LinkedList;
import java.util.Queue;
import java.util.Random;
import java.util.Scanner;

public class Main {

    public static void printGrid(char[][] grid, int gridSize, int playerX, int playerY) {
        System.out.println("^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^");
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                if (i == playerX && j == playerY) {
                    System.out.print(" @ ");
                } else if (grid[i][j] == '#') {
                    System.out.print("[H]");
                } else {
                    if (hasLineOfSight(grid, playerX, playerY, i, j)) {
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

    public static void main(String[] args) {
        int GRID_SIZE = 16;
        int CUR_X = 7;
        int CUR_Y = 7;

        char[][] gridMain = generateGrid(GRID_SIZE, CUR_X, CUR_Y, 0.28);

        Scanner scanner = new Scanner(System.in);
        System.out.println("Controls: W (up), A (left), S (down), D (right). Type Q for exit.");

        while (true) {
            printGrid(gridMain, GRID_SIZE, CUR_X, CUR_Y);

            String input = scanner.nextLine().trim().toLowerCase();
            int nextX = CUR_X;
            int nextY = CUR_Y;

            switch (input) {
                case "w" -> nextX--;
                case "s" -> nextX++;
                case "a" -> nextY--;
                case "d" -> nextY++;
                case "q" -> {
                    scanner.close();
                    return;
                }
                default -> {
                    System.out.println("Unknown move. Use W, A, S, D or Q.");
                    continue;
                }
            }

            if (gridMain[nextX][nextY] != '#') {
                CUR_X = nextX;
                CUR_Y = nextY;
            } else {
                System.out.println("You can't move here. There is a wall!");
            }
        }
    }
}
