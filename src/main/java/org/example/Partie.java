package org.example;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Partie {

    private Joueur joueur;
    private Camera camera;

    public Partie() {
        joueur = new Joueur();
        camera = new Camera();
    }

    public void update(double deltaTemps) {
        joueur.update(deltaTemps);
    }

    public void draw(GraphicsContext context) {
        // Redessine le fond pour effacer les dessins précédents.
        context.setFill(Color.hsb(205, 0.84, 1.0));
        context.fillRect(
                0, 0,
                MainJavaFX.LARGEUR_ECRAN,
                MainJavaFX.HAUTEUR_ECRAN
        );

        joueur.draw(context, camera);
    }
}