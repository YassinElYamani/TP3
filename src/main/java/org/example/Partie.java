package org.example;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.input.KeyCode;
import javafx.scene.image.Image;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

import java.util.ArrayList;
import java.util.Random;

public class Partie {

    public static final double LARGEUR_NIVEAU =
            MainJavaFX.LARGEUR_ECRAN * 8;

    private Joueur joueur;
    private Camera camera;
    private Baril baril;

    private Color couleurFond;

    private Random random = new Random();

    private ArrayList<PoissonEnemis> poissons = new ArrayList<>();
    private ArrayList<Projectiles> projectiles = new ArrayList<>();
    private ArrayList<Decor> decors = new ArrayList<>();

    private int numeroNiveau = 1;

    private double tempsDepuisDernierGroupe = 0;
    private double tempsDepuisDernierTir = 0.5;
    private double tempsAffichageNiveau = 4;
    private double tempsFinPartie = 0;

    private boolean modeDebug = false;
    private boolean toucheDPrecedente = false;

    private boolean pause = false;
    private boolean touchePPrecedente = false;

    private boolean toucheRPrecedente = false;
    private boolean toucheTPrecedente = false;

    private boolean modeChamp = false;
    private boolean toucheFPrecedente = false;

    private Image imageEtoile = new Image("/images/etoile.png");
    private Image imageHippocampe = new Image("/images/hippocampe.png");
    private Image imageSardine = new Image("/images/sardines.png");

    // 1 : étoile, 2 : hippocampes, 3 : sardine.
    private int typeProjectile = 1;

    public Partie() {

        joueur = new Joueur();
        camera = new Camera();

        creerNiveau();
    }

    private void creerNiveau() {

        // Nouvelle teinte de bleu à chaque niveau.
        double teinte = 190 + random.nextDouble() * 80;

        couleurFond = Color.hsb(teinte, 0.84, 1.0);

        // Le baril apparaît entre 20 % et 80 % du niveau.
        double xBaril = LARGEUR_NIVEAU * (0.2 + random.nextDouble() * 0.6);

        baril = new Baril(xBaril);

        creerDecors();
    }

    private void creerDecors() {

        decors.clear();
        double x = 0;
        while (x < LARGEUR_NIVEAU) {

            decors.add(new Decor(x));

            // 80 pixels pour la largeur du décor, puis
            // un espace aléatoire entre 50 et 100 pixels.
            x += 80 + 50 + random.nextDouble() * 50;
        }
    }

    public void update(double deltaTemps) {

        gererDebug();
        gererDebugChamp();

        // Arrête la logique du jeu pendant les 3 secondes
        // où le message de fin de partie est affiché.
        if (joueur.estMort()) {

            tempsFinPartie += deltaTemps;

            return;
        }

        gererPause();
        gererRaccourcisDebug();

        if (pause) {
            return;
        }

        updateAffichageNiveau(deltaTemps);

        joueur.update(deltaTemps);
        joueur.limiterPosition(camera);

        camera.update(joueur);

        if (joueur.getDroite() >= LARGEUR_NIVEAU) {
            niveauSuivant();
            return;
        }

        baril.update(deltaTemps);

        genererPoissons(deltaTemps);
        updatePoissons(deltaTemps);
        gererTir(deltaTemps);
        updateProjectiles(deltaTemps);
        supprimerProjectiles();

        verifierCollisionProjectiles();
        verifierCollisions();
        verifierCollisionBaril();

        supprimerPoissons();
        supprimerDecors();
    }

    public boolean estTerminee() {

        return joueur.estMort() && tempsFinPartie >= 3;
    }

    private void gererDebug() {

        boolean toucheD = Input.isKeyPressed(KeyCode.D);

        if (toucheD && !toucheDPrecedente) {
            modeDebug = !modeDebug;
        }

        toucheDPrecedente = toucheD;
    }

    private void gererDebugChamp() {

        boolean toucheF = Input.isKeyPressed(KeyCode.F);

        // Même principe que le mode debug avec D.
        if (toucheF && !toucheFPrecedente) {
            modeChamp = !modeChamp;
        }

        toucheFPrecedente = toucheF;
    }

    private void gererRaccourcisDebug() {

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

        if (toucheR && !toucheRPrecedente) {
            joueur.restaurerVies();
        }

        if (toucheT && !toucheTPrecedente) {
            niveauSuivant();
        }

        toucheRPrecedente = toucheR;
        toucheTPrecedente = toucheT;
    }

    private void gererPause() {

        boolean toucheP = Input.isKeyPressed(KeyCode.P);

        if (toucheP && !touchePPrecedente) {
            pause = !pause;
        }

        touchePPrecedente = toucheP;
    }

    private void updateAffichageNiveau(double deltaTemps) {

        if (tempsAffichageNiveau > 0) {

            tempsAffichageNiveau -= deltaTemps;

            if (tempsAffichageNiveau < 0) {
                tempsAffichageNiveau = 0;
            }
        }
    }

