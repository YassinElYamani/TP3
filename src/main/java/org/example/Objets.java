package org.example;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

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
        updateVelocite(deltaTemps);
        updatePosition(deltaTemps);
    }

    protected void updateVelocite(double deltaTemps) {
        velocite = velocite.add(acceleration.multiply(deltaTemps));
    }

    protected void updatePosition(double deltaTemps) {
        position = position.add(velocite.multiply(deltaTemps));
    }

    // Chaque sous-classe définit sa propre façon de s'afficher.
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
        // Il y a collision si les deux rectangles ne sont pas séparés.
        return !(getDroite() < autre.getGauche()
                || autre.getDroite() < getGauche()
                || getBas() < autre.getHaut()
                || autre.getBas() < getHaut());
    }

    public void drawDebug(GraphicsContext context, Camera camera) {
        Point2D coordoEcran = camera.coordoEcran(position);

        // Dessine le contour du rectangle utilisé pour les collisions.
        context.setStroke(Color.YELLOW);

        context.strokeRect(
                coordoEcran.getX(),
                coordoEcran.getY(),
                taille.getX(),
                taille.getY()
        );
    }
}