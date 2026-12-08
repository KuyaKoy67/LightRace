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
import static javafx.application.Application.launch;

/**
 * JavaFX App
 */
public class App extends Application {

    private static Scene scene;
    private static StackPane container;
    private static boolean transitioning = false;

    @Override
    public void start(Stage stage) throws IOException {
        container = new StackPane(loadFXML("LaunchWindow"));
        scene = new Scene(container, 525, 450);
        scene.getStylesheets().add(App.class.getResource("/styles.css").toExternalForm());
        stage.setScene(scene);
        stage.setTitle("Light Race");
        stage.show();
    }

    static void setRoot(String fxml) throws IOException {
        if (transitioning) {
            return; // a screen change is already running, ignore spam clicks
        }

        Parent newRoot = loadFXML(fxml);   // load first so a failed load can't leave the flag stuck
        transitioning = true;

        Parent oldRoot = (Parent) container.getChildren().get(container.getChildren().size() - 1);

        oldRoot.setDisable(true);
        container.getChildren().add(0, newRoot);

        FadeTransition fadeOut = new FadeTransition(Duration.millis(500), oldRoot);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);
        fadeOut.setOnFinished(e -> {
            container.getChildren().remove(oldRoot);
            transitioning = false;
        });
        fadeOut.play();
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("/" + fxml + ".fxml"));
        return fxmlLoader.load();
    }

    public static void main(String[] args) {
        launch();
    }
}