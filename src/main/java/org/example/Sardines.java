package org.example;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;

import java.util.List;

/** Projectile attiré par les poissons, avec limitation de vitesse et rebonds. */
public class Sardines extends Projectiles {
    public static final double CHARGE = 900;
    public static final double MASSE = 1;
    public static final double VITESSE_MAX = 400;
    public static final double CHARGE_POISSON = -900;
    public static final double K = 1;

    private final List<PoissonEnemis> poissons;
    private final double hauteurJeu;

    public Sardines(Point2D centre,
                    List<PoissonEnemis> poissons,
                    double hauteurJeu) {
        super(Type.SARDINE, centre, 35, 29, "sardines.png");

        if (!Double.isFinite(hauteurJeu)) {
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
        verifierDeltaTemps(deltaTemps);

        acceleration = champElectrique(poissons, getCentre())
                .multiply(CHARGE / MASSE);

        updateVelocite(deltaTemps);

        if (velocite.magnitude() > VITESSE_MAX) {
            velocite = velocite.normalize().multiply(VITESSE_MAX);
        }

        updatePosition(deltaTemps);
        rebondir();
    }

    private void rebondir() {
        double maximumY = hauteurJeu - taille.getY();
        double y = position.getY();
        double vitesseY = velocite.getY();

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
        velocite = new Point2D(velocite.getX(), vitesseY);
    }

    /** Réutilise le calcul présent dans le projet. */
    public static Point2D champElectrique(
            List<PoissonEnemis> poissons,
            Point2D point) {
        Point2D total = Point2D.ZERO;

        for (PoissonEnemis poisson : poissons) {
            Point2D direction = point.subtract(poisson.getCentre());

            double distance = Math.max(1, direction.magnitude());

            double intensite =
                    K * CHARGE_POISSON / (distance * distance);

            total = total.add(
                    direction.normalize().multiply(intensite)
            );
        }

        return total;
    }

    /** À appeler pendant draw() lorsque le mode F est activé. */
    public static void dessinerChamp(
            GraphicsContext context,
            List<PoissonEnemis> poissons,
            List<Projectiles> projectiles,
            Camera camera) {

        double cameraX = camera.getPositionCamera().getX();

        double premierX = Math.ceil(cameraX / 50) * 50;

        for (double x = premierX;
             x < cameraX + MainJavaFX.LARGEUR_ECRAN;
             x += 50) {

            for (double y = 0;
                 y < MainJavaFX.HAUTEUR_ECRAN;
                 y += 50) {

                Point2D monde = new Point2D(x, y);

                UtilitairesDessins.dessinerVecteurForce(
                        camera.coordoEcran(monde),
                        champElectrique(poissons, monde),
                        context
                );
            }
        }

        for (Projectiles projectile : projectiles) {
            if (projectile instanceof Sardines sardine
                    && !sardine.estHorsEcran(camera)) {

                UtilitairesDessins.dessinerVecteurForce(
                        camera.coordoEcran(sardine.getCentre()),
                        sardine.getAcceleration(),
                        context
                );
            }
        }
    }
}