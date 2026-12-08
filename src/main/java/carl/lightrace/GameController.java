package carl.lightrace;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.animation.AnimationTimer;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.QuadCurve;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Controls the game screen. It draws the grid, lets the player place and
 * move mirrors, aims the laser, and starts the beam animation.
 */
public class GameController implements Initializable {
    @FXML private Canvas canvas;
    @FXML private Circle photon;
    @FXML private Label timeLabel;
    @FXML private Label levelLabel;
    @FXML private Button playButton;
    @FXML private Button resetButton;
    @FXML private Button returnButton;
    @FXML private Button nextButton;
    @FXML private Slider angleSlider;
    @FXML private Label angleLabel;
    @FXML private ListView<String> toolBoxListView;
    @FXML private Pane placementPane;

    private static final String STRAIGHT_TOOL = "StraightMirror";
    private static final String CURVED_TOOL = "CurvedMirror";
    private static final String STRAIGHT_NAME = "Straight Mirror";
    private static final String CURVED_NAME = "Curved Mirror";
    private static final double MIRROR_LENGTH = GameConstants.MIRROR_LENGTH;
    private static final double CURVE_RADIUS = GameConstants.CURVE_RADIUS;

    private static final LevelSystem levelSystem = new LevelSystem();
    private final PhysicsEngine physicsEngine = new PhysicsEngine();

    private final List<Mirror> mirrors = new ArrayList<>();
    private Mirror dragged;
    private Point2D grabOffset;

    private List<Point2D> beamPath = null;
    private BeamAnimator animator;
    private AnimationTimer ambientTimer;
    private double ambientTime = 0.0;
    private double laserAngle;
    private boolean levelCompleted = false;

    /**
     * Chooses which level will be played.
     * @param index the level number minus one (level 1 is index 0)
     */
    public static void setLevel(int index) {
        levelSystem.setCurrentLevelIndex(index);
    }

    /**
     * Works out how much to shrink or grow the level so it fits the canvas.
     * @return the scale between level units and screen pixels
     */
    private double getScale() {
        return canvas.getWidth() / levelSystem.getCurrentLevel().getGridWidth();
    }

