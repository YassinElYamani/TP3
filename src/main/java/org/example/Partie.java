package org.example;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.input.KeyCode;
import javafx.scene.image.Image;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

import java.util.ArrayList;
import java.util.Random;

// Gère le déroulement de la partie et les interactions entre les objets.
public class Partie {

    public static final double LARGEUR_NIVEAU =
            MainJavaFX.LARGEUR_ECRAN * 8;

    private Joueur joueur;
    private Camera camera;

    private Random random = new Random();

    // ArrayList puisque le nombre de poissons change durant le jeu.
    private ArrayList<PoissonEnemis> poissons = new ArrayList<>();

    private int numeroNiveau = 1;

    private double tempsDepuisDernierGroupe = 0;
    private double tempsAffichageNiveau = 4;
    private double tempsFinPartie = 0;

    private boolean modeDebug = false;
    private boolean toucheDPrecedente = false;

    private boolean pause = false;
    private boolean touchePPrecedente = false;

    private boolean toucheRPrecedente = false;
    private boolean toucheTPrecedente = false;

    private Image imageEtoile = new Image("/images/etoile.png");
    private Image imageHippocampe = new Image("/images/hippocampe.png");
    private Image imageSardine = new Image("/images/sardines.png");

    // 1 : étoile, 2 : hippocampes, 3 : sardine.
    private int typeProjectile = 1;

    public Partie() {
        // Chaque nouvelle partie possède son propre joueur et sa caméra.
        joueur = new Joueur();
        camera = new Camera();
    }

    public void update(double deltaTemps) {

        gererDebug();

        // Quand le joueur meurt, on arrête les déplacements
        // mais on continue de compter les 3 secondes de fin.
        if (joueur.estMort()) {
            tempsFinPartie += deltaTemps;
            return;
        }

        // On vérifie la touche P avant le return pour pouvoir
        // sortir de la pause même quand le jeu est arrêté.
        gererPause();
        gererRaccourcisDebug();

        if (pause) {
            return;
        }

        updateAffichageNiveau(deltaTemps);

        // On déplace le joueur avant d'ajuster la caméra.
        joueur.update(deltaTemps);
        joueur.limiterPosition(camera);

        camera.update(joueur);

        // Le niveau se termine quand le côté droit du joueur
        // touche la fin du niveau.
        if (joueur.getDroite() >= LARGEUR_NIVEAU) {
            niveauSuivant();
            return;
        }

        // Les collisions sont vérifiées après les déplacements
        // pour utiliser les nouvelles positions des poissons.
        genererPoissons(deltaTemps);
        updatePoissons(deltaTemps);
        verifierCollisions();
        supprimerPoissons();
    }

    public boolean estTerminee() {

        // La mort du joueur et la fin de la partie sont séparées
        // pour laisser le message à l'écran pendant 3 secondes.
        return joueur.estMort() && tempsFinPartie >= 3;
    }

    private void gererDebug() {
        boolean toucheD = Input.isKeyPressed(KeyCode.D);

        // Vérifie que la touche vient d'être enfoncée pour ne pas
        // inverser le mode à chaque update si on maintient D.
        if (toucheD && !toucheDPrecedente) {
            modeDebug = !modeDebug;
        }

        toucheDPrecedente = toucheD;
    }

    private void gererRaccourcisDebug() {

        // Pour l'instant, ces touches changent le type sélectionné.
        if (Input.isKeyPressed(KeyCode.Q)) {
            typeProjectile = 1;
        }

        if (Input.isKeyPressed(KeyCode.W)) {
            typeProjectile = 2;
        }

        if (Input.isKeyPressed(KeyCode.E)) {
            typeProjectile = 3;
        }

        boolean toucheR = Input.isKeyPressed(KeyCode.R);
        boolean toucheT = Input.isKeyPressed(KeyCode.T);

        // Restaure les vies lorsque la touche R est enfoncée.
        if (toucheR && !toucheRPrecedente) {
            joueur.restaurerVies();
        }

        // Même principe que pour D, sinon maintenir T
        // ferait passer plusieurs niveaux par seconde.
        if (toucheT && !toucheTPrecedente) {
            niveauSuivant();
        }

        toucheRPrecedente = toucheR;
        toucheTPrecedente = toucheT;
    }

