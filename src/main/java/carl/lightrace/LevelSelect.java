package carl.lightrace;

import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import java.io.IOException;

public class LevelSelect {

    /** The button's text is the level number, so one handler serves every level button. */
    public void selectLevel(MouseEvent mouseEvent) throws IOException {
        Button clicked = (Button) mouseEvent.getSource();
        int levelIndex = Integer.parseInt(clicked.getText()) - 1;
        GameController.setLevel(levelIndex);
        App.setRoot("GameWindow");
    }
}
