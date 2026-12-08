package carl.lightrace;

import javafx.geometry.Point2D;
import lombok.Getter;

/**
 * A solid wall (rectangle) that stops the laser beam.
 * Getters are made by Lombok's @Getter.
 */
@Getter
public class Obstacle {
    private final Point2D position; // center of the wall
    private final double width;
    private final double height;
    private static final double tolerance = 0.000001;

    /**
     * Makes a wall.
     * @param position the center of the wall
     * @param width the width of the wall
     * @param height the height of the wall
     */
    public Obstacle(Point2D position, double width, double height) {
        this.position = position;
        this.width = width;
        this.height = height;
    }

    /**
     * Finds where a beam hits the wall.
     * @param origin where the beam starts
     * @param direction the beam's direction (unit vector)
     * @return the distance to the hit, 0 if the beam starts inside the wall,
     *         or infinity if the beam misses
     */
    public double intersect(Point2D origin, Point2D direction) {
        double left   = position.getX() - width / 2.0;
        double right  = position.getX() + width / 2.0;
        double top    = position.getY() - height / 2.0;
        double bottom = position.getY() + height / 2.0;

        double entryDistance = Double.NEGATIVE_INFINITY;
        double exitDistance  = Double.POSITIVE_INFINITY;

        if (Math.abs(direction.getX()) < tolerance) {
            if (origin.getX() < left || origin.getX() > right) {
                return Double.POSITIVE_INFINITY;
            }
        } else {
            double distToLeft  = (left  - origin.getX()) / direction.getX();
            double distToRight = (right - origin.getX()) / direction.getX();
            entryDistance = Math.max(entryDistance, Math.min(distToLeft, distToRight));
            exitDistance  = Math.min(exitDistance,  Math.max(distToLeft, distToRight));
        }

        if (Math.abs(direction.getY()) < tolerance) {
            if (origin.getY() < top || origin.getY() > bottom) {
                return Double.POSITIVE_INFINITY;
            }
        } else {
            double distToTop    = (top    - origin.getY()) / direction.getY();
            double distToBottom = (bottom - origin.getY()) / direction.getY();
            entryDistance = Math.max(entryDistance, Math.min(distToTop, distToBottom));
            exitDistance  = Math.min(exitDistance,  Math.max(distToTop, distToBottom));
        }

        if (exitDistance < 0 || entryDistance > exitDistance) {
            return Double.POSITIVE_INFINITY;
        }

        if (entryDistance > tolerance) {
            return entryDistance;
        }
        return exitDistance > tolerance ? 0.0 : Double.POSITIVE_INFINITY;
    }
}