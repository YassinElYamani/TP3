package org.example;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Background;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;

import java.util.Random;

public class MainJavaFX extends Application {

    public static final double LARGEUR_ECRAN = 900;
    public static final double HAUTEUR_ECRAN = 520;

    private Stage stage;
    private Scene sceneAccueil;
    private Scene sceneJeu;

    private Canvas canvas;
    private GraphicsContext context;

    private Partie partie;
    private Random random = new Random();

    @Override
    public void start(Stage stage) {
        this.stage = stage;

        creerSceneAccueil();
        creerSceneJeu();

        //icone et titre fenêtre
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
                //Mettre le temps en secondes
                double deltaTemps = (temps - dernierTemps) * 1e-9;

                //Mettre a jour la logique et l'affichage seulement durant une partie
                if (partie != null) {
                    partie.update(deltaTemps);
                    partie.draw(context);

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

        // Place le logo et les boutons les uns sous les autres.
        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);
        root.setBackground(Background.fill(Color.web("#2A7FFF")));

        ImageView logo = new ImageView(
                new Image("/images/logo.png")
        );

        logo.setFitHeight(440);
        logo.setPreserveRatio(true);

        Button boutonJouer = new Button("Jouer!");
        Button boutonInfos = new Button("Infos");

        boutonJouer.setOnAction((e) -> {
            commencerPartie();
        });

        boutonInfos.setOnAction((e) -> {
            afficherInfos();
        });

        // Place les deux boutons côte à côte.
        HBox boutons = new HBox(10);
        boutons.setAlignment(Pos.CENTER);

        boutons.getChildren().add(boutonJouer);
        boutons.getChildren().add(boutonInfos);

        root.getChildren().add(logo);
        root.getChildren().add(boutons);

        sceneAccueil = new Scene(
                root, LARGEUR_ECRAN, HAUTEUR_ECRAN
        );

        sceneAccueil.setOnKeyPressed((e) -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                stage.close();
            }
        });
    }

    private void afficherInfos() {

        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #2A7FFF;");

        Label titre = new Label("Gontrand le Flétan");
        titre.setFont(new Font(42));

        // Choisit un poisson différent au hasard à chaque ouverture.
        int numeroPoisson = random.nextInt(5) + 1;

        ImageView poisson = new ImageView(
                new Image("/images/poisson" + numeroPoisson + ".png")
        );

        poisson.setFitHeight(150);
        poisson.setPreserveRatio(true);

        Label yassin = new Label("Par Yassin El Yamani");
        yassin.setFont(new Font(26));

        Label malik = new Label("et Malik Kacem");
        malik.setFont(new Font(26));

        Label description = new Label(
                "Travail remis à Raouf dans le cadre du cours "
                        + "420-SF3-RE - Développement d'applications dans "
                        + "un environnement graphique, groupe 00004, "
                        + "au Collège de Bois-de-Boulogne. "
                        + "Graphismes adaptés de game-icons.net et openclipart.org."
        );

        // Permet au texte de s'afficher sur plusieurs lignes.
        description.setFont(new Font(13));
        description.setMaxWidth(650);
        description.setWrapText(true);

        Button boutonRetour = new Button("Retour");

        boutonRetour.setOnAction((e) -> {
            afficherAccueil();
        });

        root.getChildren().add(titre);
        root.getChildren().add(poisson);
        root.getChildren().add(yassin);
        root.getChildren().add(malik);
        root.getChildren().add(description);
        root.getChildren().add(boutonRetour);

        Scene sceneInfos = new Scene(
                root, LARGEUR_ECRAN, HAUTEUR_ECRAN
        );

        // Escape permet également de retourner à l'accueil.
        sceneInfos.setOnKeyPressed((e) -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                afficherAccueil();
            }
        });

        stage.setScene(sceneInfos);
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

        sceneJeu.setOnKeyPressed((e) -> {

            if (e.getCode() == KeyCode.ESCAPE) {
                afficherAccueil();
            } else {
                Input.setKeyPressed(e.getCode(), true);
            }
        });

        sceneJeu.setOnKeyReleased((e) -> {
            Input.setKeyPressed(e.getCode(), false);
        });
    }

    private void commencerPartie() {

        // Crée une nouvelle partie à chaque lancement du jeu.
        Input.vider();
        partie = new Partie();

        stage.setScene(sceneJeu);
        canvas.requestFocus();
    }

    private void afficherAccueil() {

        partie = null;
        Input.vider();

        stage.setScene(sceneAccueil);
    }

    public static void main(String[] args) {
        launch(args);
    }
}