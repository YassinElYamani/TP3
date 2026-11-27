package org.example;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

public class Joueur extends Objets {

    private Image imageRepos = new Image("/images/gontrand.png");

    public Joueur() {
        // Gontrand commence à gauche et au milieu de l'écran.
        super(
                new Point2D(0, (MainJavaFX.HAUTEUR_ECRAN - 90) / 2),
                new Point2D(102, 90)
        );
    }

    @Override
    public void draw(GraphicsContext context, Camera camera) {
        // Convertit la position dans le niveau en position sur l'écran.
        Point2D coordoEcran = camera.coordoEcran(position);

        // Dessine Gontrand en respectant sa taille et la position de la caméra.
        context.drawImage(
                imageRepos,
                coordoEcran.getX(),
                coordoEcran.getY(),
                taille.getX(),
                taille.getY()
        );
    }
}