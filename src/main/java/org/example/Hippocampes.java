package org.example;

import javafx.geometry.Point2D;
import javafx.scene.image.Image;

import java.util.Random;

public class Hippocampes extends Projectiles {

    private static final Image IMAGE =
            new Image("/images/hippocampe.png");

    private static final Random random = new Random();

    private double amplitude;
    private double periode;
    private double yInitial;
    private double tempsEcoule = 0;

    public Hippocampes(Point2D centre) {

        super(centre, new Point2D(20, 36), IMAGE);

        velocite = new Point2D(500, 0);

        // On garde le Y initial pour calculer l'oscillation.
        yInitial = position.getY();

        amplitude = 30 + random.nextDouble() * 30;
        periode = 1 + random.nextDouble() * 2;

        // Chaque hippocampe peut commencer son mouvement
        // vers le haut ou vers le bas.
        if (random.nextInt(2) == 0) {
            amplitude = -amplitude;
        }
    }

    @Override
    public void update(double deltaTemps) {

        // Le sinus utilise le temps total depuis la création.
        tempsEcoule += deltaTemps;
        double x = position.getX() + velocite.getX() * deltaTemps;
        double y = amplitude * Math.sin(2 * Math.PI * tempsEcoule / periode) + yInitial;
        position = new Point2D(x, y);
    }
}