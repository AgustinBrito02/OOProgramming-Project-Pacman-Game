package test;

public abstract class Entity {

    protected Vector2D position;

    public Entity(int x, int y) {
        this.position = new Vector2D(x, y);
    }

    public Vector2D getPosition() {
        return position;
    }

    public int getX() {
        return position.getX();
    }

    public int getY() {
        return position.getY();
    }

    public void setPosition(int x, int y) {
        position.setPosition(x, y);
    }
}