    private void gererPause() {
        boolean toucheP = Input.isKeyPressed(KeyCode.P);

        // Inverse la valeur de pause une seule fois par pression.
        if (toucheP && !touchePPrecedente) {
            pause = !pause;
        }

        touchePPrecedente = toucheP;
    }

    private void updateAffichageNiveau(double deltaTemps) {

        // Le texte disparaît lorsque le compteur atteint zéro.
        if (tempsAffichageNiveau > 0) {
            tempsAffichageNiveau -= deltaTemps;

            if (tempsAffichageNiveau < 0) {
                tempsAffichageNiveau = 0;
            }
        }
    }

    private void niveauSuivant() {
        numeroNiveau++;

        // On retire les poissons de l'ancien niveau.
        poissons.clear();

        // On garde les vies et le type de projectile du joueur.
        joueur.reinitialiserPosition();
        camera.reinitialiser();

        tempsDepuisDernierGroupe = 0;
        tempsAffichageNiveau = 4;
    }

    private void genererPoissons(double deltaTemps) {
        tempsDepuisDernierGroupe += deltaTemps;

        // Formule du TP : plus le niveau est élevé,
        // moins il y a de temps entre les groupes.
        double delai = 0.75 + 1 / Math.sqrt(numeroNiveau);

        if (tempsDepuisDernierGroupe >= delai) {
            creerGroupePoissons();

            // On soustrait le délai au lieu de remettre à zéro
            // pour garder le surplus de temps accumulé.
            tempsDepuisDernierGroupe -= delai;
        }
    }

    private void creerGroupePoissons() {

        // nextInt(5) donne de 0 à 4, donc on ajoute 1.
        int nombrePoissons = random.nextInt(5) + 1;

        // Le bord droit de l'écran dépend de la position
        // actuelle de la caméra dans le niveau.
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

        // Pas besoin de tester les collisions si le joueur
        // ne peut pas perdre de vie.
        if (joueur.estInvincible()) {
            return;
        }

        for (PoissonEnemis poisson : poissons) {

            // On réutilise la méthode de collision de la classe Objets.
            if (joueur.enCollisionAvec(poisson)) {
                joueur.perdreVie();

                // Une seule collision suffit, on peut quitter la boucle.
                break;
            }
        }
    }

    private void supprimerPoissons() {

        // On parcourt la liste à l'envers puisque les indices
        // changent quand on supprime un poisson.
        for (int i = poissons.size() - 1; i >= 0; i--) {

            PoissonEnemis poisson = poissons.get(i);

            // On retire seulement les poissons qui ne peuvent
            // plus revenir dans la zone visible du jeu.
            if (poisson.getDroite() < camera.getPositionCamera().getX()
                    || poisson.getBas() < 0
                    || poisson.getHaut() > MainJavaFX.HAUTEUR_ECRAN) {

                poissons.remove(i);
            }
        }
    }

    public void draw(GraphicsContext context) {

        // On redessine le fond à chaque image pour effacer
        // les anciennes positions des objets.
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

        // L'interface est dessinée après les poissons
        // pour qu'elle reste visible par-dessus le jeu.
        drawBarreVie(context);
        drawProjectile(context);

        if (!joueur.estMort()) {
            drawNumeroNiveau(context);
        }

        if (modeDebug) {
            drawDebug(context);
        }

        // Le message de fin de partie est prioritaire sur la pause.
        if (joueur.estMort()) {
            drawFinPartie(context);
        } else if (pause) {
            drawPause(context);
        }
    }

