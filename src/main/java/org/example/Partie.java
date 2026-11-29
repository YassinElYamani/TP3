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

    private boolean toucheRPrecedente = false;
    private boolean toucheTPrecedente = false;

    private Image imageEtoile = new Image("/images/etoile.png");
    private Image imageHippocampe = new Image("/images/hippocampe.png");
    private Image imageSardine = new Image("/images/sardines.png");

    // 1 : étoile, 2 : hippocampes, 3 : sardine.
    private int typeProjectile = 1;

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
        gererRaccourcisDebug();

        if (pause) {
            return;
        }

        updateAffichageNiveau(deltaTemps);

        joueur.update(deltaTemps);
        joueur.limiterPosition(camera);

        camera.update(joueur);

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
        return joueur.estMort() && tempsFinPartie >= 3;
    }

    private void gererDebug() {
        boolean toucheD = Input.isKeyPressed(KeyCode.D);

        if (toucheD && !toucheDPrecedente) {
            modeDebug = !modeDebug;
        }

        toucheDPrecedente = toucheD;
    }

    private void gererRaccourcisDebug() {

        // Permet de sélectionner directement un projectile.
        if (Input.isKeyPressed(KeyCode.Q)) {
            typeProjectile = 1;
        }

        if (Input.isKeyPressed(KeyCode.W)) {
            typeProjectile = 2;
        }

        if (Input.isKeyPressed(KeyCode.E)) {
            typeProjectile = 3;
        }

        boolean toucheR = Input.isKeyPressed(KeyCode.R);
        boolean toucheT = Input.isKeyPressed(KeyCode.T);

        // Restaure les vies lorsque la touche R est enfoncée.
        if (toucheR && !toucheRPrecedente) {
            joueur.restaurerVies();
        }

        // Change de niveau une seule fois par pression de la touche T.
        if (toucheT && !toucheTPrecedente) {
            niveauSuivant();
        }

        toucheRPrecedente = toucheR;
        toucheTPrecedente = toucheT;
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

        // Le délai entre les groupes diminue selon le niveau.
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

        // Affiche l'image correspondant au projectile sélectionné.
        if (typeProjectile == 1) {
            context.drawImage(imageEtoile, 170, 5, 36, 35);

        } else if (typeProjectile == 2) {
            context.drawImage(imageHippocampe, 170, 5, 20, 36);

        } else if (typeProjectile == 3) {
            context.drawImage(imageSardine, 170, 5, 35, 29);
        }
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