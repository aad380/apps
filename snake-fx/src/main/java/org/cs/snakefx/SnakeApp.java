package org.cs.snakefx;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class SnakeApp extends Application {

    private Scene scene;
    private GamePane gamePane;
    private AboutPane aboutPane;

    @Override
    public void start(Stage stage) {
        gamePane = new GamePane(this::showAbout);
        aboutPane = new AboutPane(this::showGame);
        scene = new Scene(gamePane, 640, 460);
        stage.setTitle("Snake");
        stage.setScene(scene);
        stage.show();
        gamePane.requestFocus();
    }

    private void showAbout() {
        scene.setRoot(aboutPane);
    }

    private void showGame() {
        scene.setRoot(gamePane);
        // the game listens to keys, so it has to have the focus
        gamePane.requestFocus();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
