package org.example;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.concurrent.ThreadLocalRandom;

public class Decor extends Objets {

    private final Point2D position;
    private final String nomImage;

    public Decor(double x, double hauteurJeu, int numeroImage) {
        if (numeroImage < 1 || numeroImage > 6) {
            throw new IllegalArgumentException(
                    "Le numéro du décor doit être entre 1 et 6."
            );
        }

        position = new Point2D(
                x,
                hauteurJeu - 119 + 10
        );

        nomImage = "decor" + numeroImage + ".png";
    }

    public void draw(GraphicsContext contexte, double cameraX) {
        contexte.drawImage(
                Projectiles.chargerImage(nomImage),
                position.getX() - cameraX,
                position.getY(),
                80,
                119
        );
    }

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
            int numero = ThreadLocalRandom.current()
                    .nextInt(1, 7);

            resultat.add(
                    new Decor(x, hauteurJeu, numero)
            );

            x += 80 + ThreadLocalRandom.current()
                    .nextDouble(50, 100);
        }

        return resultat;
    }

    public static Color couleurFondAleatoire() {
        return Color.hsb(
                ThreadLocalRandom.current()
                        .nextDouble(190, 270),
                0.84,
                1
        );
    }

    public Point2D getPosition() {
        return position;
    }

    public double getLargeur() {
        return 80;
    }

    public double getHauteur() {
        return 119;
    }
}
