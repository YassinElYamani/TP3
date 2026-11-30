package org.example;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;

import java.util.List;

/** Projectile attiré par les poissons, avec limitation de vitesse et rebonds. */
public class Sardines extends Projectiles {
    public static final double CHARGE = 900;
    public static final double MASSE = 1;
    public static final double VITESSE_MAX = 400;

    private final List<PoissonEnemis> poissons;
    private final double hauteurJeu;

    public Sardines(Point2D centre,
                    List<PoissonEnemis> poissons,
                    double hauteurJeu) {
        super(Type.SARDINE, centre, 35, 29, "sardines.png");

        if (!Double.isFinite(hauteurJeu) || hauteurJeu <= hauteur) {
            throw new IllegalArgumentException(
                    "La hauteur du jeu doit dépasser celle d'une sardine."
            );
        }
// On conserve la liste de la partie :
        // les poissons retirés cessent de contribuer au champ.
        this.poissons = java.util.Objects.requireNonNull(poissons);
        this.hauteurJeu = hauteurJeu;
    }

    @Override
    public void update(double deltaTemps) {
        verifierDeltaTemps(deltaTemps);

        Point2D champ = champElectrique(poissons, getCentre());

        acceleration = champ.multiply(CHARGE / MASSE);
        vitesse = vitesse.add(acceleration.multiply(deltaTemps));

        if (vitesse.magnitude() > VITESSE_MAX) {
            vitesse = vitesse.normalize().multiply(VITESSE_MAX);
        }

        position = position.add(vitesse.multiply(deltaTemps));

        rebondir();
    }

    private void rebondir() {
        double maximumY = hauteurJeu - hauteur;
        double y = position.getY();
        double vitesseY = vitesse.getY();

        // Replie la position comme un miroir, même pour un grand pas de temps.
        if (y < 0 || y > maximumY) {
            double periode = 2 * maximumY;
            double phase = ((y % periode) + periode) % periode;

            if (phase > maximumY) {
                y = periode - phase;
                vitesseY = -vitesseY;
            } else {
                y = phase;
            }
        }

        if ((y == 0 && vitesseY < 0)
                || (y == maximumY && vitesseY > 0)) {
            vitesseY = -vitesseY;
        }

        position = new Point2D(position.getX(), y);
        vitesse = new Point2D(vitesse.getX(), vitesseY);
    }

    /** Réutilise le calcul présent dans le projet. */
    public static Point2D champElectrique(
            List<PoissonEnemis> poissons,
            Point2D point) {

        return ChampElectrique.calculer(poissons, point);
    }

    /** À appeler pendant draw() lorsque le mode F est activé. */
    public static void dessinerChamp(
            GraphicsContext contexte,
            List<PoissonEnemis> poissons,
            List<Projectiles> projectiles,
            double cameraX,
            double largeurEcran,
            double hauteurEcran) {

        ChampElectrique.dessiner(
                contexte,
                poissons,
                projectiles,
                cameraX,
                largeurEcran,
                hauteurEcran
        );
    }
}