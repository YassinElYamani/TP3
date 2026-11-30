package org.example;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

public abstract class Projectiles extends Objets {

    private Image image;

    public Projectiles(Point2D centre, Point2D taille, Image image) {

        // On soustrait la moitié de la taille pour que
        // le projectile soit centré sur Gontrand.
        super(centre.subtract(taille.multiply(0.5)), taille);

        this.image = image;
    }

    public Point2D getAcceleration() {
        return acceleration;
    }

    @Override
    public void draw(GraphicsContext context, Camera camera) {

        Point2D coordoEcran = camera.coordoEcran(position);

        context.drawImage(image, coordoEcran.getX(), coordoEcran.getY(), taille.getX(), taille.getY()
        );
    }
}