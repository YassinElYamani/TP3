package org.example;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;

import java.util.List;

public class Sardines extends Projectiles {

    // Valeur de travail : k n'est pas précisé dans l'énoncé.
    public static final double K = 1.0;

    private static final double CHARGE_POISSON = -900;
    private static final double CHARGE_SARDINE = 900;
    private static final double MASSE = 1;
    private static final double VITESSE_MAX = 400;

    public Sardines(Point2D centre) {
        super(
                Type.SARDINE,
                centre,
                35,
                29,
                "sardines.png"
        );
    }

    @Override
    public void update(double deltaTemps) {
        update(deltaTemps, List.of(), 520);
    }

    @Override
    public void update(double deltaTemps,
                       List<Point2D> centresPoissons,
                       double hauteurJeu) {

        verifierTemps(deltaTemps);

        if (!Double.isFinite(hauteurJeu)
                || hauteurJeu <= hauteur) {
            throw new IllegalArgumentException(
                    "La hauteur du jeu doit dépasser 29 px."
            );
        }

        Point2D champ = champElectrique(
                centresPoissons, getCentre()
        );

        acceleration = champ.multiply(
                CHARGE_SARDINE / MASSE
        );

        vitesse = vitesse.add(
                acceleration.multiply(deltaTemps)
        );

        if (vitesse.magnitude() > VITESSE_MAX) {
            vitesse = vitesse.normalize()
                    .multiply(VITESSE_MAX);
        }

        position = position.add(
                vitesse.multiply(deltaTemps)
        );

        rebondir(hauteurJeu);
    }

    public static Point2D champElectrique(
            List<Point2D> centresPoissons,
            Point2D point) {

        Point2D total = Point2D.ZERO;

        for (Point2D centre : centresPoissons) {
            Point2D direction = point.subtract(centre);

            double distance = Math.max(
                    1, direction.magnitude()
            );

            double intensite = K * CHARGE_POISSON
                    / (distance * distance);

            // Le signe négatif dirige le champ vers le poisson.
            total = total.add(
                    direction.normalize().multiply(intensite)
            );
        }

        return total;
    }

    private void rebondir(double hauteurJeu) {
        double maximumY = hauteurJeu - hauteur;

        double y = position.getY();
        double vitesseY = vitesse.getY();

        // Réfléchit la position si elle dépasse un bord.
        if (y < 0 || y > maximumY) {
            double periode = 2 * maximumY;

            double phase =
                    ((y % periode) + periode) % periode;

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

    // À appeler depuis draw() lorsque le mode F est actif.
    public static void dessinerChamp(
            GraphicsContext contexte,
            List<Point2D> centresPoissons,
            List<Projectiles> projectiles,
            double cameraX,
            double largeurEcran,
            double hauteurEcran) {

        double premierX = Math.ceil(cameraX / 50) * 50;

        for (double x = premierX;
             x < cameraX + largeurEcran;
             x += 50) {

            for (double y = 0; y < hauteurEcran; y += 50) {
                Point2D pointMonde = new Point2D(x, y);

                Point2D pointEcran = new Point2D(
                        x - cameraX, y
                );

                UtilitairesDessins.dessinerVecteurForce(
                        pointEcran,
                        champElectrique(
                                centresPoissons, pointMonde
                        ),
                        contexte
                );
            }
        }

        for (Projectiles projectile : projectiles) {
            if (projectile instanceof Sardines
                    && !projectile.estHorsEcran(
                            cameraX,
                            largeurEcran,
                            hauteurEcran)) {

                UtilitairesDessins.dessinerVecteurForce(
                        projectile.getCentre()
                                .subtract(cameraX, 0),
                        projectile.getAcceleration(),
                        contexte
                );
            }
        }
    }
}
