package org.example;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.Random;

public class Partie {

    private Joueur joueur;
    private Camera camera;

    private Random random = new Random();
    private ArrayList<PoissonEnemis> poissons = new ArrayList<>();

    private int numeroNiveau = 1;
    private double tempsDepuisDernierGroupe = 0;

    private boolean collisionEnCours = false;

    public Partie() {
        joueur = new Joueur();
        camera = new Camera();
    }

    public void update(double deltaTemps) {
        joueur.update(deltaTemps);

        genererPoissons(deltaTemps);
        updatePoissons(deltaTemps);
        verifierCollisions();
        supprimerPoissons();
    }

    private void genererPoissons(double deltaTemps) {
        tempsDepuisDernierGroupe += deltaTemps;

        // Le délai entre les groupes diminue à chaque niveau.
        double delai = 0.75 + 1 / Math.sqrt(numeroNiveau);

        if (tempsDepuisDernierGroupe >= delai) {
            creerGroupePoissons();
            tempsDepuisDernierGroupe -= delai;
        }
    }

    private void creerGroupePoissons() {
        // Chaque groupe contient entre un et cinq poissons.
        int nombrePoissons = random.nextInt(5) + 1;

        // Les poissons apparaissent à droite de la zone visible.
        double x = camera.getPositionCamera().getX()
                + MainJavaFX.LARGEUR_ECRAN;

        for (int i = 0; i < nombrePoissons; i++) {
            poissons.add(new PoissonEnemis(x, numeroNiveau));
        }
    }

    private void updatePoissons(double deltaTemps) {
        for (PoissonEnemis poisson : poissons) {
            poisson.update(deltaTemps);
        }
    }

    private void verifierCollisions() {
        boolean collisionDetectee = false;

        // Vérifie si un des poissons touche Gontrand.
        for (PoissonEnemis poisson : poissons) {
            if (joueur.enCollisionAvec(poisson)) {
                collisionDetectee = true;
            }
        }

        // Affiche un message seulement au début d'une collision.
        if (collisionDetectee && !collisionEnCours) {
            System.out.println("Gontrand a été touché !");
        }

        collisionEnCours = collisionDetectee;
    }

    private void supprimerPoissons() {
        // Parcourt la liste à l'envers pour éviter de sauter
        // des éléments lors de leur suppression.
        for (int i = poissons.size() - 1; i >= 0; i--) {
            PoissonEnemis poisson = poissons.get(i);

            // Retire les poissons qui ne pourront plus revenir à l'écran.
            if (poisson.getDroite() < camera.getPositionCamera().getX()
                    || poisson.getBas() < 0
                    || poisson.getHaut() > MainJavaFX.HAUTEUR_ECRAN) {

                poissons.remove(i);
            }
        }
    }

    public void draw(GraphicsContext context) {
        // Redessine le fond pour effacer les dessins précédents.
        context.setFill(Color.hsb(205, 0.84, 1.0));
        context.fillRect(
                0, 0,
                MainJavaFX.LARGEUR_ECRAN,
                MainJavaFX.HAUTEUR_ECRAN
        );

        for (PoissonEnemis poisson : poissons) {
            poisson.draw(context, camera);
        }

        joueur.draw(context, camera);
    }
}