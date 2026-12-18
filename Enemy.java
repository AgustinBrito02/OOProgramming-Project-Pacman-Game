package test;

public abstract class Enemy extends Entity {

    private String enemyName;

    public Enemy(String enemyName, int x, int y) {
        super(x, y);
        this.enemyName = enemyName;
    }

    public String getEnemyName() {
        return enemyName;
    }

    public boolean killPlayer(int playerX, int playerY) {
        return getX() == playerX && getY() == playerY;
    }

    public abstract void move(char[][] grid);
}