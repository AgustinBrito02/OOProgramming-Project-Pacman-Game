package test;

public class PointItem extends Item implements Item.Modificable {

    public static final int MAX_POINTS = 200;

    private int points;

    public PointItem() {
        this("Dot", 10);
    }

    public PointItem(String name, int points) {
        this(name, points, 'o', -1, -1);
    }

    public PointItem(String name, int points, int x, int y) {
        this(name, points, 'o', x, y);
    }

    protected PointItem(String name, int points, char symbol, int x, int y) {
        super(name, symbol, x, y);
        this.points = points;
    }

    public int getPoints() {
        return points;
    }

    @Override
    public int getPointValue() {
        return points;
    }

    @Override
    protected void apply(GameContext ctx) {
        ctx.addScore(points);
    }

    @Override
    public String getDescription() {
        return "gives " + points + " points";
    }

    //Modificable: value can be doubled while uncollected and under the cap 
    @Override
    public boolean comprobarModificacion() {
        return !isCollected() && points * 2 <= MAX_POINTS;
    }

    @Override
    public void modifica() {
        if (comprobarModificacion()) {
            points *= 2;
        }
    }
}
