package org.example;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

public class Baril extends Objets {

    private static final Image IMAGE_FERME =
            new Image("/images/baril.png");
    private static final Image IMAGE_OUVERT =
            new Image("/images/baril-ouvert.png");

    private boolean ouvert = false;

    private double tempsEcoule = 0;
    private double periode = 3;

    public Baril(double x) {

        super(new Point2D(x, (MainJavaFX.HAUTEUR_ECRAN - 83) / 2), new Point2D(70, 83));
    }

    @Override
    public void update(double deltaTemps) {

        tempsEcoule += deltaTemps;

        // On soustrait la hauteur du baril pour qu'il
        // ne dépasse pas du haut ou du bas de l'écran.
        double amplitude =
                (MainJavaFX.HAUTEUR_ECRAN - taille.getY()) / 2;

        double y = amplitude
                * Math.sin(2 * Math.PI * tempsEcoule / periode)
                + amplitude;

        // Le baril oscille seulement verticalement.
        position = new Point2D(position.getX(), y);
    }

    public boolean estOuvert() {
        return ouvert;
    }

    public void ouvrir() {
        ouvert = true;
    }

    @Override
    public void draw(GraphicsContext context, Camera camera) {

        Point2D coordoEcran = camera.coordoEcran(position);

        Image image = IMAGE_FERME;

        if (ouvert) {
            image = IMAGE_OUVERT;
        }

        context.drawImage(image, coordoEcran.getX(), coordoEcran.getY(), taille.getX(), taille.getY());
    }
}