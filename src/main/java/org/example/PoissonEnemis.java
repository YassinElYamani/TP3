package org.example;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import java.util.Random;

public class PoissonEnemis extends Objets {

    private static final Random random = new Random();

    private static final Image[] IMAGES = {
            new Image("/images/poisson1.png"),
            new Image("/images/poisson2.png"),
            new Image("/images/poisson3.png"),
            new Image("/images/poisson4.png"),
            new Image("/images/poisson5.png")
    };

    private Image image;

    public PoissonEnemis(double x, int numeroNiveau) {
        super(new Point2D(x, MainJavaFX.HAUTEUR_ECRAN * (0.2 + random.nextDouble() * 0.6)), tailleAleatoire());

        // Choisit une image au hasard parmi les cinq poissons.
        int index = random.nextInt(IMAGES.length);
        image = IMAGES[index];

        // La vitesse des poissons augmente selon le niveau.
        double vx = -(100 * Math.pow(numeroNiveau, 0.33) + 200);

        double vy = random.nextDouble() * 100;

        // Le poisson a une chance sur deux de se diriger vers le haut.
        if (random.nextInt(2) == 0) {
            vy = -vy;
        }

        velocite = new Point2D(vx, vy);
        acceleration = new Point2D(-500, 0);
    }

    private static Point2D tailleAleatoire() {
        double hauteur = 50 + random.nextDouble() * 70;

        // Calcule la largeur en conservant les proportions originales.
        double largeur = hauteur * 120 / 104;

        return new Point2D(largeur, hauteur);
    }

    @Override
    public void draw(GraphicsContext context, Camera camera) {
        Point2D coordoEcran = camera.coordoEcran(position);

        context.drawImage(
                image,
                coordoEcran.getX(),
                coordoEcran.getY(),
                taille.getX(),
                taille.getY()
        );
    }
}