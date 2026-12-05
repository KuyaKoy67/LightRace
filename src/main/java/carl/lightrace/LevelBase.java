package carl.lightrace;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;

public abstract class LevelBase implements Initializable {
    @FXML protected Canvas canvas;
    @FXML protected Circle photon;
    @FXML protected Label timeLabel;
    @FXML protected Label levelLabel;
    @FXML protected Button playButton;
    @FXML protected Button resetButton;
    @FXML protected Button returnButton;
    @FXML protected Button nextButton;
    @FXML protected Slider angleSlider;
    @FXML protected Label angleLabel;
    @FXML protected ListView<String> toolBoxListView;
    @FXML protected Rectangle mirror;
    @FXML protected Pane placementPane;

    private static final double SCALE = 350.0 / 600.0;
    private static final String mirrorTool = "StraightMirror";

    private Level level;
    private final PhysicsEngine physicsEngine = new PhysicsEngine();

    private final List<Mirror> mirrors = new ArrayList<>();
    private final List<Obstacle> walls = new ArrayList<>();
    private Mirror dragged;
    private Point2D grabOffset;

    private List<Point2D> beamPath = null;
    private BeamAnimator animator;
    private double laserAngle;
    private boolean levelCompleted = false;

    /** Each LevelN class supplies its own level data here. */
    protected abstract Level createLevel();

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
        level = createLevel();
        if (mirror != null) {
            placementPane.getChildren().remove(mirror);
        }

        // Every Rectangle whose fx:id starts with "obstacle" (obstacle, obstacle2, ...) becomes a wall.
        for (Node n : new ArrayList<>(placementPane.getChildren())) {
            if (n instanceof Rectangle && n.getId() != null && n.getId().startsWith("obstacle")) {
                Bounds b = n.getBoundsInParent();
                walls.add(new Obstacle(new Point2D((b.getMinX() + b.getWidth() / 2) / SCALE,
                        (b.getMinY() + b.getHeight() / 2) / SCALE), b.getWidth() / SCALE, b.getHeight() / SCALE));
                n.setMouseTransparent(true);
            }
        }

        toolBoxListView.getItems().add("Straight Mirror");
        toolBoxListView.setOnDragDetected(e -> {
            if (toolBoxListView.getSelectionModel().isEmpty()) {
                return;
            }
            Dragboard db = toolBoxListView.startDragAndDrop(TransferMode.COPY);
            ClipboardContent content = new ClipboardContent();
            content.putString(mirrorTool);
            db.setContent(content);
        });

        canvas.setOnDragOver(e -> e.acceptTransferModes(TransferMode.COPY));
        canvas.setOnDragDropped(e -> {
            placeMirror(e.getX() / SCALE, e.getY() / SCALE);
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
                grabOffset = hit.position.subtract(e.getX() / SCALE, e.getY() / SCALE);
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
            replace(dragged, new StraightMirror(pos, dragged.angle, dragged.length));
        });

