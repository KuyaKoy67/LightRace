package carl.lightrace;

import javafx.geometry.Point2D;
import lombok.Getter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LevelSystem {
    private final List<Level> levels = new ArrayList<>();

    @Getter
    private int currentIndex = 0;

    public LevelSystem() {
        initializeMirrorOnlyLevels();
    }

    /**
     * Helper method to initialize the mirror-only levels for Build 1.
     */
    private void initializeMirrorOnlyLevels() {
        // All coordinates are on the 600 x 600 grid: (0, 0) top-left, (600, 600) bottom-right.

        // Level 1: a tall wall hangs from the top between the source and the goal.
        // Bounce the beam underneath it with 1 mirror.
        List<Mirror> level1Mirrors = new ArrayList<>();
        List<ElementBlock> level1Blocks = new ArrayList<>();
        List<Obstacle> level1Obstacles = List.of(
                new Obstacle(new Point2D(300.0, 157.0), 32.0, 238.0)
        );
        Map<String, Integer> level1Tools = new HashMap<>();
        level1Tools.put("StraightMirror", 1);

        Level level1 = new Level(
                1,
                "Straight Shot",
                60.0, 230.0,
                1.0, 0.0,
                540.0, 230.0,
                25.0,
                level1Mirrors,
                level1Blocks,
                level1Obstacles,
                level1Tools
        );

        // Level 2: source bottom-left, goal top-right. An L-shaped wall in the top-left,
        // a wall down the middle and an L-shaped wall in the bottom-right.
        List<Mirror> level2Mirrors = new ArrayList<>();
        List<ElementBlock> level2Blocks = new ArrayList<>();
        List<Obstacle> level2Obstacles = List.of(
                new Obstacle(new Point2D(183.0, 52.0), 246.0, 30.0),    // top-left L, top bar
                new Obstacle(new Point2D(75.0, 122.0), 30.0, 110.0),    // top-left L, side bar
                new Obstacle(new Point2D(300.0, 249.5), 30.0, 237.0),   // middle wall
                new Obstacle(new Point2D(528.0, 409.0), 30.0, 142.0),   // bottom-right L, side bar
                new Obstacle(new Point2D(421.5, 465.0), 243.0, 30.0)    // bottom-right L, bottom bar
        );
        Map<String, Integer> level2Tools = new HashMap<>();
        level2Tools.put("StraightMirror", 2);

        Level level2 = new Level(
                2,
                "Corner Turn",
                63.0, 548.0,
                0.0, -1.0,
                535.0, 131.0,
                25.0,
                level2Mirrors,
                level2Blocks,
                level2Obstacles,
                level2Tools
        );

        // Level 3: a 5-lane zig-zag. Four long walls, each with a gap at alternating ends, split the grid
        // into lanes. The beam must snake through every gap, turning 90 degrees at each corner.
        // 8 corners = 5 preset mirrors + 3 of yours, so every mirror is needed.
        //
        // Place your mirrors at (540, 170), (60, 300) and (540, 430) and rotate them to 45 degrees.
        double presetLength = 70.0;
        List<Mirror> level3Mirrors = new ArrayList<>();
        level3Mirrors.add(new StraightMirror(new Point2D(540.0, 40.0), Math.PI / 4, presetLength));
        level3Mirrors.add(new StraightMirror(new Point2D(60.0, 170.0), -Math.PI / 4, presetLength));
        level3Mirrors.add(new StraightMirror(new Point2D(540.0, 300.0), Math.PI / 4, presetLength));
        level3Mirrors.add(new StraightMirror(new Point2D(60.0, 430.0), -Math.PI / 4, presetLength));
        level3Mirrors.add(new StraightMirror(new Point2D(60.0, 560.0), Math.PI / 4, presetLength));

        List<ElementBlock> level3Blocks = new ArrayList<>();
        List<Obstacle> level3Obstacles = List.of(
                new Obstacle(new Point2D(240.0, 105.0), 480.0, 50.0),   // wall 1, gap on the right
                new Obstacle(new Point2D(360.0, 235.0), 480.0, 50.0),   // wall 2, gap on the left
                new Obstacle(new Point2D(240.0, 365.0), 480.0, 50.0),   // wall 3, gap on the right
                new Obstacle(new Point2D(360.0, 495.0), 480.0, 50.0)    // wall 4, gap on the left
        );
        Map<String, Integer> level3Tools = new HashMap<>();
        level3Tools.put("StraightMirror", 3);

        Level level3 = new Level(
                3,
                "The Preset Obstacle",
                60.0, 40.0,
                1.0, 0.0,
                540.0, 560.0,
                25.0,
                level3Mirrors,
                level3Blocks,
                level3Obstacles,
                level3Tools
        );

        levels.add(level1);
        levels.add(level2);
        levels.add(level3);
    }

    /**
     * Returns the currently active Level instance.
     */
    public Level getCurrentLevel() {
        if (levels.isEmpty() || currentIndex < 0 || currentIndex >= levels.size()) {
            return null;
        }
        return levels.get(currentIndex);
    }

    /**
     * Advances to the next level if available.
     */
    public boolean nextLevel() {
        if (currentIndex < levels.size() - 1) {
            currentIndex++;
            return true;
        }
        return false;
    }

    /**
     * Returns to the previous level if available.
     */
    public boolean previousLevel() {
        if (currentIndex > 0) {
            currentIndex--;
            return true;
        }
        return false;
    }

    public void setCurrentLevelIndex(int index) {
        if (index >= 0 && index < levels.size()) {
            currentIndex = index;
        }
    }

    public int getTotalLevels() {
        return levels.size();
    }

    public List<Level> getLevels() {
        return Collections.unmodifiableList(levels);
    }
}