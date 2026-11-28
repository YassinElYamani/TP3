package org.example;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;

public class Joueur extends Objets {

    private static final double ACCELERATION = 1000;
    private static final double DECELERATION = 500;
    private static final double VITESSE_MAX = 300;

    private Image imageRepos = new Image("/images/gontrand.png");
    private Image imageAvant = new Image("/images/gontrand-avant.png");

    public Joueur() {
        // Gontrand commence à gauche et au milieu de l'écran.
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

        gererInput(deltaTemps);
        updateVelocite(deltaTemps);
        limiterVitesse();
        updatePosition(deltaTemps);
        limiterPosition();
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

    private double calculerAcceleration(boolean negatif, boolean positif, double vitesse, double deltaTemps) {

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
        // Limite la vitesse à 300 px/s sur chaque axe.
        velocite = new Point2D(
                Math.clamp(velocite.getX(), -VITESSE_MAX, VITESSE_MAX),
                Math.clamp(velocite.getY(), -VITESSE_MAX, VITESSE_MAX)
        );
    }

    private void limiterPosition() {
        // Empêche le joueur de sortir de l'écran.
        double x = Math.clamp(
                position.getX(), 0,
                MainJavaFX.LARGEUR_ECRAN - taille.getX()
        );

        double y = Math.clamp(
                position.getY(), 0,
                MainJavaFX.HAUTEUR_ECRAN - taille.getY()
        );

        // Annule la vitesse sur l'axe où le joueur dépasse un bord.
        if (x != position.getX()) {
            velocite = new Point2D(0, velocite.getY());
        }

        if (y != position.getY()) {
            velocite = new Point2D(velocite.getX(), 0);
        }

        position = new Point2D(x, y);
    }

    @Override
    public void draw(GraphicsContext context, Camera camera) {
        Point2D coordoEcran = camera.coordoEcran(position);

        // Change l'image lorsque Gontrand avance vers la droite.
        Image image = imageRepos;

        if (velocite.getX() > 0) {
            image = imageAvant;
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