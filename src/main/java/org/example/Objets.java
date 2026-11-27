package org.example;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;

public abstract class Objets {

    protected Point2D position;
    protected Point2D velocite;
    protected Point2D acceleration;
    protected Point2D taille;

    public Objets(Point2D position, Point2D taille) {
        this.position = position;
        this.taille = taille;
        this.velocite = new Point2D(0, 0);
        this.acceleration = new Point2D(0, 0);
    }

    public void update(double deltaTemps) {
        updatePhysique(deltaTemps);
    }

    protected void updatePhysique(double deltaTemps) {
        velocite = velocite.add(acceleration.multiply(deltaTemps));
        position = position.add(velocite.multiply(deltaTemps));
    }

    public abstract void draw(GraphicsContext context, Camera camera);

    public double getHaut() {
        return position.getY();
    }

    public double getBas() {
        return position.getY() + taille.getY();
    }

    public double getGauche() {
        return position.getX();
    }

    public double getDroite() {
        return position.getX() + taille.getX();
    }

    public Point2D getCentre() {
        return position.add(taille.multiply(0.5));
    }

    public boolean enCollisionAvec(Objets autre) {
        return !(getDroite() < autre.getGauche()
                || autre.getDroite() < getGauche()
                || getBas() < autre.getHaut()
                || autre.getBas() < getHaut());
    }
}