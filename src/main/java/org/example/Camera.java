package org.example;

import javafx.geometry.Point2D;

public class Camera {

    private Point2D positionCamera = new Point2D(0, 0);

    public void update(Joueur joueur) {

        // La caméra suit Gontrand lorsqu'il dépasse 20 % de l'écran.
        double limite = MainJavaFX.LARGEUR_ECRAN * 0.2;

        double nouvellePosition = joueur.getGauche() - limite;

        // La caméra ne peut jamais reculer.
        if (nouvellePosition > positionCamera.getX()) {

            double positionMax = Partie.LARGEUR_NIVEAU
                    - MainJavaFX.LARGEUR_ECRAN;

            // Empêche la caméra de dépasser la fin du niveau.
            if (nouvellePosition > positionMax) {
                nouvellePosition = positionMax;
            }

            positionCamera = new Point2D(nouvellePosition, 0);
        }
    }

    public Point2D coordoEcran(Point2D positionMonde) {

        // Convertit les coordonnées du niveau en coordonnées d'écran.
        return positionMonde.subtract(positionCamera);
    }

    public Point2D getPositionCamera() {
        return positionCamera;
    }

    public void setPositionCamera(Point2D positionCamera) {
        this.positionCamera = positionCamera;
    }

    public void reinitialiser() {
        // Replace la caméra au début du niveau.
        positionCamera = new Point2D(0, 0);
    }
}