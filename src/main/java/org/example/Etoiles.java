package org.example;

import javafx.geometry.Point2D;
import javafx.scene.image.Image;

public class Etoiles extends Projectiles {

    private static final Image IMAGE =
            new Image("/images/etoile.png");

    public Etoiles(Point2D centre) {

        super(centre, new Point2D(36, 35), IMAGE);

        // L'étoile avance toujours vers la droite à 800 px/s.
        velocite = new Point2D(800, 0);
    }
}