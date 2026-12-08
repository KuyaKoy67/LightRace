package carl.lightrace;

import javafx.geometry.Point2D;

import java.util.ArrayList;
import java.util.List;

/**
 * Checks if the player is allowed to place a mirror where they want to.
 * Each check gives back an error message, or null if everything is fine.
 */
public class PlacementValidator {
    private static final double MIN_GAP = 2.0;
    private static final double SOURCE_CLEARANCE = 15.0;

    /**
     * Checks if the player still has a mirror of this kind in the toolbox.
     * @param level the current level
     * @param toolName the internal name of the tool
     * @param alreadyPlaced how many of this tool are already placed
     * @return an error message, or null if the tool is available
     */
    public static String validateToolAvailable(Level level, String toolName, int alreadyPlaced) {
        Integer available = level.getAvailableTools().get(toolName);
        if (available == null || alreadyPlaced >= available) {
            return "No more " + toolName + " pieces left in the toolbox.";
        }
        return null;
    }

    /**
     * Checks if a mirror is in a good spot. It must be inside the grid and must
     * not cover the laser or the goal. It also must not touch other mirrors,
     * blocks or walls.
     * @param candidate the mirror to check
     * @param level the current level
     * @param placedMirrors the mirrors the player already placed
     * @return an error message, or null if the spot is fine
     */
    public static String validateMirror(Mirror candidate, Level level, List<Mirror> placedMirrors) {
        List<Point2D> outline = candidate.getOutline();

        for (Point2D p : outline) {
            if (!inGrid(p, level)) {
                return "The mirror must stay inside the grid.";
            }
        }

        Point2D source = new Point2D(level.getSourceX(), level.getSourceY());
        Point2D goal = new Point2D(level.getGoalX(), level.getGoalY());
        if (candidate.distanceTo(source) < SOURCE_CLEARANCE) {
            return "The mirror cannot cover the laser source.";
        }
        if (candidate.distanceTo(goal) < level.getGoalRad()) {
            return "The mirror cannot cover the goal.";
        }

        List<Mirror> allMirrors = new ArrayList<>(level.getInitialMirrors());
        allMirrors.addAll(placedMirrors);
        for (Mirror other : allMirrors) {
            if (outlineDistance(outline, other.getOutline()) < MIN_GAP) {
                return "The mirror cannot touch another mirror.";
            }
        }

        for (ElementBlock block : level.getInitialBlocks()) {
            if (outlineTouchesRect(outline, rect(block))) {
                return "The mirror overlaps a water/glass block.";
            }
        }

        for (Obstacle wall : level.getInitialObstacles()) {
            if (outlineTouchesRect(outline, rect(wall))) {
                return "The mirror cannot overlap the obstacle.";
            }
        }
        return null;
    }

    /**
     * Checks if the beam was stopped for bouncing too many times (which usually
     * means it is stuck in a loop).
     * @param engine the physics engine that ran the last simulation
     * @return an error message, or null if the limit was not reached
     */
    public static String validateBounces(PhysicsEngine engine) {
        if (engine.isBounceCapReached()) {
            return "The beam was stopped after " + GameConstants.MAX_BOUNCES
                    + " bounces. Check for a loop between mirrors.";
        }
        return null;
    }

    /**
     * Checks if a point is inside the level's grid.
     * @param p the point
     * @param level the current level
     * @return true if the point is inside
     */
    private static boolean inGrid(Point2D p, Level level) {
        return p.getX() >= 0 && p.getX() <= level.getGridWidth()
                && p.getY() >= 0 && p.getY() <= level.getGridHeight();
    }

    /**
     * Gets the edges of a block.
     * @param b the block
     * @return {left, top, right, bottom}
     */
    private static double[] rect(ElementBlock b) {
        return rect(b.getPosition(), b.getWidth(), b.getHeight());
    }

    /**
     * Gets the edges of a wall.
     * @param o the wall
     * @return {left, top, right, bottom}
     */
    private static double[] rect(Obstacle o) {
        return rect(o.getPosition(), o.getWidth(), o.getHeight());
    }

    /**
     * Gets the edges of a rectangle from its center and size.
     * @param center the center of the rectangle
     * @param width the width
     * @param height the height
     * @return {left, top, right, bottom}
     */
    private static double[] rect(Point2D center, double width, double height) {
        return new double[]{
                center.getX() - width / 2.0, center.getY() - height / 2.0,
                center.getX() + width / 2.0, center.getY() + height / 2.0};
    }

