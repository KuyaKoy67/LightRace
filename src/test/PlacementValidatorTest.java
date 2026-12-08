package carl.lightrace;

import javafx.geometry.Point2D;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PlacementValidatorTest {

    private Level sampleLevel() {
        return new Level(
                1, "Test Level",
                60.0, 300.0, 1.0, 0.0,
                540.0, 300.0, 25.0,
                List.of(new StraightMirror(new Point2D(200, 120), 0.0, 80.0)),
                List.of(new ElementBlock(new Point2D(300, 450), 100.0, 100.0, 1.33, "Water")),
                List.of(new Obstacle(new Point2D(420, 180), 40.0, 160.0)),
                Map.of("StraightMirror", 2, "CurvedMirror", 1)
        );
    }

    @Test
    void validatesToolInventoryLimits() {
        Level level = sampleLevel();

        assertNull(PlacementValidator.validateToolAvailable(level, "StraightMirror", 0));
        assertNull(PlacementValidator.validateToolAvailable(level, "StraightMirror", 1));
        assertNotNull(PlacementValidator.validateToolAvailable(level, "StraightMirror", 2));
        assertNotNull(PlacementValidator.validateToolAvailable(level, "UnknownTool", 0));
    }

    @Test
    void rejectsOutOfBoundsSourceAndGoalOverlaps() {
        Level level = sampleLevel();

        // Extends past left border (x = -10)
        Mirror outOfGrid = new StraightMirror(new Point2D(30, 200), 0.0, 80.0);
        assertEquals("The mirror must stay inside the grid.",
                PlacementValidator.validateMirror(outOfGrid, level, List.of()));

        // Covers laser source at (60, 300)
        Mirror onSource = new StraightMirror(new Point2D(65, 300), Math.PI / 2, 80.0);
        assertEquals("The mirror cannot cover the laser source.",
                PlacementValidator.validateMirror(onSource, level, List.of()));

        // Covers goal at (540, 300)
        Mirror onGoal = new StraightMirror(new Point2D(530, 300), Math.PI / 2, 80.0);
        assertEquals("The mirror cannot cover the goal.",
                PlacementValidator.validateMirror(onGoal, level, List.of()));
    }

    @Test
    void rejectsMirrorBlockAndObstacleCollisions() {
        Level level = sampleLevel();

        // Within 2.0 px of preset mirror at (200, 120)
        Mirror tooCloseToPreset = new StraightMirror(new Point2D(200, 121.5), 0.0, 80.0);
        assertEquals("The mirror cannot touch another mirror.",
                PlacementValidator.validateMirror(tooCloseToPreset, level, List.of()));

        // Crosses a player-placed mirror
        Mirror placed = new StraightMirror(new Point2D(150, 450), 0.0, 80.0);
        Mirror crossing = new StraightMirror(new Point2D(150, 450), Math.PI / 2, 80.0);
        assertEquals("The mirror cannot touch another mirror.",
                PlacementValidator.validateMirror(crossing, level, List.of(placed)));

        // Overlaps Water block at (300, 450)
        Mirror onWater = new StraightMirror(new Point2D(300, 450), 0.0, 80.0);
        assertEquals("The mirror overlaps a water/glass block.",
                PlacementValidator.validateMirror(onWater, level, List.of()));

        // Overlaps Obstacle at (420, 180)
        Mirror onObstacle = new StraightMirror(new Point2D(420, 180), 0.0, 80.0);
        assertEquals("The mirror cannot overlap the obstacle.",
                PlacementValidator.validateMirror(onObstacle, level, List.of()));
    }

    @Test
    void acceptsValidClearPlacement() {
        Level level = sampleLevel();
        Mirror validCurved = new CurvedMirror(new Point2D(180, 300), Math.PI / 4, 100.0, 80.0);

        assertNull(PlacementValidator.validateMirror(validCurved, level, List.of()));
    }
}