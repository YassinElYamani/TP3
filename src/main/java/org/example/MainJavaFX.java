package org.example;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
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

        // Fond bleu temporaire pour tester le jeu.
        context.setFill(Color.hsb(205, 0.84, 1.0));
        context.fillRect(0, 0, LARGEUR_ECRAN, HAUTEUR_ECRAN);

        Camera camera = new Camera();
        Joueur joueur = new Joueur();

        joueur.draw(context, camera);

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