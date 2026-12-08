package carl.lightrace;

import javafx.geometry.Point2D;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

/**
 * Works out the path the laser beam takes through the level.
 * It follows the beam until it hits a wall, leaves the grid, or has bounced too many times.
 */
public class PhysicsEngine {

    @Getter
    private boolean bounceCapReached;

    /** True when the last simulation ended because the beam hit a wall. */
    @Getter
    private boolean wallHit;

    /**
     * Calculates the beam's path on a standard 600 x 600 grid.
     * @param start where the beam starts
     * @param direction the beam's starting direction
     * @param mirrors the mirrors in play
     * @param blocks the water and glass blocks
     * @param obstacles the walls
     * @return the points where the beam starts, bends, bounces or ends
     */
    public List<Point2D> simulate(Point2D start, Point2D direction, List<Mirror> mirrors,
                                  List<ElementBlock> blocks, List<Obstacle> obstacles) {
        return simulate(start, direction, mirrors, blocks, obstacles,
                GameConstants.DEFAULT_GRID_SIZE, GameConstants.DEFAULT_GRID_SIZE);
    }

    /**
     * Calculates the beam's path on a grid of any size. Each time the beam
     * hits a mirror it bounces, and each time it hits a block it bends. The
     * path ends at a wall, when the beam leaves the grid, or after the
     * maximum number of bounces.
     * @param start where the beam starts
     * @param direction the beam's starting direction
     * @param mirrors the mirrors in play
     * @param blocks the water and glass blocks
     * @param obstacles the walls
     * @param gridWidth the width of the grid
     * @param gridHeight the height of the grid
     * @return the points where the beam starts, bends, bounces or ends
     */
    public List<Point2D> simulate(Point2D start, Point2D direction, List<Mirror> mirrors,
                                  List<ElementBlock> blocks, List<Obstacle> obstacles,
                                  double gridWidth, double gridHeight) {
        bounceCapReached = false;
        wallHit = false;
        List<Point2D> path = new ArrayList<>();
        path.add(start);

        Point2D origin = start;
        Point2D dir = direction.normalize();
        double maxEscapeDistance = Math.hypot(gridWidth, gridHeight) + 50.0;

        for (int i = 0; i < GameConstants.MAX_BOUNCES; i++) {
            double closestT = Double.POSITIVE_INFINITY;
            Mirror closestMirror = null;
            ElementBlock closestBlock = null;

            if (mirrors != null) {
                for (Mirror mirror : mirrors) {
                    double t = mirror.intersect(origin, dir);
                    if (t < closestT) {
                        closestT = t;
                        closestMirror = mirror;
                        closestBlock = null;
                    }
                }
            }

            if (blocks != null) {
                for (ElementBlock block : blocks) {
                    double t = block.intersect(origin, dir);
                    if (t < closestT) {
                        closestT = t;
                        closestBlock = block;
                        closestMirror = null;
                    }
                }
            }

            double wallT = Double.POSITIVE_INFINITY;
            if (obstacles != null) {
                for (Obstacle wall : obstacles) {
                    wallT = Math.min(wallT, wall.intersect(origin, dir));
                }
            }

            if (wallT < closestT) {
                path.add(origin.add(dir.multiply(wallT)));
                wallHit = true;
                return path;
            }

            if (closestMirror == null && closestBlock == null) {
                path.add(origin.add(dir.multiply(maxEscapeDistance)));
                return path;
            }

            Point2D hit = origin.add(dir.multiply(closestT));
            path.add(hit);

            if (closestMirror != null) {
                dir = closestMirror.reflect(dir, hit);
            } else {
                dir = closestBlock.refract(dir, hit);
            }

            origin = hit;
        }

        bounceCapReached = true;
        return path;
    }
}