package carl.lightrace;

/**
 * Numbers shared by the whole game, kept in one place.
 *
 * The game world is a 600 x 600 grid. It is drawn on a smaller canvas, so
 * every world coordinate is multiplied by SCALE before it reaches the screen.
 */
public final class GameConstants {
    public static final double GRID_SIZE = 600.0;
    public static final double CANVAS_SIZE = 350.0;
    public static final double SCALE = CANVAS_SIZE / GRID_SIZE;
    public static final double GRID_LINE_SPACING = 50.0;
    public static final double BEAM_SPEED = 300.0;
    public static final int MAX_BOUNCES = 50;
    public static final double MIRROR_LENGTH = 100.0;
    public static final double CURVE_RADIUS = 80.0;

    private GameConstants() {
    }
}