    private void drawBarreVie(GraphicsContext context) {

        double largeurBarre = 150;
        double hauteurBarre = 15;

        // La partie remplie est proportionnelle aux vies restantes.
        // Par exemple, 2 vies sur 4 donnent 75 pixels.
        double largeurRemplie =
                largeurBarre * joueur.getVies() / Joueur.VIES_MAX;

        context.setFill(Color.WHITE);
        context.setStroke(Color.WHITE);

        // Le contour garde toujours sa largeur de 150 pixels.
        context.fillRect(10, 10, largeurRemplie, hauteurBarre);
        context.strokeRect(10, 10, largeurBarre, hauteurBarre);
    }

    private void drawProjectile(GraphicsContext context) {

        // Affiche le projectile sélectionné à côté de la barre de vie.
        if (typeProjectile == 1) {
            context.drawImage(imageEtoile, 170, 5, 36, 35);

        } else if (typeProjectile == 2) {
            context.drawImage(imageHippocampe, 170, 5, 20, 36);

        } else if (typeProjectile == 3) {
            context.drawImage(imageSardine, 170, 5, 35, 29);
        }
    }

    private void drawNumeroNiveau(GraphicsContext context) {

        // Affiche le numéro seulement durant les 4 premières secondes.
        if (tempsAffichageNiveau > 0) {

            context.setFill(Color.WHITE);
            context.setFont(new Font(40));
            context.setTextAlign(TextAlignment.CENTER);

            context.fillText(
                    "NIVEAU " + numeroNiveau,
                    MainJavaFX.LARGEUR_ECRAN / 2,
                    MainJavaFX.HAUTEUR_ECRAN / 2
            );

            // Rétablit l'alignement pour les autres textes du jeu.
            context.setTextAlign(TextAlignment.LEFT);
        }
    }

    private void drawPause(GraphicsContext context) {

        // Rectangle noir avec 50 % d'opacité pour assombrir
        // le jeu tout en gardant les poissons visibles.
        context.setFill(Color.color(0, 0, 0, 0.5));

        context.fillRect(
                0, 0,
                MainJavaFX.LARGEUR_ECRAN,
                MainJavaFX.HAUTEUR_ECRAN
        );

        context.setFill(Color.WHITE);
        context.setFont(new Font(50));
        context.setTextAlign(TextAlignment.CENTER);

        context.fillText(
                "PAUSE",
                MainJavaFX.LARGEUR_ECRAN / 2,
                MainJavaFX.HAUTEUR_ECRAN / 2
        );

        context.setTextAlign(TextAlignment.LEFT);
    }

    private void drawFinPartie(GraphicsContext context) {

        context.setFill(Color.DARKRED);
        context.setFont(new Font(50));
        context.setTextAlign(TextAlignment.CENTER);

        context.fillText(
                "FIN DE PARTIE",
                MainJavaFX.LARGEUR_ECRAN / 2,
                MainJavaFX.HAUTEUR_ECRAN / 2
        );

        context.setTextAlign(TextAlignment.LEFT);
    }

    private void drawDebug(GraphicsContext context) {

        // Tous les poissons héritent de drawDebug dans Objets.
        joueur.drawDebug(context, camera);

        for (PoissonEnemis poisson : poissons) {
            poisson.drawDebug(context, camera);
        }

        // Ligne jaune pour vérifier à quel endroit
        // la caméra commence à suivre le joueur.
        double x = MainJavaFX.LARGEUR_ECRAN * 0.2;

        context.setStroke(Color.YELLOW);
        context.strokeLine(x, 0, x, MainJavaFX.HAUTEUR_ECRAN);

        // Rapport entre le côté droit du joueur et la largeur
        // totale du niveau, multiplié par 100.
        double progression =
                joueur.getDroite() / LARGEUR_NIVEAU * 100;

        context.setFill(Color.WHITE);
        context.setFont(new Font(14));

        context.fillText("Poissons : " + poissons.size(), 10, 60);

        // Compteur temporaire avant l'intégration des projectiles.
        context.fillText("Projectiles : 0", 10, 80);

        context.fillText(
                "Progression : " + Math.round(progression) + "%",
                10, 100
        );

        context.fillText("Vies : " + joueur.getVies(), 10, 120);
    }
}