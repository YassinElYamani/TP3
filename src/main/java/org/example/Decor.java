package org.example;

import javafx.geometry.Point2D;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.concurrent.ThreadLocalRandom;

/** Élément du fond marin, placé au début du niveau. */
public class Decor extends Objets {

    public Decor(double x, double hauteurJeu, int numeroImage) {
        super(
                new Point2D(x, hauteurJeu - 119 + 10),
                80,
                119,
                null
        );

        if (numeroImage < 1 || numeroImage > 6) {
            throw new IllegalArgumentException(
                    "Le numéro du décor doit être entre 1 et 6."
            );
        }nomImage = "decor" + numeroImage + ".png";
    }

    /** Générer une fois au début du niveau, puis conserver la liste. */
    public static ArrayList<Decor> creerNiveau(
            double largeurNiveau,
            double hauteurJeu) {

        if (!Double.isFinite(largeurNiveau)
                || largeurNiveau <= 0
                || !Double.isFinite(hauteurJeu)
                || hauteurJeu <= 0) {

            throw new IllegalArgumentException(
                    "Les dimensions du niveau doivent être positives."
            );
        }

        ArrayList<Decor> resultat = new ArrayList<>();

        double x = 0;

        while (x < largeurNiveau) {
            int numero = ThreadLocalRandom.current().nextInt(1, 7);

            resultat.add(new Decor(x, hauteurJeu, numero));

            x += 80 + ThreadLocalRandom.current().nextDouble(50, 100);
        }

        return resultat;
    }

    public static Color couleurFondAleatoire() {
        return Color.hsb(
                ThreadLocalRandom.current().nextDouble(190, 270),
                0.84,
                1
        );
    }
}