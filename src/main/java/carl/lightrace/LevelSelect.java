package carl.lightrace;

import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import java.io.IOException;

/**
 * Controls the level select screen.
 */
public class LevelSelect {

    /**
     * Opens the level whose button was clicked. The button's text is the
     * level number, so one method works for every level button.
     *
     * @param mouseEvent the mouse click on a level button
     * @throws IOException if the game screen cannot be loaded
     */
    public void selectLevel(MouseEvent mouseEvent) throws IOException {
        Button clicked = (Button) mouseEvent.getSource();
        int levelIndex = Integer.parseInt(clicked.getText()) - 1;
        GameController.setLevel(levelIndex);
        App.setRoot("GameWindow");
    }
}
