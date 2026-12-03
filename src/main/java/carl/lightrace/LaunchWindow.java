/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package carl.lightrace;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;

/**
 * FXML Controller class
 *
 * @author carln
 */
public class LaunchWindow implements Initializable {

    @FXML private Button startButton;
    @FXML private Button infoButton;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }

    public void enterLevels(MouseEvent mouseEvent) throws IOException {
        App.setRoot("LevelSelectWindow");
    }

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

    public void enterInfoButton(MouseEvent mouseEvent) throws IOException {
        infoButton.setStyle("-fx-background-color: #6fa3d8; -fx-background-radius: 50em;");
    }

    public void exitInfoButton(MouseEvent mouseEvent) throws IOException {
        infoButton.setStyle("-fx-background-color: #4A7FB5; -fx-background-radius: 50em;");
    }

    public void enterStartButton(MouseEvent mouseEvent) throws IOException {
        startButton.setStyle("-fx-background-color: #6fa3d8");
    }

    public void exitStartButton(MouseEvent mouseEvent) throws IOException {
        startButton.setStyle("-fx-background-color: #4A7FB5");
    }

}