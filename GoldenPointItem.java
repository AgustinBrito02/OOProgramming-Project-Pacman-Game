package test;

public class GoldenPointItem extends PointItem {

    private static final int BONUS_FREEZE_TURNS = 1;

    public GoldenPointItem() {
        this("Cherry", 50);
    }

    public GoldenPointItem(String name, int points) {
        this(name, points,  -1, -1);
    }

    public GoldenPointItem(String name, int points, int x, int y) {
        super(name, points, '$', x, y);
    }

    //Points like a normal point item, plus a short freeze as a bonus 
    @Override
    protected void apply(GameContext ctx) {
        super.apply(ctx);
        ctx.freezeEnemies(BONUS_FREEZE_TURNS);
    }

    @Override
    public String getDescription() {
        return super.getDescription() + " and freezes enemies for " + BONUS_FREEZE_TURNS + " turn";
    }
}
