package org.example;

import javafx.geometry.Point2D;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class Projectiles extends Objets {

    public enum Type {
        ETOILE,
        HIPPOCAMPE,
        SARDINE
    }

    public static final double DELAI_TIR = 0.5;

    private static final Map<String, Image> IMAGES = new HashMap<>();

    protected Point2D position;
    protected Point2D vitesse = Point2D.ZERO;
    protected Point2D acceleration = Point2D.ZERO;

    protected final double largeur;
    protected final double hauteur;

    private final String nomImage;
    private final Type type;

    protected Projectiles(Type type, Point2D centre,
                          double largeur, double hauteur,
                          String nomImage) {
        this.type = type;
        this.largeur = largeur;
        this.hauteur = hauteur;
        this.nomImage = nomImage;

        position = centre.subtract(largeur / 2, hauteur / 2);
    }

    public void update(double deltaTemps) {
        verifierTemps(deltaTemps);

        vitesse = vitesse.add(acceleration.multiply(deltaTemps));
        position = position.add(vitesse.multiply(deltaTemps));
    }

    // Cette version reçoit les centres actuels des poissons.
    // Les sardines l'utilisent pour calculer leur accélération.
    public void update(double deltaTemps,
                       List<Point2D> centresPoissons,
                       double hauteurJeu) {
        update(deltaTemps);
    }

    public void draw(GraphicsContext contexte, double cameraX) {
        contexte.drawImage(
                chargerImage(nomImage),
                position.getX() - cameraX,
                position.getY(),
                largeur,
                hauteur
        );
    }

    public void drawDebug(GraphicsContext contexte, double cameraX) {
        contexte.save();
        contexte.setStroke(Color.YELLOW);

        contexte.strokeRect(
                position.getX() - cameraX,
                position.getY(),
                largeur,
                hauteur
        );

        contexte.restore();
    }

    public Rectangle2D getRectangle() {
        return new Rectangle2D(
                position.getX(),
                position.getY(),
                largeur,
                hauteur
        );
    }

    public Point2D getCentre() {
        return position.add(largeur / 2, hauteur / 2);
    }

    public Point2D getPosition() {
        return position;
    }

    public Point2D getVitesse() {
        return vitesse;
    }

    public Point2D getAcceleration() {
        return acceleration;
    }

    public double getLargeur() {
        return largeur;
    }

    public double getHauteur() {
        return hauteur;
    }

    public Type getType() {
        return type;
    }

    public void setPosition(Point2D position) {
        this.position = position;
    }

    public void setVitesse(Point2D vitesse) {
        this.vitesse = vitesse;
    }

    public boolean estHorsEcran(double cameraX,
                                double largeurEcran,
                                double hauteurEcran) {
        return position.getX() + largeur < cameraX
                || position.getX() > cameraX + largeurEcran
                || position.getY() + hauteur < 0
                || position.getY() > hauteurEcran;
    }

    public static ArrayList<Projectiles> creerSalve(
            Type type, Point2D centre) {

        ArrayList<Projectiles> resultat = new ArrayList<>();

        switch (type) {
            case ETOILE -> resultat.add(new Etoiles(centre));

            case HIPPOCAMPE -> {
                for (int i = 0; i < 3; i++) {
                    resultat.add(new Hippocampes(centre));
                }
            }

            case SARDINE -> resultat.add(new Sardines(centre));
        }

        return resultat;
    }

    // Charge une seule fois chaque image utilisée par nos classes.
    static Image chargerImage(String nom) {
        return IMAGES.computeIfAbsent(nom, fichier -> {
            URL ressource = Projectiles.class.getResource(
                    "/images/" + fichier
            );

            if (ressource == null) {
                throw new IllegalArgumentException(
                        "Image introuvable : " + fichier
                );
            }

            Image image = new Image(
                    ressource.toExternalForm(), false
            );

            if (image.isError()) {
                throw new IllegalStateException(
                        "Impossible de charger " + fichier,
                        image.getException()
                );
            }

            return image;
        });
    }

    static void verifierTemps(double deltaTemps) {
        if (!Double.isFinite(deltaTemps) || deltaTemps < 0) {
            throw new IllegalArgumentException(
                    "deltaTemps doit être fini et positif ou nul."
            );
        }
    }
}
