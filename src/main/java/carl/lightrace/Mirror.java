package carl.lightrace;

import javafx.geometry.Point2D;

import java.util.List;

/**
 * Base class for every mirror. A mirror is described by a position (its
 * middle), an angle (radians, direction of its surface) and a length.
 */
public abstract class Mirror {
    protected Point2D position;
    protected double angle;
    protected double length;

    public Mirror(Point2D position, double angle, double length) {
        this.position = position;
        this.angle = angle;
        this.length = length;
    }

    public Point2D getPosition() {
        return position;
    }

    public double getAngle() {
        return angle;
    }

    public double getLength() {
        return length;
    }

    /**
     * helper method that allows us to get the surface direction
     * @return the surface direction of the mirror in Point2D
     */
    protected Point2D getSurfaceDirection() {
        return new Point2D(Math.cos(angle), Math.sin(angle));
    }

    /**
     * helper method that gets the start of a mirror
     * @return the start of the mirror in Point2D
     */
    public Point2D getStart() {
        return position.subtract(getSurfaceDirection().multiply(length / 2));
    }

    /**
     * helper method that gets the end of a mirror
     * @return the end of the mirror in Point2D
     */
    public Point2D getEnd() {
        return position.add(getSurfaceDirection().multiply(length / 2));
    }

    /**
     * Points that follow the mirror's real shape, from start to end.
     * Used for drawing, clicking and overlap checks. A straight mirror is
     * just its two ends; a curved mirror returns many points along its arc.
     */
    public List<Point2D> getOutline() {
        return List.of(getStart(), getEnd());
    }

    /**
     * Distance from a point to the mirror's real shape.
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
     */
    public abstract Mirror copy(Point2D newPosition, double newAngle);

    /**
     * helper method that calculates the intersection distance t along a ray.
     * @param origin ray origin point
     * @param direction normalized ray direction vector
     * @return distance t to hit, or Double.POSITIVE_INFINITY if there is no intersection
     */
    public abstract double intersect(Point2D origin, Point2D direction);

    /**
     * Receives the unit vector direction of the light beam and
     * returns the reflected direction in Point2D form.
     * @param direction unit vector of the beam's direction
     * @param hitPoint the point where the beam touched the mirror
     * @return reflected unit vector of the beam's direction
     */
    public abstract Point2D reflect(Point2D direction, Point2D hitPoint);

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