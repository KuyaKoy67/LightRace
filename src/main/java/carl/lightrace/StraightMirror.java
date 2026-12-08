/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package carl.lightrace;

import javafx.geometry.Point2D;
/**
 * A flat mirror. Light bounces off it like a ball off a wall.
 *
 * @author carln
 */
public class StraightMirror extends Mirror {

    /**
     * Makes a straight mirror.
     *
     * @param position the middle of the mirror
     * @param angle the direction of the surface, in radians
     * @param length the length of the mirror
     */
    public StraightMirror(Point2D position, double angle, double length) {
        super(position, angle, length);
    }

    /**
     * Makes a new straight mirror with the same length, but at a new position and angle.
     *
     * @param newPosition the new middle of the mirror
     * @param newAngle the new angle, in radians
     * @return the new mirror
     */
    @Override
    public Mirror copy(Point2D newPosition, double newAngle) {
        return new StraightMirror(newPosition, newAngle, length);
    }

    /**
     * Finds where a beam hits the mirror.
     *
     * @param origin where the beam starts
     * @param direction the beam's direction (unit vector)
     * @return the distance to the hit, or infinity if the beam misses
     */
    @Override
    public double intersect(Point2D origin, Point2D direction) {
        Point2D a = getStart();
        Point2D e = getEnd().subtract(a);
        Point2D w = a.subtract(origin);

        double denominator = cross(direction, e);
        if (Math.abs(denominator) < 1e-9) {
            return Double.POSITIVE_INFINITY;
        }

        double t = cross(w, e) / denominator;
        double s = cross(w, direction) / denominator;

        if (t < 1e-9 || s < 0 || s > 1) {
            return Double.POSITIVE_INFINITY;
        }
        return t;
    }

    /**
     * Crosses two vectors. Used to find where a beam meets the mirror.
     *
     * @param a the first vector
     * @param b the second vector
     * @return the cross product value
     */
    private double cross(Point2D a, Point2D b) {
        return a.getX() * b.getY() - a.getY() * b.getX();
    }

    /**
     * Gets the direction that sticks straight out from the mirror's surface.
     *
     * @return the unit normal vector
     */
    private Point2D getNormal() {
        double normalAngle = angle + Math.PI / 2;
        return new Point2D(Math.cos(normalAngle), Math.sin(normalAngle));
    }

    /**
     * Bounces a beam off the mirror using r = d - 2(d . n)n.
     *
     * @param direction the beam's direction before the hit (unit vector)
     * @param hitPoint where the beam touched the mirror
     * @return the beam's direction after the bounce (unit vector)
     */
    @Override
    public Point2D reflect(Point2D direction, Point2D hitPoint) {
        Point2D normal = getNormal();
        double dot = direction.dotProduct(normal);
        Point2D scaledNormal = normal.multiply(2 * dot);
        return direction.subtract(scaledNormal);
    }
}