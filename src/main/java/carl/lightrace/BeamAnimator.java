package carl.lightrace;

import javafx.animation.AnimationTimer;
import javafx.geometry.Point2D;

import java.util.ArrayList;
import java.util.List;

/**
 * Plays the laser beam on screen, one frame at a time.
 * The beam moves along a path that was already calculated, and it moves
 * slower inside water and glass. It stops when it reaches the goal,
 * reaches the end of the path, or leaves the grid.
 */
public class BeamAnimator {

    private static final double MAX_FRAME_SECONDS = 0.033;

    /**
     * Lets another class find out what the animation is doing.
     */
    public interface Listener {

        /**
         * Called every frame while the beam is moving.
         * @param drawn the points of the beam that should be drawn so far
         * @param elapsed seconds that have passed since the beam started
         */
        void onFrame(List<Point2D> drawn, double elapsed);

        /**
         * Called once when the beam stops.
         * @param goalReached true if the beam touched the goal
         * @param elapsed seconds the beam travelled in total
         */
        void onFinished(boolean goalReached, double elapsed);
    }

    private final List<Point2D> path;
    private final double[] segmentLength;
    private final double[] segmentIndex;

    private final Point2D goal;
    private final double goalRadius;
    private final double gridWidth;
    private final double gridHeight;
    private final double speedMultiplier;
    private final Listener listener;
    private final AnimationTimer timer;

    private long lastNanos = 0;
    private double elapsed = 0;
    private int segment = 0;
    private double segmentDistance = 0;

    /**
     * Makes an animator for a standard 600 x 600 grid at normal speed.
     * @param path the points the beam travels through
     * @param blocks the water and glass blocks (they slow the beam down)
     * @param goal the center of the goal
     * @param goalRadius the size of the goal
     * @param listener who to tell about frames and the finish
     */
    public BeamAnimator(List<Point2D> path, List<ElementBlock> blocks,
                        Point2D goal, double goalRadius, Listener listener) {
        this(path, blocks, goal, goalRadius,
                GameConstants.DEFAULT_GRID_SIZE, GameConstants.DEFAULT_GRID_SIZE, 1.0, listener);
    }

    /**
     * Makes an animator with a custom grid size and speed.
     * @param path the points the beam travels through
     * @param blocks the water and glass blocks (they slow the beam down)
     * @param goal the center of the goal
     * @param goalRadius the size of the goal
     * @param gridWidth the width of the grid
     * @param gridHeight the height of the grid
     * @param speedMultiplier makes the beam faster (above 1) or slower (below 1)
     * @param listener who to tell about frames and the finish
     */
    public BeamAnimator(List<Point2D> path, List<ElementBlock> blocks,
                        Point2D goal, double goalRadius,
                        double gridWidth, double gridHeight, double speedMultiplier,
                        Listener listener) {
        this.path = path;
        this.goal = goal;
        this.goalRadius = goalRadius;
        this.gridWidth = gridWidth;
        this.gridHeight = gridHeight;
        this.speedMultiplier = speedMultiplier;
        this.listener = listener;

        int count = path.size() - 1;
        segmentLength = new double[count];
        segmentIndex = new double[count];
        for (int i = 0; i < count; i++) {
            Point2D a = path.get(i);
            Point2D b = path.get(i + 1);
            segmentLength[i] = a.distance(b);
            segmentIndex[i] = mediumIndexAt(a.midpoint(b), blocks);
        }

        timer = new AnimationTimer() {
            /**
             * Runs on every screen refresh. Works out how much time passed and
             * moves the beam forward by that amount.
             * @param now the current time in nanoseconds
             */
            @Override
            public void handle(long now) {
                if (lastNanos == 0) {
                    lastNanos = now;
                    return;
                }
                double dt = Math.min((now - lastNanos) / 1e9, MAX_FRAME_SECONDS);
                lastNanos = now;
                step(dt);
            }
        };
    }

    /**
     * Starts the animation. The first frame shows only the beam's starting point.
     */
    public void start() {
        List<Point2D> first = new ArrayList<>();
        first.add(path.get(0));
        listener.onFrame(first, 0);
        timer.start();
    }