    /**
     * Runs when the game screen opens. Sets up the toolbox, mouse controls,
     * the angle slider and the background animation.
     * @param location the location of the screen file (not used)
     * @param resources the screen's resources (not used)
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        placementPane.setClip(new Rectangle(canvas.getWidth(), canvas.getHeight()));

        syncToolbox();
        toolBoxListView.setOnDragDetected(e -> {
            if (toolBoxListView.getSelectionModel().isEmpty()) {
                return;
            }
            Dragboard db = toolBoxListView.startDragAndDrop(TransferMode.COPY);
            ClipboardContent content = new ClipboardContent();
            content.putString(toolKey(toolBoxListView.getSelectionModel().getSelectedItem()));
            db.setContent(content);
        });

        canvas.setOnDragOver(e -> e.acceptTransferModes(TransferMode.COPY));
        canvas.setOnDragDropped(e -> {
            double s = getScale();
            placeMirror(e.getDragboard().getString(), e.getX() / s, e.getY() / s);
            e.setDropCompleted(true);
        });

        canvas.setOnMousePressed(e -> {
            if (playButton.isDisable()) {
                return;
            }
            double s = getScale();
            Mirror hit = mirrorAt(new Point2D(e.getX() / s, e.getY() / s));
            if (e.getButton() == MouseButton.SECONDARY) {
                if (hit != null) {
                    mirrors.remove(hit);
                    changed();
                }
            } else if (hit != null) {
                dragged = hit;
                grabOffset = hit.getPosition().subtract(e.getX() / s, e.getY() / s);
            } else {
                aimLaser(e);
            }
        });

        canvas.setOnMouseDragged(e -> {
            if (dragged == null) {
                aimLaser(e);
                return;
            }
            double s = getScale();
            Point2D pos = new Point2D(e.getX() / s, e.getY() / s).add(grabOffset);
            replace(dragged, dragged.copy(pos, dragged.getAngle()));
        });

        canvas.setOnMouseReleased(e -> dragged = null);
        canvas.setOnScroll(e -> {
            double s = getScale();
            Mirror hit = mirrorAt(new Point2D(e.getX() / s, e.getY() / s));
            if (hit != null && !playButton.isDisable()) {
                double turn = Math.signum(e.getDeltaY()) * Math.toRadians(5);
                replace(hit, hit.copy(hit.getPosition(), hit.getAngle() + turn));
            }
        });

        angleSlider.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (Math.abs(newValue.doubleValue() - laserAngle) > 1e-9) {
                laserAngle = newValue.doubleValue();
                updateAngleDisplay();
                changed();
            }
        });

        ambientTimer = new AnimationTimer() {
            private long last = 0;

            /**
             * Runs on every screen refresh. Keeps track of time for the pulsing goal
             * and redraws the screen when the beam is not playing.
             * @param now the current time in nanoseconds
             */
            @Override
            public void handle(long now) {
                if (last == 0) {
                    last = now;
                    return;
                }
                ambientTime += Math.min((now - last) / 1e9, 0.05);
                last = now;
                if (!playButton.isDisable()) {
                    redraw();
                }
            }
        };
        ambientTimer.start();

        resetAngle();
        loadLevelUI();
    }

    /**
     * Turns a name shown in the toolbox into the tool's internal name.
     * @param displayName the name shown in the toolbox
     * @return the tool's internal name
     */
    private String toolKey(String displayName) {
        return CURVED_NAME.equals(displayName) ? CURVED_TOOL : STRAIGHT_TOOL;
    }

    /**
     * Counts how many mirrors of one kind the player has placed.
     * @param tool the internal name of the tool
     * @return the number of placed mirrors of that kind
     */
    private int placedCount(String tool) {
        int count = 0;
        for (Mirror m : mirrors) {
            if (tool.equals(toolOf(m))) {
                count++;
            }
        }
        return count;
    }

    /**
     * Finds which tool a mirror belongs to.
     * @param m the mirror
     * @return the internal name of the tool
     */
    private String toolOf(Mirror m) {
        return m instanceof CurvedMirror ? CURVED_TOOL : STRAIGHT_TOOL;
    }

    /**
     * Fills the toolbox with the tools this level allows, and shows how many of
     * each are left.
     */
    private void syncToolbox() {
        toolBoxListView.getItems().clear();
        Level level = levelSystem.getCurrentLevel();
        if (level.getAvailableTools().containsKey(STRAIGHT_TOOL)) {
            toolBoxListView.getItems().add(STRAIGHT_NAME);
        }
        if (level.getAvailableTools().containsKey(CURVED_TOOL)) {
            toolBoxListView.getItems().add(CURVED_NAME);
        }

        toolBoxListView.setCellFactory(list -> new ListCell<>() {
            /**
             * Draws one row of the toolbox: a small picture of the mirror and how many are left.
             * @param item the name of the tool in this row
             * @param empty true if the row has nothing in it
             */
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }

                String tool = toolKey(item);
                int total = levelSystem.getCurrentLevel().getAvailableTools().getOrDefault(tool, 0);
                int left = Math.max(0, total - placedCount(tool));

                Node icon;
                if (CURVED_TOOL.equals(tool)) {
                    QuadCurve curve = new QuadCurve(0, 14, 30, -6, 60, 14);
                    curve.setFill(Color.TRANSPARENT);
                    curve.setStroke(Color.GRAY);
                    curve.setStrokeWidth(6);
                    icon = curve;
                } else {
                    Line line = new Line(0, 0, 60, 0);
                    line.setStroke(Color.GRAY);
                    line.setStrokeWidth(6);
                    icon = line;
                }

                Label count = new Label("\u00d7 " + left);
                count.setFont(Font.font("Arial", FontWeight.BOLD, 20));
                count.setTextFill(Color.BLACK);

                HBox box = new HBox(14, icon, count);
                box.setAlignment(Pos.CENTER_LEFT);
                box.setOpacity(left == 0 ? 0.4 : 1.0);

                setText(null);
                setGraphic(box);
            }
        });
    }

    /**
     * Tries to place a new mirror on the grid. Shows a message if it is not allowed.
     * @param tool the internal name of the tool being placed
     * @param x the x position on the grid
     * @param y the y position on the grid
     */
    private void placeMirror(String tool, double x, double y) {
        if (playButton.isDisable()) {
            return;
        }

        Point2D spot = new Point2D(x, y);
        Mirror m = CURVED_TOOL.equals(tool)
                ? new CurvedMirror(spot, 0, MIRROR_LENGTH, CURVE_RADIUS)
                : new StraightMirror(spot, 0, MIRROR_LENGTH);
        String toolName = CURVED_TOOL.equals(tool) ? CURVED_TOOL : STRAIGHT_TOOL;

        String error = PlacementValidator.validateToolAvailable(
                levelSystem.getCurrentLevel(), toolName, placedCount(toolName));

        if (error == null) {
            error = placementError(m, null);
        }

        if (error != null) {
            showMessage(error);
            return;
        }

        mirrors.add(m);
        changed();
    }

    /**
     * Swaps a mirror for an updated copy (for example after moving or turning it),
     * but only if the new one is in a valid spot.
     * @param old the mirror to replace
     * @param updated the new version of the mirror
     */
    private void replace(Mirror old, Mirror updated) {
        if (placementError(updated, old) != null) {
            return;
        }

        mirrors.set(mirrors.indexOf(old), updated);
        if (dragged == old) {
            dragged = updated;
        }

        changed();
    }

    /**
     * Checks if a mirror can be put where it is.
     * @param m the mirror to check
     * @param ignore a mirror to skip during the check (the old version when moving), or null
     * @return a message that explains the problem, or null if it is fine
     */
    private String placementError(Mirror m, Mirror ignore) {
        List<Mirror> others = new ArrayList<>(mirrors);
        others.remove(ignore);
        return PlacementValidator.validateMirror(m, levelSystem.getCurrentLevel(), others);
    }

    /**
     * Finds the player's mirror at a point, if there is one.
     * @param p the point on the grid
     * @return the mirror that is close enough to the point, or null
     */
    private Mirror mirrorAt(Point2D p) {
        double hitRadius = 14.0 / getScale();
        for (Mirror m : mirrors) {
            if (m.distanceTo(p) < hitRadius) {
                return m;
            }
        }
        return null;
    }

    /**
     * Gets every mirror in play: the ones the level starts with and the ones the player placed.
     * @return all the mirrors
     */
    private List<Mirror> allMirrors() {
        List<Mirror> all = new ArrayList<>(levelSystem.getCurrentLevel().getInitialMirrors());
        all.addAll(mirrors);
        return all;
    }

    /**
     * Called whenever something changes. Clears the old beam and redraws the screen.
     */
    private void changed() {
        toolBoxListView.refresh();
        beamPath = null;
        photon.setVisible(false);
        timeLabel.setText("Time : 0.00s");
        redraw();
    }

    /**
     * Updates the angle text and slider to match the laser's angle.
     */
    private void updateAngleDisplay() {
        angleLabel.setText(String.format("%.1f°", laserAngle));
        angleSlider.setValue(laserAngle);
    }

    /**
     * Sets the laser's angle back to the level's starting direction.
     */
    private void resetAngle() {
        Level level = levelSystem.getCurrentLevel();
        laserAngle = Math.toDegrees(Math.atan2(-level.getSourceDirY(), level.getSourceDirX()));

        if (laserAngle < 0) {
            laserAngle += 360;
        }
    }

    /**
     * Points the laser toward the mouse.
     * @param e the mouse event with the mouse position
     */
    private void aimLaser(MouseEvent e) {
        if (playButton.isDisable()) {
            return;
        }

        Level level = levelSystem.getCurrentLevel();
        double s = getScale();
        double dx = e.getX() / s - level.getSourceX();
        double dy = e.getY() / s - level.getSourceY();

        if (Math.hypot(dx, dy) < 1) {
            return;
        }

        laserAngle = Math.toDegrees(Math.atan2(-dy, dx));

        if (laserAngle < 0) {
            laserAngle += 360;
        }

        updateAngleDisplay();
        changed();
    }

    /**
     * Resets the screen for the current level: stops any beam, turns the buttons
     * back on, and updates the level label.
     */
    private void loadLevelUI() {
        if (animator != null) {
            animator.stop();
            animator = null;
        }

        playButton.setDisable(false);
        angleSlider.setDisable(false);
        nextButton.setDisable(!levelCompleted);
        levelLabel.setText("Level : " + levelSystem.getCurrentLevel().getLevelNumber());
        updateAngleDisplay();
        changed();
    }

    /**
     * Fires the laser. Calculates the beam's path and plays the animation.
     * @param e the button click event
     */
    @FXML
    void startLight(ActionEvent e) {
        loadLevelUI();

        Level level = levelSystem.getCurrentLevel();
        double s = getScale();
        Point2D start = new Point2D(level.getSourceX(), level.getSourceY());
        double radians = Math.toRadians(laserAngle);
        Point2D direction = new Point2D(Math.cos(radians), -Math.sin(radians));
        Point2D goal = new Point2D(level.getGoalX(), level.getGoalY());

        List<Point2D> fullPath = physicsEngine.simulate(start, direction, allMirrors(),
                level.getInitialBlocks(), level.getInitialObstacles(),
                level.getGridWidth(), level.getGridHeight());
        boolean blocked = physicsEngine.isWallHit();
        String bounceError = PlacementValidator.validateBounces(physicsEngine);

        // Position photon before showing it so it never flashes at (0, 0) on frame 1
        photon.setCenterX(start.getX() * s);
        photon.setCenterY(start.getY() * s);
        photon.setVisible(true);

        playButton.setDisable(true);
        angleSlider.setDisable(true);

        double speedScale = level.getGridWidth() / GameConstants.DEFAULT_GRID_SIZE;

        animator = new BeamAnimator(fullPath, level.getInitialBlocks(), goal, level.getGoalRad(),
                level.getGridWidth(), level.getGridHeight(), speedScale,
                new BeamAnimator.Listener() {

                    /**
                     * Called every frame. Moves the light dot to the tip of the beam and updates the timer.
                     * @param drawn the points of the beam drawn so far
                     * @param elapsed seconds since the beam started
                     */
                    @Override
                    public void onFrame(List<Point2D> drawn, double elapsed) {
                        beamPath = drawn;
                        Point2D head = drawn.get(drawn.size() - 1);
                        photon.setCenterX(head.getX() * s);
                        photon.setCenterY(head.getY() * s);
                        timeLabel.setText(String.format("Time : %.2fs", elapsed));
                        redraw();
                    }

                    /**
                     * Called when the beam stops. Shows whether the goal was reached, the beam
                     * was blocked, or it missed.
                     * @param goalReached true if the beam touched the goal
                     * @param elapsed total seconds the beam travelled
                     */
                    @Override
                    public void onFinished(boolean goalReached, double elapsed) {
                        playButton.setDisable(false);
                        angleSlider.setDisable(false);

                        if (goalReached) {
                            timeLabel.setText(String.format("Goal! %.2fs", elapsed));
                            levelCompleted = true;
                            nextButton.setDisable(false);
                            askNextLevel();
                        } else if (blocked) {
                            timeLabel.setText(String.format("Blocked %.2fs", elapsed));
                        } else if (bounceError != null) {
                            showMessage(bounceError);
                        } else {
                            timeLabel.setText(String.format("Missed %.2fs", elapsed));
                        }
                    }
                });

        animator.start();
    }

    /**
     * Removes all mirrors the player placed and resets the laser angle.
     * @param e the button click event
     */
    @FXML
    void resetArea(ActionEvent e) {
        mirrors.clear();
        resetAngle();
        loadLevelUI();
    }

    /**
     * Stops everything and goes back to the level select screen.
     * @param e the mouse event
     * @throws IOException if the level select screen cannot be loaded
     */
    @FXML
    void returnToLevelSelect(MouseEvent e) throws IOException {
        if (animator != null) {
            animator.stop();
        }
        if (ambientTimer != null) {
            ambientTimer.stop();
        }
        App.setRoot("LevelSelectWindow");
    }

    /**
     * Asks the player if they want to go to the next level.
     * @param e the button click event
     */
    @FXML
    void nextLevelAlert(ActionEvent e) {
        askNextLevel();
    }

    /**
     * Shows a Yes/No question about moving to the next level.
     * On the last level, it shows a congratulations message instead.
     */
    private void askNextLevel() {
        if (levelSystem.getCurrentIndex() >= levelSystem.getTotalLevels() - 1) {
            showMessage("Congratulations, you finished the last level!");
            return;
        }

        ButtonType yes = new ButtonType("Yes", ButtonBar.ButtonData.YES);
        ButtonType no = new ButtonType("No", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "Do you want to go to the next level?", yes, no);
        alert.setTitle("Level complete");
        alert.setHeaderText("Goal reached!");

        alert.resultProperty().addListener((observable, oldResult, newResult) -> {
            if (newResult == yes) {
                goToNextLevel();
            }
        });
        alert.show();
    }

    /**
     * Stops the animations and opens the next level.
     */
    private void goToNextLevel() {
        if (animator != null) {
            animator.stop();
        }
        if (ambientTimer != null) {
            ambientTimer.stop();
        }
        levelSystem.nextLevel();

        try {
            App.setRoot("GameWindow");
        } catch (IOException ex) {
            showMessage("Could not load the next level.");
        }
    }

    /**
     * Shows a small pop-up message.
     * @param message the text to show
     */
    private void showMessage(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.show();
    }

    /**
     * Draws a mirror as lines along its shape.
     * @param gc the tool used to draw on the canvas
     * @param m the mirror to draw
     */
    private void drawMirror(GraphicsContext gc, Mirror m) {
        List<Point2D> outline = m.getOutline();
        for (int i = 0; i < outline.size() - 1; i++) {
            gc.strokeLine(outline.get(i).getX(), outline.get(i).getY(),
                    outline.get(i + 1).getX(), outline.get(i + 1).getY());
        }
    }

    /**
     * Draws everything: the grid, blocks, walls, goal, laser, mirrors and beam.
     */
    private void redraw() {
        Level level = levelSystem.getCurrentLevel();
        double scale = getScale();
        double gridW = level.getGridWidth();
        double gridH = level.getGridHeight();

        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setFill(Color.LIGHTGRAY);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        gc.save();
        gc.scale(scale, scale);

        // Original white grid lines
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(1);
        for (double g = 0; g <= Math.max(gridW, gridH); g += GameConstants.GRID_LINE_SPACING) {
            if (g <= gridW) {
                gc.strokeLine(g, 0, g, gridH);
            }
            if (g <= gridH) {
                gc.strokeLine(0, g, gridW, g);
            }
        }

        // Original Water / Glass block colors
        gc.setLineWidth(2);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        for (ElementBlock block : level.getInitialBlocks()) {
            double bx = block.getPosition().getX() - block.getWidth() / 2.0;
            double by = block.getPosition().getY() - block.getHeight() / 2.0;
            boolean isWater = "Water".equalsIgnoreCase(block.getBlockType()) || block.getRefractiveIndex() < 1.4;

            gc.setFill(isWater ? Color.rgb(52, 152, 239, 0.42) : Color.rgb(185, 235, 245, 0.58));
            gc.setStroke(isWater ? Color.rgb(20, 95, 165, 0.9) : Color.rgb(80, 125, 145, 0.9));
            gc.fillRect(bx, by, block.getWidth(), block.getHeight());
            gc.strokeRect(bx, by, block.getWidth(), block.getHeight());

            gc.setFill(Color.rgb(15, 35, 55, 0.9));
            gc.fillText(String.format("n=%.2f", block.getRefractiveIndex()), bx + 8, by + 20);
        }

        // Original Obstacle colors
        gc.setFill(Color.web("#2d2f30"));
        gc.setStroke(Color.web("#5e5959"));
        gc.setLineWidth(2);
        for (Obstacle obs : level.getInitialObstacles()) {
            double ox = obs.getPosition().getX() - obs.getWidth() / 2.0;
            double oy = obs.getPosition().getY() - obs.getHeight() / 2.0;
            gc.fillRect(ox, oy, obs.getWidth(), obs.getHeight());
            gc.strokeRect(ox, oy, obs.getWidth(), obs.getHeight());
        }

        // Original solid LIMEGREEN goal with gentle pulsating radius
        double r = level.getGoalRad();
        double visualR = r * (1.0 + 0.12 * Math.sin(ambientTime * 4.0));
        gc.setFill(Color.LIMEGREEN);
        gc.fillOval(level.getGoalX() - visualR, level.getGoalY() - visualR, 2 * visualR, 2 * visualR);

        // Original RED laser source
        gc.setFill(Color.RED);
        gc.fillOval(level.getSourceX() - 12, level.getSourceY() - 12, 24, 24);

        // Original Preset (locked) mirrors
        gc.setLineCap(StrokeLineCap.ROUND);
        gc.setStroke(Color.DARKSLATEGRAY);
        gc.setLineWidth(6);
        for (Mirror m : level.getInitialMirrors()) {
            drawMirror(gc, m);
        }

        // Original Player-placed mirrors
        gc.setStroke(Color.GRAY);
        for (Mirror m : mirrors) {
            drawMirror(gc, m);
        }

        // Original Aiming guide and angle label colors
        if (beamPath == null) {
            double radians = Math.toRadians(laserAngle);
            double endX = level.getSourceX() + 70 * Math.cos(radians);
            double endY = level.getSourceY() - 70 * Math.sin(radians);
            gc.setStroke(Color.ORANGE);
            gc.setLineWidth(3);
            gc.strokeLine(level.getSourceX(), level.getSourceY(), endX, endY);

            double textX = Math.max(10, Math.min(level.getSourceX() + 20, gridW - 180));
            double textY = Math.max(30, Math.min(level.getSourceY() - 20, gridH - 10));
            gc.setFill(Color.BLACK);
            gc.setFont(new Font(24));
            gc.fillText(String.format("Angle: %.1f°", laserAngle), textX, textY);
        }

        // Classic solid RED laser beam with rounded bounce vertices
        if (beamPath != null && beamPath.size() > 1) {
            gc.setLineCap(StrokeLineCap.ROUND);
            gc.setLineJoin(StrokeLineJoin.ROUND);
            gc.setStroke(Color.RED);
            gc.setLineWidth(3);
            for (int i = 0; i < beamPath.size() - 1; i++) {
                Point2D a = beamPath.get(i);
                Point2D b = beamPath.get(i + 1);
                gc.strokeLine(a.getX(), a.getY(), b.getX(), b.getY());
            }
        }

        gc.restore();
    }
}