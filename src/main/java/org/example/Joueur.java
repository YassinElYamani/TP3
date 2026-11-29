package org.example;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;

public class Joueur extends Objets {

    private static final double ACCELERATION = 1000;
    private static final double DECELERATION = 500;
    private static final double VITESSE_MAX = 300;

    public static final int VIES_MAX = 4;

    private int vies = VIES_MAX;
    private double tempsInvincible = 0;

    private Image imageRepos = new Image("/images/gontrand.png");
    private Image imageAvant = new Image("/images/gontrand-avant.png");
    private Image imageOutch = new Image("/images/gontrand-outch.png");

    public Joueur() {
        super(
                new Point2D(0, (MainJavaFX.HAUTEUR_ECRAN - 90) / 2),
                new Point2D(102, 90)
        );
    }

    @Override
    public void update(double deltaTemps) {
        if (deltaTemps <= 0) {
            return;
        }

        updateInvincibilite(deltaTemps);
        gererInput(deltaTemps);
        updateVelocite(deltaTemps);
        limiterVitesse();
        updatePosition(deltaTemps);
    }

    private void gererInput(double deltaTemps) {
        boolean gauche = Input.isKeyPressed(KeyCode.LEFT);
        boolean droite = Input.isKeyPressed(KeyCode.RIGHT);
        boolean haut = Input.isKeyPressed(KeyCode.UP);
        boolean bas = Input.isKeyPressed(KeyCode.DOWN);

        // Réutilise le même calcul pour les deux axes.
        double ax = calculerAcceleration(
                gauche, droite, velocite.getX(), deltaTemps
        );

        double ay = calculerAcceleration(
                haut, bas, velocite.getY(), deltaTemps
        );

        acceleration = new Point2D(ax, ay);
    }

    private double calculerAcceleration(boolean negatif,
                                        boolean positif,
                                        double vitesse,
                                        double deltaTemps) {

        if (negatif && !positif) {
            return -ACCELERATION;
        }

        if (positif && !negatif) {
            return ACCELERATION;
        }

        // Ralentit le joueur sans dépasser une vitesse de zéro.
        if (vitesse > 0) {
            if (vitesse <= DECELERATION * deltaTemps) {
                return -vitesse / deltaTemps;
            }

            return -DECELERATION;
        }

        if (vitesse < 0) {
            if (-vitesse <= DECELERATION * deltaTemps) {
                return -vitesse / deltaTemps;
            }

            return DECELERATION;
        }

        return 0;
    }

    private void limiterVitesse() {
        velocite = new Point2D(
                Math.clamp(velocite.getX(), -VITESSE_MAX, VITESSE_MAX),
                Math.clamp(velocite.getY(), -VITESSE_MAX, VITESSE_MAX)
        );
    }

    public void limiterPosition(Camera camera) {

        // Le joueur ne peut pas reculer derrière la caméra.
        double x = Math.clamp(
                position.getX(),
                camera.getPositionCamera().getX(),
                Partie.LARGEUR_NIVEAU - taille.getX()
        );

        double y = Math.clamp(
                position.getY(),
                0,
                MainJavaFX.HAUTEUR_ECRAN - taille.getY()
        );

        // Annule la vitesse lorsque le joueur atteint une limite.
        if (x != position.getX()) {
            velocite = new Point2D(0, velocite.getY());
        }

        if (y != position.getY()) {
            velocite = new Point2D(velocite.getX(), 0);
        }

        position = new Point2D(x, y);
    }

    private void updateInvincibilite(double deltaTemps) {

        // Diminue le temps d'invincibilité après une collision.
        if (tempsInvincible > 0) {
            tempsInvincible -= deltaTemps;

            if (tempsInvincible < 0) {
                tempsInvincible = 0;
            }
        }
    }

    public boolean estInvincible() {
        return tempsInvincible > 0;
    }

    public void perdreVie() {

        // Le joueur ne peut pas perdre de vie lorsqu'il est invincible.
        if (!estInvincible() && vies > 0) {
            vies--;
            tempsInvincible = 2;
        }
    }

    public int getVies() {
        return vies;
    }

    public void restaurerVies() {
        vies = VIES_MAX;
    }

    public boolean estMort() {
        return vies <= 0;
    }

    public void reinitialiserPosition() {

        // Replace Gontrand au début du niveau sans modifier ses vies.
        position = new Point2D(
                0, (MainJavaFX.HAUTEUR_ECRAN - taille.getY()) / 2
        );

        velocite = new Point2D(0, 0);
        acceleration = new Point2D(0, 0);
    }

    @Override
    public void draw(GraphicsContext context, Camera camera) {

        Point2D coordoEcran = camera.coordoEcran(position);

        Image image = imageRepos;

        if (velocite.getX() > 0) {
            image = imageAvant;
        }

        if (estInvincible()) {
            image = imageOutch;

            // Alterne entre 0,25 seconde visible et invisible.
            double tempsEcoule = 2 - tempsInvincible;

            if (tempsEcoule % 0.5 >= 0.25) {
                return;
            }
        }

        context.drawImage(
                image,
                coordoEcran.getX(),
                coordoEcran.getY(),
                taille.getX(),
                taille.getY()
        );
    }
}