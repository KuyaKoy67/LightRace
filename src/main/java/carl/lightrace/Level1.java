package carl.lightrace;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.Node;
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
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class Level1 implements Initializable {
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

    private static final double SCALE = 350.0 / 600.0;
    private static final String STRAIGHT_TOOL = "StraightMirror";
    private static final String CURVED_TOOL = "CurvedMirror";
    private static final String STRAIGHT_NAME = "Straight Mirror";
    private static final String CURVED_NAME = "Curved Mirror";
    private static final double MIRROR_LENGTH = 100.0;
    private static final double CURVE_RADIUS = 80.0;

    private static final LevelSystem levelSystem = new LevelSystem();
    private final PhysicsEngine physicsEngine = new PhysicsEngine();

    private final List<Mirror> mirrors = new ArrayList<>();
    private Mirror dragged;
    private Point2D grabOffset;

    private List<Point2D> beamPath = null;
    private BeamAnimator animator;
    private double laserAngle;
    private boolean levelCompleted = false;

    public static void setLevel(int index) {
        levelSystem.setCurrentLevelIndex(index);
    }

    public void enterPlayButton(MouseEvent mouseEvent) throws IOException {
        playButton.setStyle("-fx-background-color: #b9f0c3");
    }

    public void exitPlayButton(MouseEvent mouseEvent) throws IOException {
        playButton.setStyle("-fx-background-color: #76d166");
    }

    public void enterResetButton(MouseEvent mouseEvent) throws IOException {
        resetButton.setStyle("-fx-background-color: #e66060");
    }

    public void exitResetButton(MouseEvent mouseEvent) throws IOException {
        resetButton.setStyle("-fx-background-color: #e33030");
    }

    public void enterReturnButton(MouseEvent mouseEvent) throws IOException {
        returnButton.setStyle("-fx-background-color: #afd8f0");
    }

    public void exitReturnButton(MouseEvent mouseEvent) throws IOException {
        returnButton.setStyle("-fx-background-color: #82a7dc");
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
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
            placeMirror(e.getDragboard().getString(), e.getX() / SCALE, e.getY() / SCALE);
            e.setDropCompleted(true);
        });

        canvas.setOnMousePressed(e -> {
            if (playButton.isDisable()) {
                return;
            }
            Mirror hit = mirrorAt(new Point2D(e.getX() / SCALE, e.getY() / SCALE));
            if (e.getButton() == MouseButton.SECONDARY) {
                if (hit != null) {
                    mirrors.remove(hit);
                    changed();
                }
            } else if (hit != null) {
                dragged = hit;
                grabOffset = hit.getPosition().subtract(e.getX() / SCALE, e.getY() / SCALE);
            } else {
                aimLaser(e);
            }
        });

        canvas.setOnMouseDragged(e -> {
            if (dragged == null) {
                aimLaser(e);
                return;
            }
            Point2D pos = new Point2D(e.getX() / SCALE, e.getY() / SCALE).add(grabOffset);
            replace(dragged, dragged.copy(pos, dragged.getAngle()));
        });

        canvas.setOnMouseReleased(e -> dragged = null);
        canvas.setOnScroll(e -> {
            Mirror hit = mirrorAt(new Point2D(e.getX() / SCALE, e.getY() / SCALE));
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

        resetAngle();
        loadLevelUI();
    }

    private String toolKey(String displayName) {
        return CURVED_NAME.equals(displayName) ? CURVED_TOOL : STRAIGHT_TOOL;
    }

    private int placedCount(String tool) {
        int count = 0;
        for (Mirror m : mirrors) {
            if (tool.equals(toolOf(m))) {
                count++;
            }
        }
        return count;
    }

    private String toolOf(Mirror m) {
        return m instanceof CurvedMirror ? CURVED_TOOL : STRAIGHT_TOOL;
    }

    private void syncToolbox() {
        toolBoxListView.getItems().clear();
        Level level = levelSystem.getCurrentLevel();
        if (level.getAvailableTools().containsKey(STRAIGHT_TOOL)) {
            toolBoxListView.getItems().add(STRAIGHT_NAME);
        }
        if (level.getAvailableTools().containsKey(CURVED_TOOL)) {
            toolBoxListView.getItems().add(CURVED_NAME);
        }

        // Show what the object looks like and how many are left, instead of its name.
        toolBoxListView.setCellFactory(list -> new ListCell<>() {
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
                    QuadCurve curve = new QuadCurve(0, 14, 30, -6, 60, 14);   // looks like the curved mirror
                    curve.setFill(Color.TRANSPARENT);
                    curve.setStroke(Color.GRAY);
                    curve.setStrokeWidth(6);
                    icon = curve;
                } else {
                    Line line = new Line(0, 0, 60, 0);                        // looks like the straight mirror
                    line.setStroke(Color.GRAY);
                    line.setStrokeWidth(6);
                    icon = line;
                }

                Label count = new Label("\u00d7 " + left);
                count.setFont(Font.font("Arial", FontWeight.BOLD, 20));
                count.setTextFill(Color.BLACK);

                HBox box = new HBox(14, icon, count);
                box.setAlignment(Pos.CENTER_LEFT);
                box.setOpacity(left == 0 ? 0.4 : 1.0);       // dim when none are left

                setText(null);
                setGraphic(box);
            }
        });
    }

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

    private String placementError(Mirror m, Mirror ignore) {
        List<Mirror> others = new ArrayList<>(mirrors);
        others.remove(ignore);
        return PlacementValidator.validateMirror(m, levelSystem.getCurrentLevel(), others);
    }

    private Mirror mirrorAt(Point2D p) {
        for (Mirror m : mirrors) {
            if (m.distanceTo(p) < 12) {
                return m;
            }
        }
        return null;
    }

    private List<Mirror> allMirrors() {
        List<Mirror> all = new ArrayList<>(levelSystem.getCurrentLevel().getInitialMirrors());
        all.addAll(mirrors);
        return all;
    }

    private void changed() {
        toolBoxListView.refresh();   // update the "how many left" count
        beamPath = null;
        photon.setVisible(false);
        timeLabel.setText("Time : 0.00s");
        redraw();
    }

    private void updateAngleDisplay() {
        angleLabel.setText(String.format("%.1f°", laserAngle));
        angleSlider.setValue(laserAngle);
    }

    private void resetAngle() {
        Level level = levelSystem.getCurrentLevel();
        laserAngle = Math.toDegrees(Math.atan2(-level.getSourceDirY(), level.getSourceDirX()));

        if (laserAngle < 0) {
            laserAngle += 360;
        }
    }

    private void aimLaser(MouseEvent e) {
        if (playButton.isDisable()) {
            return;
        }

        Level level = levelSystem.getCurrentLevel();
        double dx = e.getX() / SCALE - level.getSourceX();
        double dy = e.getY() / SCALE - level.getSourceY();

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

    @FXML
    void startLight(ActionEvent e) {
        loadLevelUI();

        Level level = levelSystem.getCurrentLevel();
        Point2D start = new Point2D(level.getSourceX(), level.getSourceY());
        double radians = Math.toRadians(laserAngle);
        Point2D direction = new Point2D(Math.cos(radians), -Math.sin(radians));
        Point2D goal = new Point2D(level.getGoalX(), level.getGoalY());

        List<Point2D> fullPath = physicsEngine.simulate(start, direction, allMirrors(),
                level.getInitialBlocks(), level.getInitialObstacles());
        boolean blocked = physicsEngine.isWallHit();

        String bounceError = PlacementValidator.validateBounces(physicsEngine);

        playButton.setDisable(true);
        angleSlider.setDisable(true);
        photon.setVisible(true);

        animator = new BeamAnimator(fullPath, level.getInitialBlocks(), goal, level.getGoalRad(),
                new BeamAnimator.Listener() {
                    @Override
                    public void onFrame(List<Point2D> drawn, double elapsed) {
                        beamPath = drawn;
                        Point2D head = drawn.get(drawn.size() - 1);
                        photon.setCenterX(head.getX() * SCALE);
                        photon.setCenterY(head.getY() * SCALE);
                        timeLabel.setText(String.format("Time : %.2fs", elapsed));
                        redraw();
                    }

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

    @FXML
    void resetArea(ActionEvent e) {
        mirrors.clear();
        resetAngle();
        loadLevelUI();
    }

    @FXML
    void returnToLevelSelect(MouseEvent e) throws IOException {
        if (animator != null) {
            animator.stop();
        }
        App.setRoot("LevelSelectWindow");
    }

    public void enterNextButton(MouseEvent mouseEvent) throws IOException {
        nextButton.setStyle("-fx-background-color: #6fa3d8");
    }

    public void exitNextButton(MouseEvent mouseEvent) throws IOException {
        nextButton.setStyle("-fx-background-color: #4A7FB5");
    }

    @FXML
    void nextLevelAlert(ActionEvent e) {
        askNextLevel();
    }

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

    private void goToNextLevel() {
        if (animator != null) {
            animator.stop();
        }
        levelSystem.nextLevel();

        try {
            App.setRoot("Level1");
        } catch (IOException ex) {
            showMessage("Could not load the next level.");
        }
    }

    private void showMessage(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.show();
    }

    private void drawMirror(GraphicsContext gc, Mirror m) {
        List<Point2D> outline = m.getOutline();
        for (int i = 0; i < outline.size() - 1; i++) {
            gc.strokeLine(outline.get(i).getX(), outline.get(i).getY(),
                    outline.get(i + 1).getX(), outline.get(i + 1).getY());
        }
    }

    private void redraw() {
        Level level = levelSystem.getCurrentLevel();
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setFill(Color.LIGHTGRAY);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        gc.save();
        gc.scale(SCALE, SCALE);

        gc.setStroke(Color.WHITE);
        gc.setLineWidth(1);

        for (double g = 0; g <= 600; g += 50) {
            gc.strokeLine(g, 0, g, 600);
            gc.strokeLine(0, g, 600, g);
        }

        // Draw refractive element blocks (Water / Glass)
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

        gc.setFill(Color.web("#2d2f30"));
        gc.setStroke(Color.web("#5e5959"));
        gc.setLineWidth(2);
        for (Obstacle obs : level.getInitialObstacles()) {
            double ox = obs.getPosition().getX() - obs.getWidth() / 2.0;
            double oy = obs.getPosition().getY() - obs.getHeight() / 2.0;
            gc.fillRect(ox, oy, obs.getWidth(), obs.getHeight());
            gc.strokeRect(ox, oy, obs.getWidth(), obs.getHeight());
        }

        double r = level.getGoalRad();
        gc.setFill(Color.LIMEGREEN);
        gc.fillOval(level.getGoalX() - r, level.getGoalY() - r, 2 * r, 2 * r);
        gc.setFill(Color.RED);
        gc.fillOval(level.getSourceX() - 12, level.getSourceY() - 12, 24, 24);

        // Preset (locked) mirrors
        gc.setStroke(Color.DARKSLATEGRAY);
        gc.setLineWidth(6);
        for (Mirror m : level.getInitialMirrors()) {
            drawMirror(gc, m);
        }

        // Player-placed mirrors
        gc.setStroke(Color.GRAY);
        for (Mirror m : mirrors) {
            drawMirror(gc, m);
        }

        if (beamPath == null) {
            double radians = Math.toRadians(laserAngle);
            double endX = level.getSourceX() + 70 * Math.cos(radians);
            double endY = level.getSourceY() - 70 * Math.sin(radians);
            gc.setStroke(Color.ORANGE);
            gc.setLineWidth(3);
            gc.strokeLine(level.getSourceX(), level.getSourceY(), endX, endY);

            double textX = Math.max(10, Math.min(level.getSourceX() + 20, 420));
            double textY = Math.max(30, Math.min(level.getSourceY() - 20, 590));
            gc.setFill(Color.BLACK);
            gc.setFont(new Font(24));
            gc.fillText(String.format("Angle: %.1f°", laserAngle), textX, textY);
        }

        if (beamPath != null) {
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