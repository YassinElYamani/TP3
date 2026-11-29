package org.example;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.input.KeyCode;
import javafx.scene.image.Image;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

import java.util.ArrayList;
import java.util.Random;

public class Partie {

    public static final double LARGEUR_NIVEAU =
            MainJavaFX.LARGEUR_ECRAN * 8;

    private Joueur joueur;
    private Camera camera;

    private Random random = new Random();
    private ArrayList<PoissonEnemis> poissons = new ArrayList<>();

    private int numeroNiveau = 1;

    private double tempsDepuisDernierGroupe = 0;
    private double tempsAffichageNiveau = 4;
    private double tempsFinPartie = 0;

    private boolean modeDebug = false;
    private boolean toucheDPrecedente = false;

    private boolean pause = false;
    private boolean touchePPrecedente = false;

    private Image imageProjectile = new Image("/images/etoile.png");

    public Partie() {
        joueur = new Joueur();
        camera = new Camera();
    }

    public void update(double deltaTemps) {

        gererDebug();

        // Arrête le jeu lorsque Gontrand n'a plus de vie.
        if (joueur.estMort()) {
            tempsFinPartie += deltaTemps;
            return;
        }

        gererPause();

        if (pause) {
            return;
        }

        updateAffichageNiveau(deltaTemps);

        joueur.update(deltaTemps);
        joueur.limiterPosition(camera);

        camera.update(joueur);

        // Passe au niveau suivant lorsque Gontrand atteint la fin.
        if (joueur.getDroite() >= LARGEUR_NIVEAU) {
            niveauSuivant();
            return;
        }

        genererPoissons(deltaTemps);
        updatePoissons(deltaTemps);
        verifierCollisions();
        supprimerPoissons();
    }

    public boolean estTerminee() {

        // La partie se termine trois secondes après la mort du joueur.
        return joueur.estMort() && tempsFinPartie >= 3;
    }

    private void gererDebug() {
        boolean toucheD = Input.isKeyPressed(KeyCode.D);

        if (toucheD && !toucheDPrecedente) {
            modeDebug = !modeDebug;
        }

        toucheDPrecedente = toucheD;
    }

    private void gererPause() {
        boolean toucheP = Input.isKeyPressed(KeyCode.P);

        if (toucheP && !touchePPrecedente) {
            pause = !pause;
        }

        touchePPrecedente = toucheP;
    }

    private void updateAffichageNiveau(double deltaTemps) {

        if (tempsAffichageNiveau > 0) {
            tempsAffichageNiveau -= deltaTemps;

            if (tempsAffichageNiveau < 0) {
                tempsAffichageNiveau = 0;
            }
        }
    }

    private void niveauSuivant() {
        numeroNiveau++;

        // Réinitialise les éléments du niveau précédent.
        poissons.clear();

        joueur.reinitialiserPosition();
        camera.reinitialiser();

        tempsDepuisDernierGroupe = 0;
        tempsAffichageNiveau = 4;
    }

    private void genererPoissons(double deltaTemps) {
        tempsDepuisDernierGroupe += deltaTemps;

        double delai = 0.75 + 1 / Math.sqrt(numeroNiveau);

        if (tempsDepuisDernierGroupe >= delai) {
            creerGroupePoissons();
            tempsDepuisDernierGroupe -= delai;
        }
    }

    private void creerGroupePoissons() {

        int nombrePoissons = random.nextInt(5) + 1;

        // Les poissons apparaissent à droite de la zone visible.
        double x = camera.getPositionCamera().getX()
                + MainJavaFX.LARGEUR_ECRAN;

        for (int i = 0; i < nombrePoissons; i++) {
            poissons.add(new PoissonEnemis(x, numeroNiveau));
        }
    }

    private void updatePoissons(double deltaTemps) {

        for (PoissonEnemis poisson : poissons) {
            poisson.update(deltaTemps);
        }
    }

    private void verifierCollisions() {

        if (joueur.estInvincible()) {
            return;
        }

        // Une collision retire une vie au joueur.
        for (PoissonEnemis poisson : poissons) {

            if (joueur.enCollisionAvec(poisson)) {
                joueur.perdreVie();
                break;
            }
        }
    }

