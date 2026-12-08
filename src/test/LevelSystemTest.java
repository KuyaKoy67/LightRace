package carl.lightrace;

import javafx.geometry.Point2D;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LevelSystemAndSolvabilityTest {

    @Test
    void levelNormalizesDirectionAndProtectsCollections() {
        Level zeroDirLevel = new Level(
                99, "Fallback", 10, 10, 0.0, 0.0, 100, 100, 20,
                null, null, null, null
        );
        assertEquals(1.0, zeroDirLevel.getSourceDirX(), 1e-6);
        assertEquals(0.0, zeroDirLevel.getSourceDirY(), 1e-6);
        assertThrows(UnsupportedOperationException.class, () -> zeroDirLevel.getInitialMirrors().add(null));
    }

    @Test
    void levelSystemNavigationAndBounds() {
        LevelSystem system = new LevelSystem();
        assertEquals(10, system.getTotalLevels());
        assertEquals(0, system.getCurrentIndex());
        assertFalse(system.previousLevel());

        for (int i = 1; i < 10; i++) {
            assertTrue(system.nextLevel());
            assertEquals(i + 1, system.getCurrentLevel().getLevelNumber());
        }
        assertFalse(system.nextLevel());

        // Invalid indices are ignored
        system.setCurrentLevelIndex(-1);
        assertEquals(9, system.getCurrentIndex());
        system.setCurrentLevelIndex(10);
        assertEquals(9, system.getCurrentIndex());

        system.setCurrentLevelIndex(0);
        assertEquals(1, system.getCurrentLevel().getLevelNumber());
    }

    @Test
    void allLevelsHaveValidDimensionsAndInBoundsEndpoints() {
        LevelSystem system = new LevelSystem();
        for (Level lvl : system.getLevels()) {
            if (lvl.getLevelNumber() == 10) {
                assertEquals(GameConstants.LARGE_GRID_SIZE, lvl.getGridWidth());
                assertEquals(GameConstants.LARGE_GRID_SIZE, lvl.getGridHeight());
            } else {
                assertEquals(GameConstants.DEFAULT_GRID_SIZE, lvl.getGridWidth());
                assertEquals(GameConstants.DEFAULT_GRID_SIZE, lvl.getGridHeight());
            }

            assertTrue(lvl.getSourceX() > 0 && lvl.getSourceX() < lvl.getGridWidth());
            assertTrue(lvl.getSourceY() > 0 && lvl.getSourceY() < lvl.getGridHeight());
            assertTrue(lvl.getGoalX() > 0 && lvl.getGoalX() < lvl.getGridWidth());
            assertTrue(lvl.getGoalY() > 0 && lvl.getGoalY() < lvl.getGridHeight());
        }
    }

    @Test
    void level6AndLevel10WaterBlocksSpanCorridorsWallToWall() {
        LevelSystem system = new LevelSystem();

        // Level 6 Water block spans x = 0 to x = 200 (flush against left wall at x = 200)
        Level level6 = system.getLevels().get(5);
        ElementBlock l6Water = level6.getInitialBlocks().get(0);
        assertEquals(0.0, l6Water.getPosition().getX() - l6Water.getWidth() / 2.0, 1e-6);
        assertEquals(200.0, l6Water.getPosition().getX() + l6Water.getWidth() / 2.0, 1e-6);

        // Level 10 Water blocks span flush across left (0..280) and middle (320..580) corridors
        Level level10 = system.getLevels().get(9);
        ElementBlock l10LeftWater = level10.getInitialBlocks().get(0);
        ElementBlock l10MidWater = level10.getInitialBlocks().get(1);
        assertEquals(0.0, l10LeftWater.getPosition().getX() - l10LeftWater.getWidth() / 2.0, 1e-6);
        assertEquals(280.0, l10LeftWater.getPosition().getX() + l10LeftWater.getWidth() / 2.0, 1e-6);
        assertEquals(320.0, l10MidWater.getPosition().getX() - l10MidWater.getWidth() / 2.0, 1e-6);
        assertEquals(580.0, l10MidWater.getPosition().getX() + l10MidWater.getWidth() / 2.0, 1e-6);
    }

    @Test
    void level9AntiCheeseWallsSealBottomTopAndRightBypasses() {
        LevelSystem system = new LevelSystem();
        Level level9 = system.getLevels().get(8);
        List<Obstacle> walls = level9.getInitialObstacles();

        // Left wall reaches y = 600 (no bottom gap)
        Obstacle leftWall = walls.get(0);
        assertEquals(600.0, leftWall.getPosition().getY() + leftWall.getHeight() / 2.0, 1e-6);

        // Upper-right wall starts at y = 0 (no top gap)
        Obstacle topRightWall = walls.get(2);
        assertEquals(0.0, topRightWall.getPosition().getY() - topRightWall.getHeight() / 2.0, 1e-6);

        // Goal guard shelf reaches right border x = 600 (blocks vertical right-wall cheese)
        Obstacle rightGuard = walls.get(3);
        assertEquals(600.0, rightGuard.getPosition().getX() + rightGuard.getWidth() / 2.0, 1e-6);

        // Firing with zero mirrors placed cannot reach the goal
        PhysicsEngine engine = new PhysicsEngine();
        List<Point2D> unassisted = engine.simulate(
                new Point2D(level9.getSourceX(), level9.getSourceY()),
                new Point2D(level9.getSourceDirX(), level9.getSourceDirY()),
                level9.getInitialMirrors(), level9.getInitialBlocks(), level9.getInitialObstacles()
        );
        assertFalse(pathHitsGoal(unassisted, new Point2D(level9.getGoalX(), level9.getGoalY()), level9.getGoalRad()));
    }

    @Test
    void level1EndToEndPlayableSolutionReachesGoal() {
        LevelSystem system = new LevelSystem();
        Level level1 = system.getLevels().get(0);

        Mirror solutionMirror = new StraightMirror(new Point2D(300.0, 450.0), 0.0, GameConstants.MIRROR_LENGTH);
        assertNull(PlacementValidator.validateMirror(solutionMirror, level1, List.of()));

        PhysicsEngine engine = new PhysicsEngine();
        List<Point2D> path = engine.simulate(
                new Point2D(level1.getSourceX(), level1.getSourceY()),
                new Point2D(1.0, 1.0).normalize(),
                List.of(solutionMirror),
                level1.getInitialBlocks(),
                level1.getInitialObstacles()
        );

        assertFalse(engine.isWallHit());
        assertTrue(pathHitsGoal(path, new Point2D(level1.getGoalX(), level1.getGoalY()), level1.getGoalRad()));
    }

    private boolean pathHitsGoal(List<Point2D> path, Point2D goal, double radius) {
        for (int i = 0; i < path.size() - 1; i++) {
            if (Mirror.distanceToSegment(goal, path.get(i), path.get(i + 1)) <= radius) {
                return true;
            }
        }
        return false;
    }
}