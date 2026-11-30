package org.example;

import javafx.geometry.Point2D;

public class Camera {

    private Point2D positionCamera = new Point2D(0, 0);

    public void update(Joueur joueur) {

        // La caméra commence à suivre le joueur à 180 pixels,
        // soit 20 % de la largeur de l'écran.
        double limite = MainJavaFX.LARGEUR_ECRAN * 0.2;

        // On soustrait la limite pour garder le joueur
        // à 20 % de l'écran lorsqu'il avance.
        double nouvellePosition = joueur.getGauche() - limite;

        // La caméra avance seulement si sa nouvelle position
        // est plus grande que sa position actuelle.
        if (nouvellePosition > positionCamera.getX()) {

            // La caméra doit encore pouvoir afficher les 900
            // derniers pixels du niveau sans dépasser la fin.
            double positionMax = Partie.LARGEUR_NIVEAU
                    - MainJavaFX.LARGEUR_ECRAN;

            if (nouvellePosition > positionMax) {
                nouvellePosition = positionMax;
            }

            positionCamera = new Point2D(nouvellePosition, 0);
        }


    }

    public Point2D coordoEcran(Point2D positionMonde) {

        // Les objets gardent leur vraie position dans le niveau.
        // On soustrait la caméra seulement pour savoir où les dessiner.
        return positionMonde.subtract(positionCamera);
    }

    public Point2D getPositionCamera() {
        return positionCamera;
    }

    public void setPositionCamera(Point2D positionCamera) {
        this.positionCamera = positionCamera;
    }

    public void reinitialiser() {
        // Replace la caméra au début du prochain niveau.
        positionCamera = new Point2D(0, 0);
    }
}