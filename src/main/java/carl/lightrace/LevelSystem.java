package carl.lightrace;

import javafx.geometry.Point2D;
import lombok.Getter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Builds all 10 levels and keeps track of which one is being played.
 */
public class LevelSystem {
    private final List<Level> levels = new ArrayList<>();

    @Getter
    private int currentIndex = 0;

    /**
     * Makes the level system and builds all the levels.
     */
    public LevelSystem() {
        initializeLevels();
    }

    /**
     * Builds Levels 1-9 and Level 10 (the 900x900 grand finale) and adds them to the list.
     */
    private void initializeLevels() {
        List<Mirror> level1Mirrors = new ArrayList<>();
        List<ElementBlock> level1Blocks = new ArrayList<>();
        List<Obstacle> level1Obstacles = List.of(
                new Obstacle(new Point2D(300.0, 130.0), 34.3, 260.6),
                new Obstacle(new Point2D(430.0, 470.0), 34.3, 260.6)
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

        // Level 2: a tall wall splits the grid and a shelf guards the goal. Needs 2 mirrors.
        List<Mirror> level2Mirrors = new ArrayList<>();
        List<ElementBlock> level2Blocks = new ArrayList<>();
        List<Obstacle> level2Obstacles = List.of(
                new Obstacle(new Point2D(300.0, 165.0), 35.0, 330.0),
                new Obstacle(new Point2D(510.0, 200.0), 180.0, 30.0)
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

        double presetLength = 70.0;
        List<Mirror> level3Mirrors = new ArrayList<>();
        level3Mirrors.add(new StraightMirror(new Point2D(540.0, 40.0), Math.PI / 4, presetLength));
        level3Mirrors.add(new StraightMirror(new Point2D(60.0, 170.0), -Math.PI / 4, presetLength));
        level3Mirrors.add(new StraightMirror(new Point2D(540.0, 300.0), Math.PI / 4, presetLength));
        level3Mirrors.add(new StraightMirror(new Point2D(60.0, 430.0), -Math.PI / 4, presetLength));
        level3Mirrors.add(new StraightMirror(new Point2D(60.0, 560.0), Math.PI / 4, presetLength));

        List<ElementBlock> level3Blocks = new ArrayList<>();
        List<Obstacle> level3Obstacles = List.of(
                new Obstacle(new Point2D(240.0, 105.0), 480.0, 50.0),
                new Obstacle(new Point2D(360.0, 235.0), 480.0, 50.0),
                new Obstacle(new Point2D(240.0, 365.0), 480.0, 50.0),
                new Obstacle(new Point2D(360.0, 495.0), 480.0, 50.0)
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

        // Level 4: "The Sunken Basin" — Water (n = 1.33) sits flush between two staggered grid walls
        List<Mirror> level4Mirrors = List.of();
        List<ElementBlock> level4Blocks = List.of(
                new ElementBlock(new Point2D(300.0, 300.0), 150.0, 200.0, 1.33, "Water")
        );
        List<Obstacle> level4Obstacles = List.of(
                new Obstacle(new Point2D(200.0, 400.0), 50.0, 400.0),
                new Obstacle(new Point2D(400.0, 150.0), 50.0, 300.0)
        );
        Map<String, Integer> level4Tools = new HashMap<>();

        Level level4 = new Level(
                4,
                "The Sunken Basin",
                50.0, 150.0,
                1.0, 0.0,
                450.0, 500.0,
                25.0,
                level4Mirrors,
                level4Blocks,
                level4Obstacles,
                level4Tools
        );

        List<Mirror> level5Mirrors = List.of();
        List<ElementBlock> level5Blocks = List.of(
                new ElementBlock(new Point2D(350.0, 400.0), 150.0, 200.0, 1.50, "Glass")
        );
        List<Obstacle> level5Obstacles = List.of(
                new Obstacle(new Point2D(300.0, 150.0), 50.0, 300.0),
                new Obstacle(new Point2D(450.0, 400.0), 50.0, 400.0)
        );
        Map<String, Integer> level5Tools = new HashMap<>();
        level5Tools.put("StraightMirror", 1);

        Level level5 = new Level(
                5,
                "The Crystal Bridge",
                50.0, 100.0,
                1.0, 0.0,
                500.0, 75.0,
                25.0,
                level5Mirrors,
                level5Blocks,
                level5Obstacles,
                level5Tools
        );

        // Level 6: "The Twin-Prism Vault" — Water block spans flush from left border (x=0) to Obstacle 1 (x=200)
        List<Mirror> level6Mirrors = List.of(
                new StraightMirror(new Point2D(440.0, 20.0), Math.toRadians(-30), 90.0)
        );
        List<ElementBlock> level6Blocks = List.of(
                new ElementBlock(new Point2D(100.0, 200.0), 200.0, 150.0, 1.33, "Water"),
                new ElementBlock(new Point2D(400.0, 125.0), 100.0, 150.0, 1.50, "Glass")
        );
        List<Obstacle> level6Obstacles = List.of(
                new Obstacle(new Point2D(225.0, 125.0), 50.0, 250.0),
                new Obstacle(new Point2D(350.0, 400.0), 50.0, 400.0),
                new Obstacle(new Point2D(475.0, 300.0), 50.0, 400.0)
        );
        Map<String, Integer> level6Tools = new HashMap<>();
        level6Tools.put("StraightMirror", 2);

        Level level6 = new Level(
                6,
                "The Twin-Prism Vault",
                50.0, 100.0,
                1.0, 0.0,
                550.0, 75.0,
                25.0,
                level6Mirrors,
                level6Blocks,
                level6Obstacles,
                level6Tools
        );

        // Level 7: "The Parabolic Arch" — Introduces CurvedMirror around a symmetric central citadel
        List<Mirror> level7Mirrors = List.of();
        List<ElementBlock> level7Blocks = List.of();
        List<Obstacle> level7Obstacles = List.of(
                new Obstacle(new Point2D(300.0, 300.0), 150.0, 200.0),
                new Obstacle(new Point2D(300.0, 50.0), 50.0, 100.0),
                new Obstacle(new Point2D(300.0, 550.0), 50.0, 100.0)
        );
        Map<String, Integer> level7Tools = new HashMap<>();
        level7Tools.put("CurvedMirror", 1);

        Level level7 = new Level(
                7,
                "The Parabolic Arch",
                50.0, 300.0,
                1.0, 0.0,
                550.0, 300.0,
                25.0,
                level7Mirrors,
                level7Blocks,
                level7Obstacles,
                level7Tools
        );

        // Level 8: "The Concave Collector" — 1 CurvedMirror + 1 StraightMirror + Water refraction
        List<Mirror> level8Mirrors = List.of();
        List<ElementBlock> level8Blocks = List.of(
                new ElementBlock(new Point2D(300.0, 300.0), 150.0, 150.0, 1.33, "Water")
        );
        List<Obstacle> level8Obstacles = List.of(
                new Obstacle(new Point2D(200.0, 150.0), 50.0, 300.0),
                new Obstacle(new Point2D(400.0, 450.0), 50.0, 300.0),
                new Obstacle(new Point2D(450.0, 25.0), 150.0, 50.0)
        );
        Map<String, Integer> level8Tools = new HashMap<>();
        level8Tools.put("CurvedMirror", 1);
        level8Tools.put("StraightMirror", 1);

        Level level8 = new Level(
                8,
                "The Concave Collector",
                50.0, 100.0,
                1.0, 0.0,
                550.0, 500.0,
                25.0,
                level8Mirrors,
                level8Blocks,
                level8Obstacles,
                level8Tools
        );

        // Level 9: "The Optical Singularity" — Sealed bottom/top/right gaps so both mirrors + Water & Glass are required
        List<Mirror> level9Mirrors = List.of(
                new CurvedMirror(new Point2D(125.0, 125.0), Math.toRadians(-45), 110.0, 80.0)
        );
        List<ElementBlock> level9Blocks = List.of(
                new ElementBlock(new Point2D(265.0, 130.0), 120.0, 110.0, 1.33, "Water"),
                new ElementBlock(new Point2D(415.0, 390.0), 135.0, 120.0, 1.50, "Glass")
        );
        List<Obstacle> level9Obstacles = List.of(
                new Obstacle(new Point2D(175.0, 390.0), 40.0, 420.0),
                new Obstacle(new Point2D(300.0, 265.0), 140.0, 80.0),
                new Obstacle(new Point2D(465.0, 125.0), 30.0, 250.0),
                new Obstacle(new Point2D(565.0, 310.0), 70.0, 35.0)
        );
        Map<String, Integer> level9Tools = new HashMap<>();
        level9Tools.put("CurvedMirror", 1);
        level9Tools.put("StraightMirror", 1);

        Level level9 = new Level(
                9,
                "The Optical Singularity",
                50.0, 500.0,
                0.0, -1.0,
                550.0, 100.0,
                25.0,
                level9Mirrors,
                level9Blocks,
                level9Obstacles,
                level9Tools
        );

        // Level 10: "The Grand Prism Fortress" — Wall-to-wall Water blocks seal the left and middle corridors
        double size = GameConstants.LARGE_GRID_SIZE;
        List<Mirror> level10Mirrors = List.of(
                new CurvedMirror(new Point2D(450.0, 65.0), 0.0, GameConstants.MIRROR_LENGTH, -GameConstants.CURVE_RADIUS),
                new StraightMirror(new Point2D(665.0, 835.0), Math.toRadians(35), GameConstants.MIRROR_LENGTH)
        );
        List<ElementBlock> level10Blocks = List.of(
                new ElementBlock(new Point2D(140.0, 390.0), 280.0, 220.0, 1.33, "Water"),
                new ElementBlock(new Point2D(450.0, 335.0), 260.0, 190.0, 1.33, "Water"),
                new ElementBlock(new Point2D(450.0, 635.0), 160.0, 210.0, 1.50, "Glass"),
                new ElementBlock(new Point2D(715.0, 425.0), 160.0, 175.0, 1.50, "Glass")
        );
        List<Obstacle> level10Obstacles = List.of(
                new Obstacle(new Point2D(300.0, 310.0), 40.0, 620.0),
                new Obstacle(new Point2D(600.0, 580.0), 40.0, 640.0),
                new Obstacle(new Point2D(740.0, 165.0), 40.0, 330.0),
                new Obstacle(new Point2D(810.0, 540.0), 180.0, 40.0)
        );
        Map<String, Integer> level10Tools = new HashMap<>();
        level10Tools.put("StraightMirror", 2);
        level10Tools.put("CurvedMirror", 1);

        Level level10 = new Level(
                10,
                "The Grand Prism Fortress",
                60.0, 120.0,
                1.0, 0.0,
                825.0, 780.0,
                25.0,
                size, size,
                level10Mirrors,
                level10Blocks,
                level10Obstacles,
                level10Tools
        );

        levels.add(level1);
        levels.add(level2);
        levels.add(level3);
        levels.add(level4);
        levels.add(level5);
        levels.add(level6);
        levels.add(level7);
        levels.add(level8);
        levels.add(level9);
        levels.add(level10);
    }

    /**
     * Gets the level that is being played.
     *
     * @return the current level, or null if there is none
     */
    public Level getCurrentLevel() {
        if (levels.isEmpty() || currentIndex < 0 || currentIndex >= levels.size()) {
            return null;
        }
        return levels.get(currentIndex);
    }

    /**
     * Moves to the next level.
     *
     * @return true if it moved, false if this was the last level
     */
    public boolean nextLevel() {
        if (currentIndex < levels.size() - 1) {
            currentIndex++;
            return true;
        }
        return false;
    }

    /**
     * Moves back to the previous level.
     *
     * @return true if it moved, false if this was the first level
     */
    public boolean previousLevel() {
        if (currentIndex > 0) {
            currentIndex--;
            return true;
        }
        return false;
    }

    /**
     * Jumps to a level. Does nothing if the index is not valid.
     *
     * @param index the level number minus one (level 1 is index 0)
     */
    public void setCurrentLevelIndex(int index) {
        if (index >= 0 && index < levels.size()) {
            currentIndex = index;
        }
    }

    /**
     * Gets how many levels there are.
     *
     * @return the number of levels
     */
    public int getTotalLevels() {
        return levels.size();
    }

    /**
     * Gets all the levels. The list cannot be changed.
     *
     * @return a read-only list of levels
     */
    public List<Level> getLevels() {
        return Collections.unmodifiableList(levels);
    }
}