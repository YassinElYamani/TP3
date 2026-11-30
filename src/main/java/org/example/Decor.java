package org.example;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.util.Random;

public class Decor extends Objets {

    private static final Random random = new Random();

    private static final Image[] IMAGES = {
            new Image("/images/decor1.png"),
            new Image("/images/decor2.png"),
            new Image("/images/decor3.png"),
            new Image("/images/decor4.png"),
            new Image("/images/decor5.png"),
            new Image("/images/decor6.png")
    };

    private Image image;

    public Decor(double x) {

        // Le décor dépasse de 10 pixels sous l'écran
        // pour donner l'impression qu'il est dans le sol.
        super(new Point2D(x,MainJavaFX.HAUTEUR_ECRAN - 119 + 10), new Point2D(80, 119));

        int index = random.nextInt(IMAGES.length);

        image = IMAGES[index];
    }

    @Override
    public void draw(GraphicsContext context, Camera camera) {

        Point2D coordoEcran = camera.coordoEcran(position);

        context.drawImage(image, coordoEcran.getX(), coordoEcran.getY(), taille.getX(), taille.getY());
    }
}