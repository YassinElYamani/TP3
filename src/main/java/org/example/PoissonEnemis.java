package org.example;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import java.util.Random;

public class PoissonEnemis extends Objets {

    private static final Random random = new Random();

    // Les images sont static pour être partagées entre tous
    // les poissons au lieu de les charger à chaque création.
    private static final Image[] IMAGES = {
            new Image("/images/poisson1.png"),
            new Image("/images/poisson2.png"),
            new Image("/images/poisson3.png"),
            new Image("/images/poisson4.png"),
            new Image("/images/poisson5.png")
    };

    private Image image;

    public PoissonEnemis(double x, int numeroNiveau) {

        // La position Y est choisie entre 20 % et 80 % de la hauteur.
        super(new Point2D(x, MainJavaFX.HAUTEUR_ECRAN * (0.2 + random.nextDouble() * 0.6)), tailleAleatoire());

        // nextInt donne un indice entre 0 et 4.
        int index = random.nextInt(IMAGES.length);
        image = IMAGES[index];

        // Formule du TP. Le signe négatif permet au poisson
        // de se déplacer vers la gauche.
        double vx = -(100 * Math.pow(numeroNiveau, 0.33) + 200);

        double vy = random.nextDouble() * 100;

        // Le poisson a une chance sur deux de se diriger vers le haut.
        if (random.nextInt(2) == 0) {
            vy = -vy;
        }

        // Les poissons accélèrent seulement sur l'axe X.
        velocite = new Point2D(vx, vy);
        acceleration = new Point2D(-500, 0);
    }

    private static Point2D tailleAleatoire() {
        // Hauteur aléatoire entre 50 et 120 pixels.
        double hauteur = 50 + random.nextDouble() * 70;

        // On garde le rapport largeur/hauteur de l'image originale
        // pour ne pas déformer le poisson.
        double largeur = hauteur * 120 / 104;

        return new Point2D(largeur, hauteur);
    }

    // Pas besoin de redéfinir update puisque la physique
    // de la classe Objets suffit pour déplacer les poissons.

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