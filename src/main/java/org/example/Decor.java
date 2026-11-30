package org.example;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.concurrent.ThreadLocalRandom;

public class Decor extends Objets {
    private static final Image[] IMAGES = new Image[6];

    static {
        for (int i = 0; i < IMAGES.length; i++) {
            IMAGES[i] = new Image(
                    "/images/decor" + (i + 1) + ".png"
            );
        }
    }

    private final Image image;

    public Decor(double x, double hauteurJeu, int numeroImage) {
        super(
                new Point2D(x, hauteurJeu - 119 + 10),
                new Point2D(80, 119)
        );

        if (numeroImage < 1 || numeroImage > IMAGES.length) {
            throw new IllegalArgumentException(
                    "Numéro de décor entre 1 et 6."
            );
        }

        image = IMAGES[numeroImage - 1];
    }

    public static ArrayList<Decor> creerNiveau(
            double largeurNiveau,
            double hauteurJeu) {

        if (!Double.isFinite(largeurNiveau)
                || largeurNiveau <= 0
                || !Double.isFinite(hauteurJeu)
                || hauteurJeu <= 0) {

            throw new IllegalArgumentException(
                    "Dimensions du niveau invalides."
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

    @Override
    public void draw(GraphicsContext context, Camera camera) {
        Point2D ecran = camera.coordoEcran(position);

        context.drawImage(
                image,
                ecran.getX(),
                ecran.getY(),
                taille.getX(),
                taille.getY()
        );
    }
}