    /**
     * Stops the animation.
     */
    public void stop() {
        timer.stop();
    }

    /**
     * Finds what the beam is travelling through at a point.
     * @param p the point to check
     * @param blocks the water and glass blocks
     * @return the refractive index of the block at that point, or 1.0 for air
     */
    private double mediumIndexAt(Point2D p, List<ElementBlock> blocks) {
        for (ElementBlock b : blocks) {
            double halfW = b.getWidth() / 2.0;
            double halfH = b.getHeight() / 2.0;
            if (Math.abs(p.getX() - b.getPosition().getX()) < halfW
                    && Math.abs(p.getY() - b.getPosition().getY()) < halfH) {
                return b.getRefractiveIndex();
            }
        }
        return 1.0;
    }

    /**
     * Moves the beam forward by a small amount of time, then reports the new
     * frame. Also checks if the beam hit the goal or is finished.
     * @param dt the amount of time to move forward, in seconds
     */
    private void step(double dt) {
        Point2D prevHead = currentHead();
        double remaining = dt;

        while (remaining > 1e-12 && segment < segmentLength.length) {
            double speed = (GameConstants.BEAM_SPEED * speedMultiplier) / segmentIndex[segment];
            double distanceLeft = segmentLength[segment] - segmentDistance;
            double reach = speed * remaining;

            if (reach < distanceLeft) {
                segmentDistance += reach;
                elapsed += remaining;
                remaining = 0;
            } else {
                double timeUsed = distanceLeft / speed;
                elapsed += timeUsed;
                remaining -= timeUsed;
                segment++;
                segmentDistance = 0;
            }
        }

        Point2D head = currentHead();
        listener.onFrame(drawnPoints(head), elapsed);

        if (segmentHitsCircle(prevHead, head, goal, goalRadius)) {
            finish(true);
        } else if (segment >= segmentLength.length || isOutsideGrid(head)) {
            finish(false);
        }
    }

    /**
     * Checks if a straight piece of the beam touches a circle.
     * @param a the start of the piece
     * @param b the end of the piece
     * @param center the center of the circle
     * @param radius the radius of the circle
     * @return true if the piece touches or enters the circle
     */
    private boolean segmentHitsCircle(Point2D a, Point2D b, Point2D center, double radius) {
        Point2D ab = b.subtract(a);
        double lenSq = ab.dotProduct(ab);
        if (lenSq == 0.0) {
            return a.distance(center) <= radius;
        }
        double t = Math.max(0.0, Math.min(1.0, center.subtract(a).dotProduct(ab) / lenSq));
        return a.add(ab.multiply(t)).distance(center) <= radius;
    }

    /**
     * Gets the position of the front of the beam right now.
     * @return the current position of the beam's tip
     */
    private Point2D currentHead() {
        if (segment >= segmentLength.length) {
            return path.get(path.size() - 1);
        }
        Point2D a = path.get(segment);
        Point2D b = path.get(segment + 1);
        double t = segmentLength[segment] == 0 ? 0 : segmentDistance / segmentLength[segment];
        return a.add(b.subtract(a).multiply(t));
    }

    /**
     * Builds the list of points to draw: every corner the beam already passed,
     * plus its current tip.
     * @param head the current position of the beam's tip
     * @return the points to draw
     */
    private List<Point2D> drawnPoints(Point2D head) {
        List<Point2D> drawn = new ArrayList<>();
        int lastFull = Math.min(segment, path.size() - 1);
        for (int i = 0; i <= lastFull; i++) {
            drawn.add(path.get(i));
        }
        drawn.add(head);
        return drawn;
    }

    /**
     * Checks if a point is outside the grid.
     * @param p the point to check
     * @return true if the point is outside
     */
    private boolean isOutsideGrid(Point2D p) {
        return p.getX() < 0 || p.getY() < 0 || p.getX() > gridWidth || p.getY() > gridHeight;
    }

    /**
     * Stops the animation and tells the listener it is finished.
     * @param goalReached true if the beam touched the goal
     */
    private void finish(boolean goalReached) {
        timer.stop();
        listener.onFinished(goalReached, elapsed);
    }
}