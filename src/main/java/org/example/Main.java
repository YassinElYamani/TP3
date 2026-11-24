package org.example;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage stage) {
        stage.setScene(new Scene(new Pane(), 640, 480));
        stage.setTitle("TP3");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
