package carl.lightrace;

import javafx.geometry.Point2D;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MediumAndObstacleTest {

    private static final double EPS = 1e-6;

    @Test
    void elementBlockNormalsAndNormalIncidence() {
        ElementBlock glass = new ElementBlock(new Point2D(200, 200), 100, 200, 1.50, "Glass");

        assertEquals(new Point2D(-1, 0), glass.getNormalAt(new Point2D(150, 200)));
        assertEquals(new Point2D(1, 0), glass.getNormalAt(new Point2D(250, 200)));
        assertEquals(new Point2D(0, -1), glass.getNormalAt(new Point2D(200, 100)));
        assertEquals(new Point2D(0, 1), glass.getNormalAt(new Point2D(200, 300)));

        // 0-degree incidence passes straight through without bending
        double t = glass.intersect(new Point2D(50, 200), new Point2D(1, 0));
        assertEquals(100.0, t, EPS);
        Point2D refracted = glass.refract(new Point2D(1, 0), new Point2D(150, 200));
        assertEquals(1.0, refracted.getX(), EPS);
        assertEquals(0.0, refracted.getY(), EPS);
    }

    @Test
    void elementBlockSnellsLawEntryAndExitPreservesAngle() {
        ElementBlock glass = new ElementBlock(new Point2D(200, 200), 100, 200, 1.50, "Glass");
        double theta1 = Math.toRadians(30.0);
        Point2D incident = new Point2D(Math.cos(theta1), Math.sin(theta1));
        Point2D entryHit = new Point2D(150, 200);

        // Air (1.0) -> Glass (1.50): sin(theta2) = sin(30°) / 1.50 = 1/3
        Point2D insideDir = glass.refract(incident, entryHit);
        assertEquals(1.0 / 3.0, insideDir.getY(), EPS);
        assertEquals(Math.sqrt(8.0 / 9.0), insideDir.getX(), EPS);

        // Glass (1.50) -> Air (1.0) on right face restores original angle
        double exitT = glass.intersect(entryHit, insideDir);
        Point2D exitHit = entryHit.add(insideDir.multiply(exitT));
        assertEquals(250.0, exitHit.getX(), EPS);

        Point2D exitDir = glass.refract(insideDir, exitHit);
        assertEquals(incident.getX(), exitDir.getX(), EPS);
        assertEquals(incident.getY(), exitDir.getY(), EPS);
    }

    @Test
    void elementBlockTotalInternalReflectionAboveCriticalAngle() {
        ElementBlock glass = new ElementBlock(new Point2D(200, 200), 100, 400, 1.50, "Glass");
        // 60° > critical angle (~41.81°) for n = 1.50 -> 1.0
        double steep = Math.toRadians(60.0);
        Point2D insideOrigin = new Point2D(200, 200);
        Point2D insideDir = new Point2D(Math.cos(steep), Math.sin(steep));

        double exitT = glass.intersect(insideOrigin, insideDir);
        Point2D rightWallHit = insideOrigin.add(insideDir.multiply(exitT));
        assertEquals(250.0, rightWallHit.getX(), EPS);

        Point2D reflected = glass.refract(insideDir, rightWallHit);
        assertEquals(-insideDir.getX(), reflected.getX(), EPS);
        assertEquals(insideDir.getY(), reflected.getY(), EPS);
    }

    @Test
    void obstacleIntersectionOutsideInsideParallelAndMiss() {
        Obstacle wall = new Obstacle(new Point2D(300, 200), 40, 100);

        // Hits left face at x = 280
        assertEquals(180.0, wall.intersect(new Point2D(100, 200), new Point2D(1, 0)), EPS);
        // Starts inside wall -> returns 0.0
        assertEquals(0.0, wall.intersect(new Point2D(300, 200), new Point2D(1, 0)), EPS);
        // Parallel inside X-slab moving downward -> hits top face at y = 150
        assertEquals(100.0, wall.intersect(new Point2D(300, 50), new Point2D(0, 1)), EPS);
        // Misses completely
        assertEquals(Double.POSITIVE_INFINITY, wall.intersect(new Point2D(100, 100), new Point2D(1, 0)));
    }
}