package carl.lightrace;

import javafx.geometry.Point2D;

import java.util.ArrayList;
import java.util.List;

/**
 * A mirror shaped like a piece of a circle (an arc).
 *
 * position = the middle of the arc (its "apex")
 * angle    = direction of the surface at the apex (like a straight mirror)
 * length   = width of the arc, measured as the straight line between its ends
 * radius   = size of the circle. The sign says which way the arc bulges:
 *            positive = the circle's center is on the normal side
 *            (angle + 90 degrees), negative = the other side.
 *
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

    @Override
    public Mirror copy(Point2D newPosition, double newAngle) {
        return new CurvedMirror(newPosition, newAngle, length, curvatureRadius);
    }

    public double getCurvatureRadius() {
        return curvatureRadius;
    }

    /** Point on the arc, at an angle offset from the apex (radians). */
    private Point2D arcPoint(double offset) {
        double cos = Math.cos(offset);
        double sin = Math.sin(offset);
        Point2D rotated = new Point2D(
                apexDirection.getX() * cos - apexDirection.getY() * sin,
                apexDirection.getX() * sin + apexDirection.getY() * cos);
        return center.add(rotated.multiply(radius));
    }

    @Override
    public Point2D getStart() {
        return arcPoint(-halfSpan);
    }

    @Override
    public Point2D getEnd() {
        return arcPoint(halfSpan);
    }

    @Override
    public List<Point2D> getOutline() {
        List<Point2D> points = new ArrayList<>();
        for (int i = 0; i <= OUTLINE_STEPS; i++) {
            double offset = -halfSpan + (2.0 * halfSpan) * i / OUTLINE_STEPS;
            points.add(arcPoint(offset));
        }
        return points;
    }

    private boolean isOnArc(Point2D point) {
        Point2D fromCenter = point.subtract(center).normalize();
        return fromCenter.dotProduct(apexDirection) >= cosHalfSpan - 1e-9;
    }

    /**
     * Ray-circle intersection, keeping only hits that lie on the arc.
     * Both crossings of the circle are tried, because the near one may miss
     * the arc while the far one hits it.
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
     * Reflects the beam using the surface normal at the exact hit point
     * (the line from the circle's center to the hit point).
     */
    @Override
    public Point2D reflect(Point2D direction, Point2D hitPoint) {
        Point2D normal = hitPoint.subtract(center).normalize();
        double dot = direction.dotProduct(normal);
        return direction.subtract(normal.multiply(2.0 * dot)).normalize();
    }
}