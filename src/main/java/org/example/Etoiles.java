package org.example;

import javafx.geometry.Point2D;

/** Projectile de départ : vitesse constante vers la droite. */
public class Etoiles extends Projectiles {

    public Etoiles(Point2D centre) {
        super(Type.ETOILE, centre, 36, 35, "etoile.png");

        velocite = new Point2D(800, 0);
    }
}