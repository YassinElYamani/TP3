package org.example;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;

public class MainJavaFX extends Application {

    public static final double LARGEUR_ECRAN = 900;
    public static final double HAUTEUR_ECRAN = 520;

    private Stage stage;

    private Scene sceneAccueil;
    private Scene sceneJeu;

    private Canvas canvas;
    private GraphicsContext context;

    private Partie partie;

    @Override
    public void start(Stage stage) {
        this.stage = stage;

        creerSceneAccueil();
        creerSceneJeu();

        stage.setTitle("Gontrand le Flétan");
        stage.setResizable(false);
        stage.getIcons().add(new Image("/images/gontrand.png"));

        afficherAccueil();
        stage.show();

        AnimationTimer timer = new AnimationTimer() {

            private long dernierTemps = 0;

            @Override
            public void handle(long temps) {

                if (dernierTemps == 0) {
                    dernierTemps = temps;
                }

                double deltaTemps = (temps - dernierTemps) * 1e-9;

                // Actualise le jeu seulement lorsqu'une partie existe.
                if (partie != null) {

                    partie.update(deltaTemps);
                    partie.draw(context);

                    // Retourne à l'accueil après la fin de partie.
                    if (partie.estTerminee()) {
                        afficherAccueil();
                    }
                }

                dernierTemps = temps;
            }
        };

        timer.start();
    }

    private void creerSceneAccueil() {

        // Accueil temporaire en attendant la création du menu complet.
        Pane root = new Pane();

        Button boutonJouer = new Button("Jouer !");
        boutonJouer.setPrefWidth(100);
        boutonJouer.setLayoutX(400);
        boutonJouer.setLayoutY(240);

        boutonJouer.setOnAction((e) -> {
            commencerPartie();
        });

        root.getChildren().add(boutonJouer);

        sceneAccueil = new Scene(
                root, LARGEUR_ECRAN, HAUTEUR_ECRAN
        );
    }

    private void creerSceneJeu() {

        canvas = new Canvas(LARGEUR_ECRAN, HAUTEUR_ECRAN);
        context = canvas.getGraphicsContext2D();

        canvas.setFocusTraversable(true);

        Pane root = new Pane();
        root.getChildren().add(canvas);

        sceneJeu = new Scene(
                root, LARGEUR_ECRAN, HAUTEUR_ECRAN
        );

        // Enregistre les touches enfoncées et relâchées.
        sceneJeu.setOnKeyPressed((e) -> {
            Input.setKeyPressed(e.getCode(), true);
        });

        sceneJeu.setOnKeyReleased((e) -> {
            Input.setKeyPressed(e.getCode(), false);
        });
    }

    private void commencerPartie() {

        // Crée une nouvelle partie chaque fois qu'on clique sur Jouer.
        Input.vider();
        partie = new Partie();

        stage.setScene(sceneJeu);
        canvas.requestFocus();
    }

    private void afficherAccueil() {

        // Retire la partie terminée et réinitialise le clavier.
        partie = null;
        Input.vider();

        stage.setScene(sceneAccueil);
    }

    public static void main(String[] args) {
        launch(args);
    }
}