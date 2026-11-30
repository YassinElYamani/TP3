package org.example;
import javafx.geometry.Point2D;
import java.util.ArrayList;
import java.util.List;
/** Un projectile est centré sur le point de tir fourni à son constructeur. */
public abstract class Projectiles extends Objets {
    public enum Type {
        ETOILE,HIPPOCAMPE,SARDINE
    }
    private final Type type;
    protected Projectiles(Type type, Point2D centre, double largeur) {

    }
}
