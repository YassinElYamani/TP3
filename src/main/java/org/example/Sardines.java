package org.example;

import javafx.geometry.Point2D;
import javafx.scene.image.Image;

import java.util.ArrayList;

public class Sardines extends Projectiles {

    private static final Image IMAGE =
            new Image("/images/sardines.png");

    private static final double CHARGE_POISSON = -900;
    private static final double CHARGE_SARDINE = 900;
    private static final double VITESSE_MAX = 400;
    private static final double K = 60;

    private ArrayList<PoissonEnemis> poissons;

    public Sardines(Point2D centre, ArrayList<PoissonEnemis> poissons) {

        super(centre, new Point2D(35, 29), IMAGE);

        this.poissons = poissons;
    }

    public static Point2D champElectrique(
            ArrayList<PoissonEnemis> poissons, Point2D position) {

        Point2D champTotal = new Point2D(0, 0);

        for (PoissonEnemis poisson : poissons) {

            // Le poisson est négatif, donc le champ est dirigé vers lui.
            Point2D direction = poisson.getCentre().subtract(position);

            // On limite la distance à 1 pixel minimum
            // pour éviter une division par zéro.
            double distance = Math.max(1, direction.magnitude());

            double module = K * Math.abs(CHARGE_POISSON)
                    / Math.pow(distance, 2);

            // normalize donne un vecteur de longueur 1
            // dans la même direction.
            Point2D champ = direction.normalize().multiply(module);

            champTotal = champTotal.add(champ);
        }

        return champTotal;
    }

    @Override
    public void update(double deltaTemps) {

        Point2D champ = champElectrique(poissons, getCentre());

        // F = qE et la masse vaut 1, donc l'accélération
        // est directement égale à la force électrique.
        acceleration = champ.multiply(CHARGE_SARDINE);

        updateVelocite(deltaTemps);

        limiterVitesse();

        updatePosition(deltaTemps);

        verifierRebonds();
    }

    private void limiterVitesse() {

        // On limite le module du vecteur au lieu de limiter
        // chaque axe séparément comme pour Gontrand.
        if (velocite.magnitude() > VITESSE_MAX) {

            velocite = velocite.normalize().multiply(VITESSE_MAX);
        }
    }

    private void verifierRebonds() {

        double limiteBas = MainJavaFX.HAUTEUR_ECRAN - taille.getY();

        // On inverse seulement la vitesse verticale
        // lorsque la sardine touche le haut ou le bas.
        if (position.getY() <= 0 && velocite.getY() < 0) {

            position = new Point2D(position.getX(), 0);

            velocite = new Point2D(
                    velocite.getX(),
                    -velocite.getY()
            );

        } else if (position.getY() >= limiteBas && velocite.getY() > 0) {

            position = new Point2D(position.getX(), limiteBas);

            velocite = new Point2D(
                    velocite.getX(),
                    -velocite.getY()
            );
        }
    }
}