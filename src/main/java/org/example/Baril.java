package org.example;

import javafx.geometry.Point2D;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.concurrent.ThreadLocalRandom;

public class Baril extends Objets {

    private static final double LARGEUR = 70;
    private static final double HAUTEUR = 83;

    private final double hauteurJeu;

    private Point2D position;
    private double tempsEcoule;
    private boolean utilise;

    public Baril(double largeurNiveau, double hauteurJeu) {
        if (!Double.isFinite(largeurNiveau)
                || largeurNiveau <= LARGEUR
                || !Double.isFinite(hauteurJeu)
                || hauteurJeu <= HAUTEUR) {
            throw new IllegalArgumentException(
                    "Le niveau doit dépasser la taille du baril."
            );
        }

        this.hauteurJeu = hauteurJeu;

        double x = ThreadLocalRandom.current().nextDouble(
                largeurNiveau / 5,
                4 * largeurNiveau / 5
        );

        position = new Point2D(
                x,
                (hauteurJeu - HAUTEUR) / 2
        );
    }

    public void update(double deltaTemps) {
        Projectiles.verifierTemps(deltaTemps);

        tempsEcoule += deltaTemps;

        double amplitude =
                (hauteurJeu - HAUTEUR) / 2;

        double y = amplitude
                * Math.sin(2 * Math.PI * tempsEcoule / 3)
                + amplitude;

        position = new Point2D(position.getX(), y);
    }

    public Projectiles.Type utiliser(
            Projectiles.Type typeActuel) {

        java.util.Objects.requireNonNull(typeActuel);

        if (utilise) {
            return typeActuel;
        }

        Projectiles.Type[] types =
                Projectiles.Type.values();

        int decalage = ThreadLocalRandom.current()
                .nextInt(1, types.length);

        utilise = true;

        return types[
                (typeActuel.ordinal() + decalage)
                        % types.length
        ];
    }

    public void draw(GraphicsContext contexte, double cameraX) {
        String image = utilise
                ? "baril-ouvert.png"
                : "baril.png";

        contexte.drawImage(
                Projectiles.chargerImage(image),
                position.getX() - cameraX,
                position.getY(),
                LARGEUR,
                HAUTEUR
        );
    }

    public void drawDebug(GraphicsContext contexte, double cameraX) {
        contexte.save();
        contexte.setStroke(Color.YELLOW);

        contexte.strokeRect(
                position.getX() - cameraX,
                position.getY(),
                LARGEUR,
                HAUTEUR
        );

        contexte.restore();
    }

    public Rectangle2D getRectangle() {
        return new Rectangle2D(
                position.getX(),
                position.getY(),
                LARGEUR,
                HAUTEUR
        );
    }

    public Point2D getPosition() {
        return position;
    }

    public Point2D getCentre() {
        return position.add(LARGEUR / 2, HAUTEUR / 2);
    }

    public double getLargeur() {
        return LARGEUR;
    }

    public double getHauteur() {
        return HAUTEUR;
    }

    public boolean estUtilise() {
        return utilise;
    }
}