    private void niveauSuivant() {

        numeroNiveau++;

        // On retire les objets de l'ancien niveau.
        poissons.clear();
        projectiles.clear();

        // On garde les vies et le type de projectile.
        joueur.reinitialiserPosition();
        camera.reinitialiser();

        tempsDepuisDernierGroupe = 0;
        tempsAffichageNiveau = 4;

        creerNiveau();
    }

    private void genererPoissons(double deltaTemps) {

        tempsDepuisDernierGroupe += deltaTemps;

        double delai = 0.75 + 1 / Math.sqrt(numeroNiveau);

        if (tempsDepuisDernierGroupe >= delai) {

            creerGroupePoissons();

            tempsDepuisDernierGroupe -= delai;
        }
    }

    private void creerGroupePoissons() {

        int nombrePoissons = random.nextInt(5) + 1;

        double x = camera.getPositionCamera().getX() + MainJavaFX.LARGEUR_ECRAN;

        for (int i = 0; i < nombrePoissons; i++) {

            poissons.add(new PoissonEnemis(x, numeroNiveau));
        }
    }

    private void updatePoissons(double deltaTemps) {

        for (PoissonEnemis poisson : poissons) {

            poisson.update(deltaTemps);
        }
    }

    private void gererTir(double deltaTemps) {

        tempsDepuisDernierTir += deltaTemps;

        // On doit attendre au moins 0,5 seconde entre deux tirs.
        if (Input.isKeyPressed(KeyCode.SPACE) && tempsDepuisDernierTir >= 0.5) {

            lancerProjectile();

            tempsDepuisDernierTir = 0;
        }
    }

    private void lancerProjectile() {

        Point2D centre = joueur.getCentre();

        if (typeProjectile == 1) {

            projectiles.add(new Etoiles(centre));

        } else if (typeProjectile == 2) {

            // Chaque hippocampe a sa propre amplitude
            // et sa propre période.
            for (int i = 0; i < 3; i++) {

                projectiles.add(new Hippocampes(centre));
            }

        } else if (typeProjectile == 3) {

            // La sardine a besoin des poissons pour calculer
            // le champ électrique à chaque update.
            projectiles.add(new Sardines(centre, poissons));
        }
    }

    private void updateProjectiles(double deltaTemps) {

        // Grâce à l'héritage, chaque projectile utilise
        // sa propre version de update.
        for (Projectiles projectile : projectiles) {

            projectile.update(deltaTemps);
        }
    }

    private void verifierCollisionProjectiles() {

        // On parcourt les poissons à l'envers puisqu'on peut
        // les supprimer lorsqu'un projectile les touche.
        for (int i = poissons.size() - 1; i >= 0; i--) {

            PoissonEnemis poisson = poissons.get(i);

            for (Projectiles projectile : projectiles) {

                if (projectile.enCollisionAvec(poisson)) {

                    poissons.remove(i);

                    // Le projectile continue son déplacement.
                    // On arrête seulement de vérifier ce poisson.
                    break;
                }
            }
        }
    }

    private void verifierCollisions() {

        if (joueur.estInvincible()) {
            return;
        }

        for (PoissonEnemis poisson : poissons) {

            if (joueur.enCollisionAvec(poisson)) {

                joueur.perdreVie();

                break;
            }
        }
    }

    private void verifierCollisionBaril() {

        // Un baril déjà ouvert ne peut plus changer le projectile.
        if (!baril.estOuvert() && joueur.enCollisionAvec(baril)) {

            int nouveauProjectile = random.nextInt(3) + 1;

            // On recommence le tirage si on obtient
            // le projectile que le joueur possède déjà.
            while (nouveauProjectile == typeProjectile) {

                nouveauProjectile = random.nextInt(3) + 1;
            }

            typeProjectile = nouveauProjectile;

            baril.ouvrir();
        }
    }

    private void supprimerPoissons() {

        for (int i = poissons.size() - 1; i >= 0; i--) {

            PoissonEnemis poisson = poissons.get(i);

            if (poisson.getDroite() < camera.getPositionCamera().getX()
                    || poisson.getBas() < 0
                    || poisson.getHaut() > MainJavaFX.HAUTEUR_ECRAN) {

                poissons.remove(i);
            }
        }
    }

    private void supprimerProjectiles() {

        double gauche = camera.getPositionCamera().getX();

        double droite = gauche + MainJavaFX.LARGEUR_ECRAN;

        // Les projectiles sont supprimés quand ils ne sont
        // plus du tout visibles dans la fenêtre.
        for (int i = projectiles.size() - 1; i >= 0; i--) {

            Projectiles projectile = projectiles.get(i);

            if (projectile.getDroite() < gauche
                    || projectile.getGauche() > droite
                    || projectile.getBas() < 0
                    || projectile.getHaut() > MainJavaFX.HAUTEUR_ECRAN) {

                projectiles.remove(i);
            }
        }
    }

    private void supprimerDecors() {

        // La caméra ne recule jamais, donc les anciens
        // décors ne seront plus utilisés.
        for (int i = decors.size() - 1; i >= 0; i--) {

            Decor decor = decors.get(i);

            if (decor.getDroite() < camera.getPositionCamera().getX()) {

                decors.remove(i);
            }
        }
    }

