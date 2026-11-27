package org.example;

import javafx.geometry.Point2D;

public class Etoiles extends Projectiles {

    public Etoiles(Point2D centre) {
        super(
                Type.ETOILE,
                centre,
                36,
                35,
                "etoile.png"
        );

        vitesse = new Point2D(800, 0);
    }
}
