package org.example;
import javafx.geometry.Point2D;
import java.util.concurrent.ThreadLocalRandom;
public class Baril extends Objets {
    private static final double PERIODE = 3;

    private final double hauteurJeu;

    private double tempsEcoule;
    private boolean utilise;

    public Baril(double largeurNiveau, double hauteurJeu) {
        super(Point2D.ZERO, 70, 83, "baril.png");

        if (!Double.isFinite(largeurNiveau)
                || largeurNiveau <= largeur
                || !Double.isFinite(hauteurJeu)
                || hauteurJeu <= hauteur) {

            throw new IllegalArgumentException(
                    "Le niveau doit être plus grand que le baril."
            );
        }