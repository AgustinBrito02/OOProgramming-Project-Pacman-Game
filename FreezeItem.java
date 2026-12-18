package test;

public class FreezeItem extends Item implements Item.Modificable {

    public static final int MAX_TURNS = 6;

    private int turns;

    public FreezeItem() {
        this("Ice", 3);
    }

    public FreezeItem(String name, int turns) {
        this(name, turns, -1, -1);
    }

    public FreezeItem(String name, int turns, int x, int y) {
        super(name, 'F', x, y);
        this.turns = turns;
    }

    public int getTurns() {
        return turns;
    }

    @Override
    protected void apply(GameContext ctx) {
        ctx.freezeEnemies(turns);
    }

    @Override
    public String getDescription() {
        return "freezes enemies for " + turns + " turns";
    }

    //Modificable: +1 turn of freeze while uncollected and under the cap 
    @Override
    public boolean comprobarModificacion() {
        return !isCollected() && turns < MAX_TURNS;
    }

    @Override
    public void modifica() {
        if (comprobarModificacion()) {
            turns++;
        }
    }
}

