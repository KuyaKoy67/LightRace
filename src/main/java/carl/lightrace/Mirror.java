package carl.lightrace;

import javafx.geometry.Point2D;

import java.util.List;

/**
 * Base class for every mirror. A mirror is described by a position (its
 * middle), an angle (in radians, the direction of its surface) and a length.
 */
public abstract class Mirror {
    protected Point2D position;
    protected double angle;
    protected double length;

    /**
     * Makes a mirror.
     *
     * @param position the middle of the mirror
     * @param angle the direction of the surface, in radians
     * @param length the length of the mirror
     */
    public Mirror(Point2D position, double angle, double length) {
        this.position = position;
        this.angle = angle;
        this.length = length;
    }

    /**
     * Gets the middle of the mirror.
     *
     * @return the position
     */
    public Point2D getPosition() {
        return position;
    }

    /**
     * Gets the direction of the mirror's surface.
     *
     * @return the angle in radians
     */
    public double getAngle() {
        return angle;
    }

    /**
     * Gets the length of the mirror.
     *
     * @return the length
     */
    public double getLength() {
        return length;
    }

    /**
     * Gets the direction the mirror's surface points.
     *
     * @return a unit vector along the mirror
     */
    protected Point2D getSurfaceDirection() {
        return new Point2D(Math.cos(angle), Math.sin(angle));
    }

    /**
     * Gets one end of the mirror.
     *
     * @return the start point
     */
    public Point2D getStart() {
        return position.subtract(getSurfaceDirection().multiply(length / 2));
    }

    /**
     * Gets the other end of the mirror.
     *
     * @return the end point
     */
    public Point2D getEnd() {
        return position.add(getSurfaceDirection().multiply(length / 2));
    }

    /**
     * Gets points that follow the mirror's real shape, from start to end.
     * Used for drawing, clicking and overlap checks. A straight mirror is just
     * its two ends; a curved mirror gives many points along its arc.
     *
     * @return the outline points
     */
    public List<Point2D> getOutline() {
        return List.of(getStart(), getEnd());
    }

    /**
     * Finds how far a point is from the mirror.
     *
     * @param p the point
     * @return the shortest distance to the mirror's shape
     */
    public double distanceTo(Point2D p) {
        List<Point2D> outline = getOutline();
        double best = Double.POSITIVE_INFINITY;
        for (int i = 0; i < outline.size() - 1; i++) {
            best = Math.min(best, distanceToSegment(p, outline.get(i), outline.get(i + 1)));
        }
        return best;
    }

    /**
     * Makes a mirror of the same kind and size, but moved and/or turned.
     * Mirrors never change after they are built, so moving one means copying it.
     *
     * @param newPosition the new middle of the mirror
     * @param newAngle the new angle, in radians
     * @return the new mirror
     */
    public abstract Mirror copy(Point2D newPosition, double newAngle);

    /**
     * Finds where a beam hits the mirror.
     *
     * @param origin where the beam starts
     * @param direction the beam's direction (unit vector)
     * @return the distance to the hit, or infinity if the beam misses
     */
    public abstract double intersect(Point2D origin, Point2D direction);

    /**
     * Bounces a beam off the mirror.
     *
     * @param direction the beam's direction before the hit (unit vector)
     * @param hitPoint where the beam touched the mirror
     * @return the beam's direction after the bounce (unit vector)
     */
    public abstract Point2D reflect(Point2D direction, Point2D hitPoint);

    /**
     * Finds how far a point is from a straight line piece.
     *
     * @param p the point
     * @param a the start of the piece
     * @param b the end of the piece
     * @return the shortest distance
     */
    protected static double distanceToSegment(Point2D p, Point2D a, Point2D b) {
        Point2D ab = b.subtract(a);
        double lenSq = ab.dotProduct(ab);
        if (lenSq == 0.0) {
            return p.distance(a);
        }
        double t = Math.max(0.0, Math.min(1.0, p.subtract(a).dotProduct(ab) / lenSq));
        return p.distance(a.add(ab.multiply(t)));
    }
}