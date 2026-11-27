package org.example;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;

public class Main extends Application {

    public static final double LARGEUR_ECRAN = 900;
    public static final double HAUTEUR_ECRAN = 520;

    private Stage stage;

    @Override
    public void start(Stage stage) {
        this.stage = stage;

        Canvas canvas = new Canvas(LARGEUR_ECRAN, HAUTEUR_ECRAN);
        GraphicsContext context = canvas.getGraphicsContext2D();

        Pane root = new Pane();
        root.getChildren().add(canvas);

        Scene scene = new Scene(root, LARGEUR_ECRAN, HAUTEUR_ECRAN);

        context.setFill(Color.hsb(205, 0.84, 1.0));
        context.fillRect(0, 0, LARGEUR_ECRAN, HAUTEUR_ECRAN);

        stage.setTitle("Gontrand le Flétan");
        stage.setResizable(false);
        stage.getIcons().add(new Image("/images/gontrand.png"));

        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}