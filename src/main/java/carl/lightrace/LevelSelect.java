package carl.lightrace;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;

public class LevelSelect implements Initializable {
    @FXML private Label levelLabel;

    @FXML private Button lvl1Button;
    @FXML private Button lvl2Button;
    @FXML private Button lvl3Button;
    @FXML private Button lvl4Button;
    @FXML private Button lvl5Button;
    @FXML private Button lvl6Button;
    @FXML private Button lvl7Button;
    @FXML private Button lvl8Button;
    @FXML private Button lvl9Button;
    @FXML private Button lvl10Button;

    /** Dims and disables the buttons of levels that aren't unlocked yet. */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        List<Button> buttons = List.of(lvl1Button, lvl2Button, lvl3Button, lvl4Button, lvl5Button, lvl6Button, lvl7Button, lvl8Button, lvl9Button, lvl10Button);
        for (int i = 0; i < buttons.size(); i++) {
            boolean locked = !LevelSystem.isUnlocked(i + 1);
            buttons.get(i).setDisable(locked);
            buttons.get(i).setOpacity(locked ? 0.4 : 1.0);
        }
    }

    public void enterLevels(MouseEvent mouseEvent) throws IOException {
        Button clicked = (Button) mouseEvent.getSource();
        int number = Integer.parseInt(clicked.getText());
        String screen = LevelSystem.screenAt(number);
        if (screen != null && LevelSystem.isUnlocked(number)) {
            App.setRoot(screen);
        }
    }

    public void enterButton1(MouseEvent mouseEvent) {
        lvl1Button.setStyle("-fx-background-color: #6fa3d8");
    }

    public void exitButton1(MouseEvent mouseEvent) {
        lvl1Button.setStyle("-fx-background-color: #4A7FB5");
    }

    public void enterButton2(MouseEvent mouseEvent) {
        lvl2Button.setStyle("-fx-background-color: #6fa3d8");
    }

    public void exitButton2(MouseEvent mouseEvent) {
        lvl2Button.setStyle("-fx-background-color: #4A7FB5");
    }

    public void enterButton3(MouseEvent mouseEvent) {
        lvl3Button.setStyle("-fx-background-color: #6fa3d8");
    }

    public void exitButton3(MouseEvent mouseEvent) {
        lvl3Button.setStyle("-fx-background-color: #4A7FB5");
    }

    public void enterButton4(MouseEvent mouseEvent) {
        lvl4Button.setStyle("-fx-background-color: #6fa3d8");
    }

    public void exitButton4(MouseEvent mouseEvent) {
        lvl4Button.setStyle("-fx-background-color: #4A7FB5");
    }

    public void enterButton5(MouseEvent mouseEvent) {
        lvl5Button.setStyle("-fx-background-color: #6fa3d8");
    }

    public void exitButton5(MouseEvent mouseEvent) {
        lvl5Button.setStyle("-fx-background-color: #4A7FB5");
    }

    public void enterButton6(MouseEvent mouseEvent) {
        lvl6Button.setStyle("-fx-background-color: #6fa3d8");
    }

    public void exitButton6(MouseEvent mouseEvent) {
        lvl6Button.setStyle("-fx-background-color: #4A7FB5");
    }

    public void enterButton7(MouseEvent mouseEvent) {
        lvl7Button.setStyle("-fx-background-color: #6fa3d8");
    }

    public void exitButton7(MouseEvent mouseEvent) {
        lvl7Button.setStyle("-fx-background-color: #4A7FB5");
    }

    public void enterButton8(MouseEvent mouseEvent) {
        lvl8Button.setStyle("-fx-background-color: #6fa3d8");
    }

    public void exitButton8(MouseEvent mouseEvent) {
        lvl8Button.setStyle("-fx-background-color: #4A7FB5");
    }

    public void enterButton9(MouseEvent mouseEvent) {
        lvl9Button.setStyle("-fx-background-color: #6fa3d8");
    }

    public void exitButton9(MouseEvent mouseEvent) {
        lvl9Button.setStyle("-fx-background-color: #4A7FB5");
    }

    public void enterButton10(MouseEvent mouseEvent) {
        lvl10Button.setStyle("-fx-background-color: #6fa3d8");
    }

    public void exitButton10(MouseEvent mouseEvent) {
        lvl10Button.setStyle("-fx-background-color: #4A7FB5");
    }

}