package org.example;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

public class Baril extends Objets {
    private static final double PERIODE = 3;

    private static final Image IMAGE_FERMEE =
            new Image("/images/baril.png");

    private static final Image IMAGE_OUVERTE =
            new Image("/images/baril-ouvert.png");

    private final double hauteurJeu;

    private double tempsEcoule;
    private boolean utilise;

    public Baril(double largeurNiveau, double hauteurJeu) {
        super(Point2D.ZERO, new Point2D(70, 83));

        if (!Double.isFinite(largeurNiveau)
                || largeurNiveau <= taille.getX()
                || !Double.isFinite(hauteurJeu)
                || hauteurJeu <= taille.getY()) {

            throw new IllegalArgumentException(
                    "Dimensions du niveau invalides."
            );
        }

        this.hauteurJeu = hauteurJeu;

        double x = ThreadLocalRandom.current().nextDouble(
                largeurNiveau / 5,
                4 * largeurNiveau / 5
        );

        position = new Point2D(
                x,
                (hauteurJeu - taille.getY()) / 2
        );
    }

    @Override
    public void update(double deltaTemps) {
        if (!Double.isFinite(deltaTemps) || deltaTemps < 0) {
            throw new IllegalArgumentException("Temps invalide.");
        }

        tempsEcoule += deltaTemps;

        double amplitude = (hauteurJeu - taille.getY()) / 2;

        double y = amplitude
                * Math.sin(2 * Math.PI * tempsEcoule / PERIODE)
                + amplitude;

        position = new Point2D(position.getX(), y);
    }

    public Projectiles.Type utiliser(Projectiles.Type typeActuel) {
        Objects.requireNonNull(typeActuel);

        if (utilise) {
            return typeActuel;
        }

        Projectiles.Type[] types = Projectiles.Type.values();

        int decalage = ThreadLocalRandom.current().nextInt(
                1,
                types.length
        );

        utilise = true;

        return types[
                (typeActuel.ordinal() + decalage) % types.length
                ];
    }

    public boolean estUtilise() {
        return utilise;
    }

    @Override
    public void draw(GraphicsContext context, Camera camera) {
        Point2D ecran = camera.coordoEcran(position);

        Image image = utilise ? IMAGE_OUVERTE : IMAGE_FERMEE;

        context.drawImage(
                image,
                ecran.getX(),
                ecran.getY(),
                taille.getX(),
                taille.getY()
        );
    }
}