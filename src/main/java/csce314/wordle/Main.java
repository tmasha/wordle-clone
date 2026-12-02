package csce314.wordle;

import javafx.application.Application;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.DoubleBinding;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {
    // the size the layout was designed at; the window starts at this size
    static final double WIDTH = 560;
    static final double HEIGHT = 860;

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("UI.fxml"));
        Parent root = fxmlLoader.load(); // this also runs Controller.initialize()
        Controller controller = fxmlLoader.getController();

        Scene scene = new Scene(root, WIDTH, HEIGHT);
        controller.setScene(scene);

        // Scale the game to fit the window. It stays centered and keeps its proportions,
        // so resizing or maximizing never leaves things off-center or cut off.
        Region content = (Region) fxmlLoader.getNamespace().get("content");
        DoubleBinding scale = Bindings.createDoubleBinding(
                () -> Math.max(0.4, Math.min(scene.getWidth() / WIDTH, scene.getHeight() / HEIGHT)),
                scene.widthProperty(), scene.heightProperty());
        content.scaleXProperty().bind(scale);
        content.scaleYProperty().bind(scale);
        Region statsCard = (Region) fxmlLoader.getNamespace().get("statsCard");
        statsCard.scaleXProperty().bind(scale);
        statsCard.scaleYProperty().bind(scale);

        stage.setTitle("Wordle");
        stage.setScene(scene);
        stage.setMinWidth(300);
        stage.setMinHeight(460);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
