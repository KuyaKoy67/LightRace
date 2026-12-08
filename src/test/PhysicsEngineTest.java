package carl.lightrace;

import javafx.geometry.Point2D;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PhysicsEngineTest {

    private static final double EPS = 1e-5;

    @Test
    void unobstructedBeamEscapesGridCleanly() {
        PhysicsEngine engine = new PhysicsEngine();
        List<Point2D> path = engine.simulate(
                new Point2D(50, 200),
                new Point2D(5, 0), // unnormalized direction
                List.of(), List.of(), List.of()
        );

        assertEquals(2, path.size());
        assertEquals(new Point2D(50, 200), path.get(0));
        assertTrue(path.get(1).getX() > GameConstants.DEFAULT_GRID_SIZE);
        assertEquals(200.0, path.get(1).getY(), EPS);
        assertFalse(engine.isWallHit());
        assertFalse(engine.isBounceCapReached());
    }

    @Test
    void obstacleStopsBeamBeforeMirrorBehindIt() {
        PhysicsEngine engine = new PhysicsEngine();
        Obstacle wall = new Obstacle(new Point2D(200, 200), 40, 100);
        StraightMirror mirrorBehind = new StraightMirror(new Point2D(350, 200), Math.PI / 4, 100);

        List<Point2D> path = engine.simulate(
                new Point2D(50, 200),
                new Point2D(1, 0),
                List.of(mirrorBehind), List.of(), List.of(wall)
        );

        assertEquals(2, path.size());
        assertEquals(180.0, path.get(1).getX(), EPS);
        assertTrue(engine.isWallHit());
        assertFalse(engine.isBounceCapReached());
    }

    @Test
    void combinedRefractionAndMirrorReflectionPath() {
        PhysicsEngine engine = new PhysicsEngine();
        ElementBlock water = new ElementBlock(new Point2D(200, 200), 100, 200, 1.33, "Water");
        // Vertical mirror at x = 400 reflects +X beam straight back to -X
        StraightMirror mirror = new StraightMirror(new Point2D(400, 200), Math.PI / 2, 120);

        List<Point2D> path = engine.simulate(
                new Point2D(50, 200),
                new Point2D(1, 0),
                List.of(mirror), List.of(water), List.of()
        );

        // Start -> enter water (150) -> exit water (250) -> hit mirror (400) -> re-enter (250) -> re-exit (150) -> escape
        assertEquals(7, path.size());
        assertEquals(150.0, path.get(1).getX(), EPS);
        assertEquals(250.0, path.get(2).getX(), EPS);
        assertEquals(400.0, path.get(3).getX(), EPS);
        assertFalse(engine.isWallHit());
    }

    @Test
    void infiniteLoopHitsMaxBouncesCap() {
        PhysicsEngine engine = new PhysicsEngine();
        Mirror left = new StraightMirror(new Point2D(100, 200), Math.PI / 2, 100);
        Mirror right = new StraightMirror(new Point2D(200, 200), Math.PI / 2, 100);

        List<Point2D> path = engine.simulate(
                new Point2D(150, 200),
                new Point2D(1, 0),
                List.of(left, right), null, null
        );

        assertEquals(GameConstants.MAX_BOUNCES + 1, path.size());
        assertTrue(engine.isBounceCapReached());
        assertFalse(engine.isWallHit());
        assertNotNull(PlacementValidator.validateBounces(engine));
    }
}