    public void draw(GraphicsContext context) {

        context.setFill(couleurFond);

        context.fillRect(
                0, 0,
                MainJavaFX.LARGEUR_ECRAN,
                MainJavaFX.HAUTEUR_ECRAN
        );

        // Le décor est dessiné en premier pour rester
        // derrière les poissons et les projectiles.
        for (Decor decor : decors) {

            decor.draw(context, camera);
        }

        baril.draw(context, camera);

        for (PoissonEnemis poisson : poissons) {

            poisson.draw(context, camera);
        }

        for (Projectiles projectile : projectiles) {

            projectile.draw(context, camera);
        }

        joueur.draw(context, camera);

        if (modeChamp) {

            drawChampElectrique(context);
        }

        drawBarreVie(context);
        drawProjectile(context);

        if (!joueur.estMort()) {

            drawNumeroNiveau(context);
        }

        if (modeDebug) {

            drawDebug(context);
        }

        if (joueur.estMort()) {

            drawFinPartie(context);

        } else if (pause) {

            drawPause(context);
        }
    }

    private void drawChampElectrique(GraphicsContext context) {

        double gauche = camera.getPositionCamera().getX();

        double droite = gauche + MainJavaFX.LARGEUR_ECRAN;

        // On calcule le champ tous les 50 pixels,
        // mais seulement dans la partie visible du niveau.
        for (double x = 0; x < LARGEUR_NIVEAU; x += 50) {

            if (x >= gauche && x <= droite) {

                for (double y = 0;
                     y < MainJavaFX.HAUTEUR_ECRAN;
                     y += 50) {

                    Point2D positionMonde = new Point2D(x, y);

                    Point2D positionEcran =
                            camera.coordoEcran(positionMonde);

                    Point2D champ = Sardines.champElectrique(
                            poissons, positionMonde
                    );

                    // On agrandit les flèches pour mieux voir
                    // le champ sans modifier la physique.
                    UtilitairesDessins.dessinerVecteurForce(positionEcran, champ, context);
                }
            }
        }

        // Affiche aussi le vecteur d'accélération des sardines.
        for (Projectiles projectile : projectiles) {

            if (projectile instanceof Sardines) {

                Point2D positionEcran =
                        camera.coordoEcran(projectile.getCentre());

                UtilitairesDessins.dessinerVecteurForce(
                        positionEcran,
                        projectile.getAcceleration(),
                        context
                );
            }
        }
    }

    private void drawBarreVie(GraphicsContext context) {

        double largeurBarre = 150;
        double hauteurBarre = 15;

        double largeurRemplie =
                largeurBarre * joueur.getVies() / Joueur.VIES_MAX;

        context.setFill(Color.WHITE);
        context.setStroke(Color.WHITE);

        context.fillRect(10, 10, largeurRemplie, hauteurBarre);

        context.strokeRect(10, 10, largeurBarre, hauteurBarre);
    }

    private void drawProjectile(GraphicsContext context) {

        if (typeProjectile == 1) {

            context.drawImage(imageEtoile, 170, 5, 36, 35);

        } else if (typeProjectile == 2) {

            context.drawImage(imageHippocampe, 170, 5, 20, 36);

        } else if (typeProjectile == 3) {

            context.drawImage(imageSardine, 170, 5, 35, 29);
        }
    }

    private void drawNumeroNiveau(GraphicsContext context) {

        if (tempsAffichageNiveau > 0) {

            context.setFill(Color.WHITE);
            context.setFont(new Font(40));
            context.setTextAlign(TextAlignment.CENTER);

            context.fillText(
                    "NIVEAU " + numeroNiveau,
                    MainJavaFX.LARGEUR_ECRAN / 2,
                    MainJavaFX.HAUTEUR_ECRAN / 2
            );

            context.setTextAlign(TextAlignment.LEFT);
        }
    }

    private void drawPause(GraphicsContext context) {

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

        joueur.drawDebug(context, camera);

        baril.drawDebug(context, camera);

        for (PoissonEnemis poisson : poissons) {

            poisson.drawDebug(context, camera);
        }

        for (Projectiles projectile : projectiles) {

            projectile.drawDebug(context, camera);
        }

        double x = MainJavaFX.LARGEUR_ECRAN * 0.2;

        context.setStroke(Color.YELLOW);

        context.strokeLine(x, 0, x, MainJavaFX.HAUTEUR_ECRAN);

        double progression =
                joueur.getDroite() / LARGEUR_NIVEAU * 100;

        context.setFill(Color.WHITE);
        context.setFont(new Font(14));

        context.fillText(
                "Poissons : " + poissons.size(), 10, 60
        );

        context.fillText(
                "Projectiles : " + projectiles.size(), 10, 80
        );

        context.fillText(
                "Progression : " + Math.round(progression) + "%",
                10, 100
        );

        context.fillText(
                "Vies : " + joueur.getVies(), 10, 120
        );
    }
}