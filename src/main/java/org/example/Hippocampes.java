package org.example;

import javafx.geometry.Point2D;

import java.util.concurrent.ThreadLocalRandom;

public class Hippocampes extends Projectiles {

    private final double centreYInitial;
    private final double amplitude;
    private final double periode;

    private double tempsEcoule;

    public Hippocampes(Point2D centre) {
        super(
                Type.HIPPOCAMPE,
                centre,
                20,
                36,
                "hippocampe.png"
        );

        centreYInitial = centre.getY();

        double valeur = ThreadLocalRandom.current()
                .nextDouble(30, 60);

        amplitude = ThreadLocalRandom.current().nextBoolean()
                ? valeur
                : -valeur;

        periode = ThreadLocalRandom.current()
                .nextDouble(1, 3);

        vitesse = new Point2D(500, 0);
    }

    @Override
    public void update(double deltaTemps) {
        super.update(deltaTemps);

        tempsEcoule += deltaTemps;

        double centreY = centreYInitial
                + amplitude * Math.sin(
                        2 * Math.PI * tempsEcoule / periode
                );

        position = new Point2D(
                position.getX(),
                centreY - hauteur / 2
        );
    }

    public double getAmplitude() {
        return amplitude;
    }

    public double getPeriode() {
        return periode;
    }
}
