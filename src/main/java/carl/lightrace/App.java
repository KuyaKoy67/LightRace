package carl.lightrace;

import javafx.animation.FadeTransition;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;

/**
 * Starts the Light Race program and shows the first window.
 * It also handles switching from one screen to another.
 */
public class App extends Application {

    private static Scene scene;
    private static StackPane container;

    /**
     * Runs when the program opens. Builds the window and shows the launch screen.
     *
     * @param stage the main window of the program
     * @throws IOException if the launch screen file cannot be loaded
     */
    @Override
    public void start(Stage stage) throws IOException {
        container = new StackPane(loadFXML("LaunchWindow"));
        scene = new Scene(container, 740, 640);
        scene.getStylesheets().add(App.class.getResource("/styles.css").toExternalForm());
        stage.setScene(scene);
        stage.setResizable(false);
        stage.setTitle("Light Race");
        stage.show();
    }

    /**
     * Switches to a new screen. The old screen fades out while the new one
     * sits underneath it.
     *
     * @param fxml the name of the screen file, without ".fxml"
     * @throws IOException if the screen file cannot be loaded
     */
    static void setRoot(String fxml) throws IOException {
        Parent newRoot = loadFXML(fxml);
        Parent oldRoot = (Parent) container.getChildren().get(container.getChildren().size() - 1);

        oldRoot.setDisable(true);
        container.getChildren().add(0, newRoot);

        FadeTransition fadeOut = new FadeTransition(Duration.millis(500), oldRoot);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);
        fadeOut.setOnFinished(e -> container.getChildren().remove(oldRoot));
        fadeOut.play();
    }

    /**
     * Loads a screen from its FXML file.
     *
     * @param fxml the name of the screen file, without ".fxml"
     * @return the loaded screen
     * @throws IOException if the file cannot be loaded
     */
    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("/" + fxml + ".fxml"));
        return fxmlLoader.load();
    }

    /**
     * The starting point of the program.
     *
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {
        launch();
    }
}