    private void supprimerPoissons() {

        // Parcourt la liste à l'envers pour faciliter la suppression.
        for (int i = poissons.size() - 1; i >= 0; i--) {

            PoissonEnemis poisson = poissons.get(i);

            if (poisson.getDroite() < camera.getPositionCamera().getX()
                    || poisson.getBas() < 0
                    || poisson.getHaut() > MainJavaFX.HAUTEUR_ECRAN) {

                poissons.remove(i);
            }
        }
    }

    public void draw(GraphicsContext context) {

        context.setFill(Color.hsb(205, 0.84, 1.0));

        context.fillRect(
                0, 0,
                MainJavaFX.LARGEUR_ECRAN,
                MainJavaFX.HAUTEUR_ECRAN
        );

        for (PoissonEnemis poisson : poissons) {
            poisson.draw(context, camera);
        }

        joueur.draw(context, camera);

        drawBarreVie(context);
        drawProjectile(context);

        // N'affiche plus le numéro du niveau lorsque le joueur est mort.
        if (!joueur.estMort()) {
            drawNumeroNiveau(context);
        }

        if (modeDebug) {
            drawDebug(context);
        }

        if (joueur.estMort()) {
            drawFinPartie(context);
        } else if (pause) {
            drawPause(context);
        }
    }

    private void drawBarreVie(GraphicsContext context) {

        double largeurBarre = 150;
        double hauteurBarre = 15;

        double largeurRemplie =
                largeurBarre * joueur.getVies() / Joueur.VIES_MAX;

        context.setFill(Color.WHITE);
        context.setStroke(Color.WHITE);

        context.fillRect(10, 10, largeurRemplie, hauteurBarre);
        context.strokeRect(10, 10, largeurBarre, hauteurBarre);
    }

    private void drawProjectile(GraphicsContext context) {

        context.drawImage(imageProjectile, 170, 5, 36, 35);
    }

    private void drawNumeroNiveau(GraphicsContext context) {

        if (tempsAffichageNiveau > 0) {

            context.setFill(Color.WHITE);
            context.setFont(new Font(40));
            context.setTextAlign(TextAlignment.CENTER);

            context.fillText(
                    "NIVEAU " + numeroNiveau,
                    MainJavaFX.LARGEUR_ECRAN / 2,
                    MainJavaFX.HAUTEUR_ECRAN / 2
            );

            context.setTextAlign(TextAlignment.LEFT);
        }
    }

    private void drawPause(GraphicsContext context) {

        context.setFill(Color.color(0, 0, 0, 0.5));

        context.fillRect(
                0, 0,
                MainJavaFX.LARGEUR_ECRAN,
                MainJavaFX.HAUTEUR_ECRAN
        );

        context.setFill(Color.WHITE);
        context.setFont(new Font(50));
        context.setTextAlign(TextAlignment.CENTER);

        context.fillText(
                "PAUSE",
                MainJavaFX.LARGEUR_ECRAN / 2,
                MainJavaFX.HAUTEUR_ECRAN / 2
        );

        context.setTextAlign(TextAlignment.LEFT);
    }

    private void drawFinPartie(GraphicsContext context) {

        // Affiche le message de fin de partie au centre de l'écran.
        context.setFill(Color.DARKRED);
        context.setFont(new Font(50));
        context.setTextAlign(TextAlignment.CENTER);

        context.fillText(
                "FIN DE PARTIE",
                MainJavaFX.LARGEUR_ECRAN / 2,
                MainJavaFX.HAUTEUR_ECRAN / 2
        );

        context.setTextAlign(TextAlignment.LEFT);
    }

    private void drawDebug(GraphicsContext context) {

        joueur.drawDebug(context, camera);

        for (PoissonEnemis poisson : poissons) {
            poisson.drawDebug(context, camera);
        }

        double x = MainJavaFX.LARGEUR_ECRAN * 0.2;

        context.setStroke(Color.YELLOW);
        context.strokeLine(x, 0, x, MainJavaFX.HAUTEUR_ECRAN);

        double progression =
                joueur.getDroite() / LARGEUR_NIVEAU * 100;

        context.setFill(Color.WHITE);
        context.setFont(new Font(14));

        context.fillText("Poissons : " + poissons.size(), 10, 60);
        context.fillText("Projectiles : 0", 10, 80);

        context.fillText(
                "Progression : " + Math.round(progression) + "%",
                10, 100
        );

        context.fillText("Vies : " + joueur.getVies(), 10, 120);
    }
}