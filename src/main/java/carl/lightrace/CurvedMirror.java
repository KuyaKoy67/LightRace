package carl.lightrace;

import javafx.geometry.Point2D;

import java.util.ArrayList;
import java.util.List;

/**
 * A mirror shaped like a piece of a circle (an arc).
 * position = the middle of the arc (its "apex")
 * angle    = direction of the surface at the apex (like a straight mirror)
 * length   = width of the arc, measured as the straight line between its ends
 * radius   = size of the circle. The sign says which way the arc bulges:
 *            positive = the circle's center is on the normal side
 *            (angle + 90 degrees), negative = the other side.
 * Light bounces off both faces. Whether the mirror acts as convex (spreads
 * light) or concave (focuses light) depends on which face the beam hits.
 */
public class CurvedMirror extends Mirror {
    private static final int OUTLINE_STEPS = 24;
    private static final double MIN_T = 1e-7;

    private final double curvatureRadius;
    private final double radius;            // always positive
    private final Point2D center;           // center of the circle
    private final Point2D apexDirection;    // unit vector from center to the apex
    private final double halfSpan;          // half the arc's angle, in radians
    private final double cosHalfSpan;

    /**
     * Makes a curved mirror.
     * @param position the middle of the arc
     * @param angle the direction of the surface at the middle, in radians
     * @param length the straight-line width of the arc
     * @param curvatureRadius the size of the circle; the sign sets which way it bulges
     */
    public CurvedMirror(Point2D position, double angle, double length, double curvatureRadius) {
        super(position, angle, length);
        this.curvatureRadius = curvatureRadius;
        this.radius = Math.abs(curvatureRadius);

        Point2D normal = new Point2D(Math.cos(angle + Math.PI / 2), Math.sin(angle + Math.PI / 2));
        double side = Math.signum(curvatureRadius) == 0 ? 1.0 : Math.signum(curvatureRadius);
        this.center = position.add(normal.multiply(radius * side));
        this.apexDirection = normal.multiply(-side);

        // The arc can never be wider than the whole circle's diameter.
        double ratio = Math.min(1.0, length / (2.0 * radius));
        this.halfSpan = Math.asin(ratio);
        this.cosHalfSpan = Math.cos(halfSpan);
    }

    /**
     * Makes a new curved mirror with the same size and curve, but at a new
     * position and angle.
     * @param newPosition the new middle of the arc
     * @param newAngle the new angle, in radians
     * @return the new mirror
     */
    @Override
    public Mirror copy(Point2D newPosition, double newAngle) {
        return new CurvedMirror(newPosition, newAngle, length, curvatureRadius);
    }

    /**
     * Gets the circle radius, including its sign.
     * @return the curvature radius
     */
    public double getCurvatureRadius() {
        return curvatureRadius;
    }

    /**
     * Finds a point on the arc.
     * @param offset how far to turn away from the middle of the arc, in radians
     * @return the point on the arc
     */
    private Point2D arcPoint(double offset) {
        double cos = Math.cos(offset);
        double sin = Math.sin(offset);
        Point2D rotated = new Point2D(
                apexDirection.getX() * cos - apexDirection.getY() * sin,
                apexDirection.getX() * sin + apexDirection.getY() * cos);
        return center.add(rotated.multiply(radius));
    }

    /**
     * Gets one end of the arc.
     * @return the start point of the arc
     */
    @Override
    public Point2D getStart() {
        return arcPoint(-halfSpan);
    }

    /**
     * Gets the other end of the arc.
     * @return the end point of the arc
     */
    @Override
    public Point2D getEnd() {
        return arcPoint(halfSpan);
    }

    /**
     * Gets many points along the arc, so it can be drawn and checked as a curve.
     * @return the points along the arc, from start to end
     */
    @Override
    public List<Point2D> getOutline() {
        List<Point2D> points = new ArrayList<>();
        for (int i = 0; i <= OUTLINE_STEPS; i++) {
            double offset = -halfSpan + (2.0 * halfSpan) * i / OUTLINE_STEPS;
            points.add(arcPoint(offset));
        }
        return points;
    }

    /**
     * Checks if a point on the circle is part of the arc (and not the rest of the circle).
     * @param point a point on the circle
     * @return true if the point is on the arc
     */
    private boolean isOnArc(Point2D point) {
        Point2D fromCenter = point.subtract(center).normalize();
        return fromCenter.dotProduct(apexDirection) >= cosHalfSpan - 1e-9;
    }

    /**
     * Finds where a beam hits the arc. Both crossings of the circle are tried,
     * because the near one may miss the arc while the far one hits it.
     * @param origin where the beam starts
     * @param direction the beam's direction (unit vector)
     * @return the distance to the hit, or infinity if the beam misses
     */
    @Override
    public double intersect(Point2D origin, Point2D direction) {
        Point2D toOrigin = origin.subtract(center);

        double b = 2.0 * direction.dotProduct(toOrigin);
        double c = toOrigin.dotProduct(toOrigin) - radius * radius;

        double discriminant = b * b - 4.0 * c;
        if (discriminant < 0) {
            return Double.POSITIVE_INFINITY;
        }

        double sqrt = Math.sqrt(discriminant);
        double near = (-b - sqrt) / 2.0;
        double far = (-b + sqrt) / 2.0;

        for (double t : new double[]{near, far}) {
            if (t > MIN_T && isOnArc(origin.add(direction.multiply(t)))) {
                return t;
            }
        }
        return Double.POSITIVE_INFINITY;
    }

    /**
     * Bounces a beam off the arc, using the angle of the surface at the exact
     * spot that was hit.
     * @param direction the beam's direction before the hit (unit vector)
     * @param hitPoint where the beam hit the arc
     * @return the beam's direction after the bounce (unit vector)
     */
    @Override
    public Point2D reflect(Point2D direction, Point2D hitPoint) {
        Point2D normal = hitPoint.subtract(center).normalize();
        double dot = direction.dotProduct(normal);
        return direction.subtract(normal.multiply(2.0 * dot)).normalize();
    }
}