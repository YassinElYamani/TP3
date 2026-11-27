package org.example;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

public class Joueur extends Objets {

    private Image imageRepos = new Image("/images/gontrand.png");

    public Joueur() {
        super(
                new Point2D(0, (Main.HAUTEUR_ECRAN - 90) / 2),
                new Point2D(102, 90)
        );
    }

    @Override
    public void draw(GraphicsContext context, Camera camera) {
        Point2D coordoEcran = camera.coordoEcran(position);

        context.drawImage(
                imageRepos,
                coordoEcran.getX(),
                coordoEcran.getY(),
                taille.getX(),
                taille.getY()
        );
    }
}