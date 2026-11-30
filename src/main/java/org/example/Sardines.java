package org.example;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;

import java.util.List;

/** Projectile attiré par les poissons, avec limitation de vitesse et rebonds. */
public class Sardines extends Projectiles {
    public static final double CHARGE = 900;
    public static final double MASSE = 1;
    public static final double VITESSE_MAX = 400;

    private final List<PoissonEnemis> poissons;
    private final double hauteurJeu;

    public Sardines(Point2D centre,
                    List<PoissonEnemis> poissons,
                    double hauteurJeu) {
        super(Type.SARDINE, centre, 35, 29, "sardines.png");

        if (!Double.isFinite(hauteurJeu) || hauteurJeu <= hauteur) {
            throw new IllegalArgumentException(
                    "La hauteur du jeu doit dépasser celle d'une sardine."
            );
        }
