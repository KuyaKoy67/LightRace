package carl.lightrace;

/**
 * Numbers that are shared across the game, such as grid sizes and beam speed.
 * Levels 1-9 use a 600x600 grid; Level 10 uses a larger 900x900 grid.
 */
public final class GameConstants {
    public static final double DEFAULT_GRID_SIZE = 600.0;
    public static final double LARGE_GRID_SIZE = 900.0;
    public static final double CANVAS_SIZE = 540.0;
    public static final double GRID_LINE_SPACING = 50.0;
    public static final double BEAM_SPEED = 320.0;
    public static final int MAX_BOUNCES = 50;
    public static final double MIRROR_LENGTH = 100.0;
    public static final double CURVE_RADIUS = 80.0;

    /**
     * Private so nobody can make an object of this class. It only holds constants.
     */
    private GameConstants() {
    }
}