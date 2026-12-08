package carl.lightrace;

import lombok.Getter;
import java.util.List;
import java.util.Map;

/**
 * Holds all the information for one level: where the laser and goal are,
 * the walls, blocks, preset mirrors, and which tools the player gets.
 * Getters are made by Lombok's @Getter. The lists and the tool map are
 * copies that cannot be changed, so a level cannot be changed by accident.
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

    /**
     * Makes a level on the standard 600 x 600 grid.
     *
     * @param levelNumber the number of the level
     * @param title the name of the level
     * @param sourceX the x position of the laser
     * @param sourceY the y position of the laser
     * @param sourceDirX the x part of the laser's starting direction
     * @param sourceDirY the y part of the laser's starting direction
     * @param goalX the x position of the goal
     * @param goalY the y position of the goal
     * @param goalRadius the size of the goal
     * @param initialMirrors mirrors that are already in the level
     * @param initialBlocks water and glass blocks
     * @param initialObstacles walls that stop the beam
     * @param availableTools how many of each tool the player may use
     */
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

    /**
     * Makes a level with a custom grid size. The laser direction is
     * adjusted to length 1, and missing lists are treated as empty.
     *
     * @param levelNumber the number of the level
     * @param title the name of the level
     * @param sourceX the x position of the laser
     * @param sourceY the y position of the laser
     * @param sourceDirX the x part of the laser's starting direction
     * @param sourceDirY the y part of the laser's starting direction
     * @param goalX the x position of the goal
     * @param goalY the y position of the goal
     * @param goalRadius the size of the goal
     * @param gridWidth the width of the grid
     * @param gridHeight the height of the grid
     * @param initialMirrors mirrors that are already in the level
     * @param initialBlocks water and glass blocks
     * @param initialObstacles walls that stop the beam
     * @param availableTools how many of each tool the player may use
     */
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