        canvas.setOnMouseReleased(e -> dragged = null);
        canvas.setOnScroll(e -> {
            Mirror hit = mirrorAt(new Point2D(e.getX() / SCALE, e.getY() / SCALE));
            if (hit != null && !playButton.isDisable()) {
                double turn = Math.signum(e.getDeltaY()) * Math.toRadians(5);
                replace(hit, new StraightMirror(hit.position, hit.angle + turn, hit.length));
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

    private void placeMirror(double x, double y) {
        if (playButton.isDisable()) {
            return;
        }

        Mirror m = new StraightMirror(new Point2D(x, y), 0, 100);
        String error = PlacementValidator.validateToolAvailable(
                level, mirrorTool, mirrors.size());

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
        String error = PlacementValidator.validateMirror(m, level, others, List.of());

        if (error == null) {
            for (Obstacle wall : walls) {
                for (int i = 0; i <= 10; i++) {   // sample points along the mirror
                    Point2D p = m.getStart().add(m.getEnd().subtract(m.getStart()).multiply(i / 10.0));
                    if (Math.abs(p.getX() - wall.getPosition().getX()) <= wall.getWidth() / 2
                            && Math.abs(p.getY() - wall.getPosition().getY()) <= wall.getHeight() / 2) {
                        return "The mirror cannot overlap the obstacle.";
                    }
                }
            }
        }

        return error;
    }

    private Mirror mirrorAt(Point2D p) {
        for (Mirror m : mirrors) {
            Point2D a = m.getStart();
            Point2D ab = m.getEnd().subtract(a);
            double t = Math.max(0, Math.min(1, p.subtract(a).dotProduct(ab) / ab.dotProduct(ab)));

            if (p.distance(a.add(ab.multiply(t))) < 12) {
                return m;
            }
        }
        return null;
    }

    private List<Mirror> allMirrors() {
        List<Mirror> all = new ArrayList<>(level.getInitialMirrors());
        all.addAll(mirrors);
        return all;
    }

    private void changed() {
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
        laserAngle = Math.toDegrees(Math.atan2(-level.getSourceDirY(), level.getSourceDirX()));

        if (laserAngle < 0) {
            laserAngle += 360;
        }
    }

    private void aimLaser(MouseEvent e) {
        if (playButton.isDisable()) {
            return;
        }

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
        levelLabel.setText("Level : " + level.getLevelNumber());
        updateAngleDisplay();
        changed();
    }

    private List<Point2D> clipAtWall(List<Point2D> path) {
        if (walls.isEmpty()) {
            return path;
        }

        for (int i = 0; i < path.size() - 1; i++) {
            Point2D a = path.get(i);
            double len = a.distance(path.get(i + 1));

            if (len == 0) {
                continue;
            }

            Point2D dir = path.get(i + 1).subtract(a).multiply(1 / len);
            double t = Double.POSITIVE_INFINITY;   // nearest wall along this segment
            for (Obstacle wall : walls) {
                t = Math.min(t, wall.intersect(a, dir));
            }

            if (t < len) {
                List<Point2D> clipped = new ArrayList<>(path.subList(0, i + 1));
                clipped.add(a.add(dir.multiply(t)));
                return clipped;
            }
        }

        return path;
    }

    @FXML
    void startLight(ActionEvent e) {
        loadLevelUI();

        Point2D start = new Point2D(level.getSourceX(), level.getSourceY());
        double radians = Math.toRadians(laserAngle);
        Point2D direction = new Point2D(Math.cos(radians), -Math.sin(radians));
        Point2D goal = new Point2D(level.getGoalX(), level.getGoalY());

        List<Point2D> simulated = physicsEngine.simulate(start, direction, allMirrors(), level.getInitialBlocks());
        List<Point2D> fullPath = clipAtWall(simulated);
        boolean blocked = fullPath != simulated;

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
                    public void onFinished(boolean goalReached, boolean outOfBounds, double elapsed) {
                        playButton.setDisable(false);
                        angleSlider.setDisable(false);

                        if (goalReached) {
                            timeLabel.setText(String.format("Goal! %.2fs", elapsed));
                            levelCompleted = true;
                            LevelSystem.completeLevel(level.getLevelNumber());
                            nextButton.setDisable(false);
                            askNextLevel();
                        } else if (blocked) {
                            timeLabel.setText(String.format("Blocked %.2fs", elapsed));
                        } else if (bounceError != null) {
                            showMessage(bounceError);
                        } else if (outOfBounds) {
                            timeLabel.setText(String.format("Out of bounds %.2fs", elapsed));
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
        if (LevelSystem.nextScreen(level.getLevelNumber()) == null) {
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

        try {
            App.setRoot(LevelSystem.nextScreen(level.getLevelNumber()));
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

    private void redraw() {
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

        double r = level.getGoalRad();
        gc.setFill(Color.LIMEGREEN);
        gc.fillOval(level.getGoalX() - r, level.getGoalY() - r, 2 * r, 2 * r);
        gc.setFill(Color.RED);
        gc.fillOval(level.getSourceX() - 12, level.getSourceY() - 12, 24, 24);

        gc.setStroke(Color.GRAY);
        gc.setLineWidth(6);

        for (Mirror m : allMirrors()) {
            gc.strokeLine(m.getStart().getX(), m.getStart().getY(), m.getEnd().getX(), m.getEnd().getY());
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