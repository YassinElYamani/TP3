package org.example;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public abstract class Projectiles extends Objets {
    public enum Type {
        ETOILE, HIPPOCAMPE, SARDINE
    }

    public static final double DELAI_TIR = 0.5;

    private static final Map<String, Image> IMAGES = new HashMap<>();

    private final Type type;
    private final Image image;

    protected Projectiles(Type type, Point2D centre, double largeur,
                          double hauteur, String nomImage) {
        super(
                centre.subtract(largeur / 2, hauteur / 2),
                new Point2D(largeur, hauteur)
        );

        this.type = Objects.requireNonNull(type);

        image = IMAGES.computeIfAbsent(
                nomImage,
                nom -> new Image("/images/" + nom)
        );
    }

    @Override
    public void update(double deltaTemps) {
        verifierDeltaTemps(deltaTemps);
        super.update(deltaTemps);
    }

    @Override
    public void draw(GraphicsContext context, Camera camera) {
        Point2D ecran = camera.coordoEcran(position);

        context.drawImage(
                image,
                ecran.getX(),
                ecran.getY(),
                taille.getX(),
                taille.getY()
        );
    }

    public Type getType() {
        return type;
    }

    public Point2D getAcceleration() {
        return acceleration;
    }

    public boolean estHorsEcran(Camera camera) {
        return estHorsEcran(
                camera.getPositionCamera().getX(),
                MainJavaFX.LARGEUR_ECRAN,
                MainJavaFX.HAUTEUR_ECRAN
        );
    }

    public boolean estHorsEcran(double cameraX,
                                double largeurEcran,
                                double hauteurEcran) {
        return getDroite() < cameraX
                || getGauche() > cameraX + largeurEcran
                || getBas() < 0
                || getHaut() > hauteurEcran;
    }

    // Le contrôleur doit respecter DELAI_TIR entre deux tirs autorisés.
    public static ArrayList<Projectiles> creerSalve(
            Type type,
            Point2D centre,
            List<PoissonEnemis> poissons,
            double hauteurJeu) {

        ArrayList<Projectiles> salve = new ArrayList<>();

        switch (type) {
            case ETOILE -> salve.add(new Etoiles(centre));

            case HIPPOCAMPE -> {
                for (int i = 0; i < 3; i++) {
                    salve.add(new Hippocampes(centre));
                }
            }

            case SARDINE -> salve.add(
                    new Sardines(centre, poissons, hauteurJeu)
            );
        }

        return salve;
    }

    protected static void verifierDeltaTemps(double deltaTemps) {
        if (!Double.isFinite(deltaTemps) || deltaTemps < 0) {
            throw new IllegalArgumentException("Temps invalide.");
        }
    }
}