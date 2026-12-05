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
        // Level 1: Bounce under the top wall using 1 mirror
        List<Mirror> level1Mirrors = new ArrayList<>();
        List<ElementBlock> level1Blocks = new ArrayList<>();
        List<Obstacle> level1Obstacles = List.of(
                new Obstacle(new Point2D(300.0, 130.0), 34.3, 260.6)
        );
        Map<String, Integer> level1Tools = new HashMap<>();
        level1Tools.put("StraightMirror", 1);

        Level level1 = new Level(
                1,
                "Straight Shot",
                50.0, 200.0,
                1.0, 0.0,
                550.0, 200.0,
                25.0,
                level1Mirrors,
                level1Blocks,
                level1Obstacles,
                level1Tools
        );

        // Level 2: Bounce around the center barrier using 2 mirrors
        List<Mirror> level2Mirrors = new ArrayList<>();
        List<ElementBlock> level2Blocks = new ArrayList<>();
        List<Obstacle> level2Obstacles = List.of(
                new Obstacle(new Point2D(300.0, 200.0), 35.0, 260.0)
        );
        Map<String, Integer> level2Tools = new HashMap<>();
        level2Tools.put("StraightMirror", 2);

        Level level2 = new Level(
                2,
                "Corner Turn",
                50.0, 350.0,
                1.0, 0.0,
                550.0, 50.0,
                25.0,
                level2Mirrors,
                level2Blocks,
                level2Obstacles,
                level2Tools
        );

        // Level 3: Route through the preset 45-degree mirror around two barriers
        List<Mirror> level3Mirrors = new ArrayList<>();
        level3Mirrors.add(new StraightMirror(new Point2D(300.0, 300.0), Math.PI / 4, 70.0));

        List<ElementBlock> level3Blocks = new ArrayList<>();
        List<Obstacle> level3Obstacles = List.of(
                new Obstacle(new Point2D(220.0, 150.0), 30.0, 220.0),
                new Obstacle(new Point2D(380.0, 450.0), 30.0, 220.0)
        );
        Map<String, Integer> level3Tools = new HashMap<>();
        level3Tools.put("StraightMirror", 2);

        Level level3 = new Level(
                3,
                "The Preset Obstacle",
                50.0, 50.0,
                0.0, 1.0,
                550.0, 550.0,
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