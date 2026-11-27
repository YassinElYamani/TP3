package org.example;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;

public class MainJavaFX extends Application {

    public static final double LARGEUR_ECRAN = 900;
    public static final double HAUTEUR_ECRAN = 520;

    private Stage stage;

    @Override
    public void start(Stage stage) {
        this.stage = stage;

        // Surface sur laquelle le jeu sera dessiné.
        Canvas canvas = new Canvas(LARGEUR_ECRAN, HAUTEUR_ECRAN);
        GraphicsContext context = canvas.getGraphicsContext2D();

        Pane root = new Pane();
        root.getChildren().add(canvas);

        Scene scene = new Scene(root, LARGEUR_ECRAN, HAUTEUR_ECRAN);

        // Enregistre les touches enfoncées et relâchées.
        scene.setOnKeyPressed((e) -> {
            Input.setKeyPressed(e.getCode(), true);
        });

        scene.setOnKeyReleased((e) -> {
            Input.setKeyPressed(e.getCode(), false);
        });

        Partie partie = new Partie();

        AnimationTimer timer = new AnimationTimer() {

            private long dernierTemps = 0;

            @Override
            public void handle(long temps) {
                // Initialise le temps lors de la première image.
                if (dernierTemps == 0) {
                    dernierTemps = temps;
                }

                // Convertit le temps écoulé en secondes.
                double deltaTemps = (temps - dernierTemps) * 1e-9;

                // Actualise la logique avant de redessiner le jeu.
                partie.update(deltaTemps);
                partie.draw(context);

                dernierTemps = temps;
            }
        };

        stage.setTitle("Gontrand le Flétan");
        stage.setResizable(false);
        stage.getIcons().add(new Image("/images/gontrand.png"));

        stage.setScene(scene);
        stage.show();

        timer.start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}