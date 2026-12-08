package carl.lightrace;

import javafx.geometry.Point2D;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MirrorPhysicsTest {

    private static final double EPS = 1e-6;

    @Test
    void straightMirrorEndpointsAndDistance() {
        StraightMirror mirror = new StraightMirror(new Point2D(100, 100), 0.0, 100.0);

        assertEquals(50.0, mirror.getStart().getX(), EPS);
        assertEquals(100.0, mirror.getStart().getY(), EPS);
        assertEquals(150.0, mirror.getEnd().getX(), EPS);
        assertEquals(100.0, mirror.getEnd().getY(), EPS);
        assertEquals(2, mirror.getOutline().size());

        // Perpendicular distance to midpoint and Euclidean distance past endpoint
        assertEquals(20.0, mirror.distanceTo(new Point2D(100, 120)), EPS);
        assertEquals(30.0, mirror.distanceTo(new Point2D(180, 100)), EPS);
    }

    @Test
    void straightMirrorCopyCreatesIndependentInstance() {
        StraightMirror original = new StraightMirror(new Point2D(100, 100), 0.0, 100.0);
        Mirror moved = original.copy(new Point2D(250, 300), Math.PI / 4);

        assertInstanceOf(StraightMirror.class, moved);
        assertEquals(new Point2D(100, 100), original.getPosition());
        assertEquals(new Point2D(250, 300), moved.getPosition());
        assertEquals(Math.PI / 4, moved.getAngle(), EPS);
        assertEquals(100.0, moved.getLength(), EPS);
    }

    @Test
    void straightMirrorIntersectionAndSpecularReflection() {
        StraightMirror mirror = new StraightMirror(new Point2D(100, 100), 0.0, 100.0);
        Point2D origin = new Point2D(20, 0);
        Point2D dir = new Point2D(1, 1).normalize();

        double t = mirror.intersect(origin, dir);
        assertEquals(100.0 * Math.sqrt(2), t, EPS);

        Point2D hit = origin.add(dir.multiply(t));
        assertEquals(120.0, hit.getX(), EPS);
        assertEquals(100.0, hit.getY(), EPS);

        Point2D reflected = mirror.reflect(dir, hit);
        assertEquals(1.0 / Math.sqrt(2), reflected.getX(), EPS);
        assertEquals(-1.0 / Math.sqrt(2), reflected.getY(), EPS);
    }

    @Test
    void straightMirrorMissesParallelBehindAndOutOfSegmentRays() {
        StraightMirror mirror = new StraightMirror(new Point2D(100, 100), 0.0, 100.0);

        // Parallel to surface
        assertEquals(Double.POSITIVE_INFINITY, mirror.intersect(new Point2D(0, 100), new Point2D(1, 0)));
        // Pointing away from mirror
        assertEquals(Double.POSITIVE_INFINITY, mirror.intersect(new Point2D(100, 50), new Point2D(0, -1)));
        // Crosses infinite line at x = 200, outside [50, 150]
        assertEquals(Double.POSITIVE_INFINITY, mirror.intersect(new Point2D(100, 0), new Point2D(1, 1).normalize()));
    }

    @Test
    void curvedMirrorOutlineApexHitAndConcaveFocusing() {
        // Apex at (100, 100), center at (100, 180), radius 80 -> focal point at (100, 140)
        CurvedMirror mirror = new CurvedMirror(new Point2D(100, 100), 0.0, 100.0, 80.0);
        List<Point2D> outline = mirror.getOutline();

        assertEquals(25, outline.size());
        assertEquals(80.0, mirror.getCurvatureRadius(), EPS);

        // Ray aimed straight at apex reflects straight back
        double apexT = mirror.intersect(new Point2D(100, 0), new Point2D(0, 1));
        assertEquals(100.0, apexT, EPS);
        Point2D apexReflected = mirror.reflect(new Point2D(0, 1), new Point2D(100, 100));
        assertEquals(0.0, apexReflected.getX(), EPS);
        assertEquals(-1.0, apexReflected.getY(), EPS);

        // Ray starting inside the bowl (far circle root) converges near focal point y = 140
        Point2D innerOrigin = new Point2D(110, 180);
        Point2D up = new Point2D(0, -1);
        double farT = mirror.intersect(innerOrigin, up);
        assertEquals(Math.sqrt(80.0 * 80.0 - 10.0 * 10.0), farT, EPS);

        Point2D hit = innerOrigin.add(up.multiply(farT));
        Point2D focused = mirror.reflect(up, hit);
        double stepsToAxis = (100.0 - hit.getX()) / focused.getX();
        double axisY = hit.getY() + focused.getY() * stepsToAxis;
        assertEquals(140.0, axisY, 0.5);
    }
}