package carl.lightrace;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.input.MouseEvent;

/**
 * Controls the first screen of the game, where the player can start or read the guide.
 * @author carln
 */
public class LaunchWindow implements Initializable {

    /**
     * Runs when the screen opens. Nothing needs to be set up here.
     * @param url the location of the screen file (not used)
     * @param rb the screen's resources (not used)
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }

    /**
     * Goes to the level select screen.
     * @param mouseEvent the mouse click
     * @throws IOException if the level select screen cannot be loaded
     */
    public void enterLevels(MouseEvent mouseEvent) throws IOException {
        App.setRoot("LevelSelectWindow");
    }

    /**
     * Shows a pop-up that explains the controls.
     * @param e the button click event
     */
    @FXML
    void showGuide(ActionEvent e) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Guide");
        alert.setHeaderText("CONTROLS");
        alert.setContentText(
                "Left-click and drag the object from the toolbox to the grid to place it.\n\n"
                        + "Use the mouse wheel to rotate the object you've placed.\n\n"
                        + "Right-click the object to remove it from the grid.\n\n"
                        + "Click and drag on an empty spot of the grid, or use the Laser slider, to aim the laser.\n\n"
                        + "Press PLAY to fire the beam and reach the green goal.");
        alert.showAndWait();
    }

}
