package carl.lightrace;

import lombok.Getter;
import java.util.List;
import java.util.Map;

/**
 * One level. Getters come from Lombok's @Getter. The lists and the tool map
 * are immutable copies, so callers cannot change a level by accident.
 */
@Getter
public class Level {
    private int levelNumber;
    private String title;
    private double sourceX;
    private double sourceY;
    private double sourceDirX;
    private double sourceDirY;
    private double goalX;
    private double goalY;
    private double goalRad;
    private double gridWidth;
    private double gridHeight;
    private List<Mirror> initialMirrors;
    private List<ElementBlock> initialBlocks;
    private List<Obstacle> initialObstacles;
    private Map<String, Integer> availableTools;

    public Level(int levelNumber, String title,
                 double sourceX, double sourceY,
                 double sourceDirX, double sourceDirY,
                 double goalX, double goalY, double goalRadius,
                 List<Mirror> initialMirrors, List<ElementBlock> initialBlocks,
                 List<Obstacle> initialObstacles, Map<String, Integer> availableTools) {
        this(levelNumber, title, sourceX, sourceY, sourceDirX, sourceDirY,
                goalX, goalY, goalRadius,
                GameConstants.DEFAULT_GRID_SIZE, GameConstants.DEFAULT_GRID_SIZE,
                initialMirrors, initialBlocks, initialObstacles, availableTools);
    }

    public Level(int levelNumber, String title,
                 double sourceX, double sourceY,
                 double sourceDirX, double sourceDirY,
                 double goalX, double goalY, double goalRadius,
                 double gridWidth, double gridHeight,
                 List<Mirror> initialMirrors, List<ElementBlock> initialBlocks,
                 List<Obstacle> initialObstacles, Map<String, Integer> availableTools) {

        this.levelNumber = levelNumber;
        this.title = title;
        this.sourceX = sourceX;
        this.sourceY = sourceY;

        double length = Math.hypot(sourceDirX, sourceDirY);
        if (length > 0) {
            this.sourceDirX = sourceDirX / length;
            this.sourceDirY = sourceDirY / length;
        } else {
            this.sourceDirX = 1.0;
            this.sourceDirY = 0.0;
        }

        this.goalX = goalX;
        this.goalY = goalY;
        this.goalRad = goalRadius;
        this.gridWidth = gridWidth;
        this.gridHeight = gridHeight;

        this.initialMirrors = initialMirrors != null ? List.copyOf(initialMirrors) : List.of();
        this.initialBlocks = initialBlocks != null ? List.copyOf(initialBlocks) : List.of();
        this.initialObstacles = initialObstacles != null ? List.copyOf(initialObstacles) : List.of();
        this.availableTools = availableTools != null ? Map.copyOf(availableTools) : Map.of();
    }
}