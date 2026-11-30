package org.example;

import javafx.geometry.Point2D;

import java.util.concurrent.ThreadLocalRandom;

/** Une instance représente un hippocampe; une salve en crée trois. */
public class Hippocampes extends Projectiles {
    private final double centreYInitial;
    private final double amplitude;
    private final double periode;

    private double tempsEcoule;

    public Hippocampes(Point2D centre) {
        this(
                centre,
                amplitudeAleatoire(),
                ThreadLocalRandom.current().nextDouble(1, 3)
        );
    }

    /** Constructeur permettant aussi de vérifier le sinus avec des valeurs connues. */
    public Hippocampes(Point2D centre,
                       double amplitude,
                       double periode) {
        super(Type.HIPPOCAMPE, centre, 20, 36, "hippocampe.png");

        if (!Double.isFinite(amplitude)
                || Math.abs(amplitude) < 30
                || Math.abs(amplitude) > 60
                || !Double.isFinite(periode)
                || periode < 1
                || periode > 3) {

            throw new IllegalArgumentException(
                    "Amplitude : 30 à 60 en valeur absolue; période : 1 à 3 s."
            );
        }
        centreYInitial = centre.getY();
        this.amplitude = amplitude;
        this.periode = periode;

        velocite = new Point2D(500, 0);
    }
    private static double amplitudeAleatoire() {
        double valeur = ThreadLocalRandom.current().nextDouble(30, 60);

        return ThreadLocalRandom.current().nextBoolean()
                ? valeur
                : -valeur;
    }

    @Override
    public void update(double deltaTemps) {
        super.update(deltaTemps);

        tempsEcoule += deltaTemps;

        double centreY = centreYInitial
                + amplitude
                * Math.sin(2 * Math.PI * tempsEcoule / periode);

        // Le sinus donne le centre, mais position représente le coin supérieur gauche.
        position = new Point2D(
                position.getX(),
                centreY - taille.getX() / 2
        );
    }

    public double getAmplitude() {
        return amplitude;
    }

    public double getPeriode() {
        return periode;
    }
}