    /**
     * Checks if a point is inside a rectangle.
     * @param p the point
     * @param r the rectangle as {left, top, right, bottom}
     * @return true if the point is inside
     */
    private static boolean insideRect(Point2D p, double[] r) {
        return p.getX() >= r[0] && p.getX() <= r[2] && p.getY() >= r[1] && p.getY() <= r[3];
    }

    /**
     * Checks if any part of a mirror's outline touches a rectangle.
     * @param outline the points of the mirror's outline
     * @param r the rectangle as {left, top, right, bottom}
     * @return true if they touch
     */
    private static boolean outlineTouchesRect(List<Point2D> outline, double[] r) {
        for (int i = 0; i < outline.size() - 1; i++) {
            if (segmentTouchesRect(outline.get(i), outline.get(i + 1), r)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks if a straight line piece touches a rectangle.
     * @param a the start of the piece
     * @param b the end of the piece
     * @param r the rectangle as {left, top, right, bottom}
     * @return true if the piece is inside or crosses an edge
     */
    private static boolean segmentTouchesRect(Point2D a, Point2D b, double[] r) {
        if (insideRect(a, r) || insideRect(b, r)) {
            return true;
        }
        Point2D topLeft = new Point2D(r[0], r[1]);
        Point2D topRight = new Point2D(r[2], r[1]);
        Point2D bottomRight = new Point2D(r[2], r[3]);
        Point2D bottomLeft = new Point2D(r[0], r[3]);
        return crosses(a, b, topLeft, topRight) || crosses(a, b, topRight, bottomRight)
                || crosses(a, b, bottomRight, bottomLeft) || crosses(a, b, bottomLeft, topLeft);
    }

    /**
     * Finds the shortest distance between two outlines.
     * @param first the points of the first outline
     * @param second the points of the second outline
     * @return the smallest distance (0 if they cross)
     */
    private static double outlineDistance(List<Point2D> first, List<Point2D> second) {
        double best = Double.POSITIVE_INFINITY;
        for (int i = 0; i < first.size() - 1; i++) {
            for (int j = 0; j < second.size() - 1; j++) {
                best = Math.min(best, segmentDistance(first.get(i), first.get(i + 1),
                        second.get(j), second.get(j + 1)));
            }
        }
        return best;
    }

    /**
     * Finds how far a point is from a straight line piece.
     * @param p the point
     * @param a the start of the piece
     * @param b the end of the piece
     * @return the shortest distance
     */
    private static double pointSegmentDistance(Point2D p, Point2D a, Point2D b) {
        Point2D ab = b.subtract(a);
        double lenSq = ab.dotProduct(ab);
        if (lenSq == 0.0) {
            return p.distance(a);
        }
        double t = Math.max(0.0, Math.min(1.0, p.subtract(a).dotProduct(ab) / lenSq));
        return p.distance(a.add(ab.multiply(t)));
    }

    /**
     * Finds the shortest distance between two straight line pieces.
     * @param a the start of the first piece
     * @param b the end of the first piece
     * @param c the start of the second piece
     * @param d the end of the second piece
     * @return the smallest distance (0 if they cross)
     */
    private static double segmentDistance(Point2D a, Point2D b, Point2D c, Point2D d) {
        if (crosses(a, b, c, d)) {
            return 0.0;
        }
        double d1 = Math.min(pointSegmentDistance(a, c, d), pointSegmentDistance(b, c, d));
        double d2 = Math.min(pointSegmentDistance(c, a, b), pointSegmentDistance(d, a, b));
        return Math.min(d1, d2);
    }

    /**
     * Tells which side of the line (o to a) the point b is on.
     * A positive and a negative result mean opposite sides.
     * @param o the start of the line
     * @param a the end of the line
     * @param b the point to test
     * @return the cross product value
     */
    private static double cross(Point2D o, Point2D a, Point2D b) {
        return (a.getX() - o.getX()) * (b.getY() - o.getY())
                - (a.getY() - o.getY()) * (b.getX() - o.getX());
    }

    /**
     * Checks if two straight line pieces cross each other.
     * @param p1 the start of the first piece
     * @param p2 the end of the first piece
     * @param p3 the start of the second piece
     * @param p4 the end of the second piece
     * @return true if they cross
     */
    private static boolean crosses(Point2D p1, Point2D p2, Point2D p3, Point2D p4) {
        double d1 = cross(p3, p4, p1);
        double d2 = cross(p3, p4, p2);
        double d3 = cross(p1, p2, p3);
        double d4 = cross(p1, p2, p4);
        return ((d1 > 0 && d2 < 0) || (d1 < 0 && d2 > 0))
                && ((d3 > 0 && d4 < 0) || (d3 < 0 && d4 > 0));
    }
}