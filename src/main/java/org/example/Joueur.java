package org.example;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;

public class Joueur extends Objets {

    private static final double ACCELERATION = 1000;
    private static final double DECELERATION = 500;
    private static final double VITESSE_MAX = 300;

    public static final int VIES_MAX = 4;

    private int vies = VIES_MAX;
    private double tempsInvincible = 0;

    private Image imageRepos = new Image("/images/gontrand.png");
    private Image imageAvant = new Image("/images/gontrand-avant.png");
    private Image imageOutch = new Image("/images/gontrand-outch.png");

    public Joueur() {
        // On soustrait la hauteur du joueur avant de diviser par 2
        // pour que son image soit centrée verticalement.
        super(
                new Point2D(0, (MainJavaFX.HAUTEUR_ECRAN - 90) / 2),
                new Point2D(102, 90)
        );
    }

    @Override
    public void update(double deltaTemps) {

        // Évite une division par zéro dans le calcul du ralentissement.
        if (deltaTemps <= 0) {
            return;
        }

        updateInvincibilite(deltaTemps);
        gererInput(deltaTemps);

        // On limite la vitesse avant de déplacer le joueur.
        updateVelocite(deltaTemps);
        limiterVitesse();
        updatePosition(deltaTemps);
    }

    private void gererInput(double deltaTemps) {
        boolean gauche = Input.isKeyPressed(KeyCode.LEFT);
        boolean droite = Input.isKeyPressed(KeyCode.RIGHT);
        boolean haut = Input.isKeyPressed(KeyCode.UP);
        boolean bas = Input.isKeyPressed(KeyCode.DOWN);

        // Même méthode pour les axes X et Y pour éviter
        // de répéter le calcul de l'accélération.
        double ax = calculerAcceleration(
                gauche, droite, velocite.getX(), deltaTemps
        );

        double ay = calculerAcceleration(
                haut, bas, velocite.getY(), deltaTemps
        );

        acceleration = new Point2D(ax, ay);
    }

    private double calculerAcceleration(boolean negatif,
                                        boolean positif,
                                        double vitesse,
                                        double deltaTemps) {

        // Négatif représente la gauche ou le haut.
        // Positif représente la droite ou le bas.
        if (negatif && !positif) {
            return -ACCELERATION;
        }

        if (positif && !negatif) {
            return ACCELERATION;
        }

        // Si aucune touche ou les deux touches sont enfoncées,
        // on ralentit dans le sens opposé à la vitesse.
        if (vitesse > 0) {

            // Si la décélération risque de faire dépasser zéro,
            // on calcule juste ce qu'il faut pour arrêter le joueur.
            if (vitesse <= DECELERATION * deltaTemps) {
                return -vitesse / deltaTemps;
            }

            return -DECELERATION;
        }

        if (vitesse < 0) {

            // Même principe, mais dans l'autre direction.
            if (-vitesse <= DECELERATION * deltaTemps) {
                return -vitesse / deltaTemps;
            }

            return DECELERATION;
        }

        return 0;
    }

    private void limiterVitesse() {

        // Math.clamp garde la vitesse entre -300 et 300
        // indépendamment sur chaque axe.
        velocite = new Point2D(
                Math.clamp(velocite.getX(), -VITESSE_MAX, VITESSE_MAX),
                Math.clamp(velocite.getY(), -VITESSE_MAX, VITESSE_MAX)
        );
    }

    public void limiterPosition(Camera camera) {

        // La limite de gauche dépend de la caméra.
        // On soustrait la largeur du joueur à la limite de droite.
        double x = Math.clamp(position.getX(), camera.getPositionCamera().getX(), Partie.LARGEUR_NIVEAU - taille.getX()
        );

        double y = Math.clamp(
                position.getY(),
                0,
                MainJavaFX.HAUTEUR_ECRAN - taille.getY()
        );

        // Si clamp a modifié la position, le joueur dépassait
        // un bord. On annule seulement la vitesse sur cet axe.
        if (x != position.getX()) {
            velocite = new Point2D(0, velocite.getY());
        }

        if (y != position.getY()) {
            velocite = new Point2D(velocite.getX(), 0);
        }

        position = new Point2D(x, y);
    }

    private void updateInvincibilite(double deltaTemps) {

        // Le compteur diminue avec le temps écoulé entre les images.
        if (tempsInvincible > 0) {
            tempsInvincible -= deltaTemps;

            if (tempsInvincible < 0) {
                tempsInvincible = 0;
            }
        }
    }

    public boolean estInvincible() {
        return tempsInvincible > 0;
    }

    public void perdreVie() {

        // Après une collision, le joueur est protégé pendant
        // 2 secondes pour ne pas perdre toutes ses vies d'un coup.
        if (!estInvincible() && vies > 0) {
            vies--;
            tempsInvincible = 2;
        }
    }

    public int getVies() {
        return vies;
    }

    public void restaurerVies() {
        vies = VIES_MAX;
    }

    public boolean estMort() {
        return vies <= 0;
    }

    public void reinitialiserPosition() {

        // On garde le même joueur pour conserver ses vies
        // lorsqu'il passe au prochain niveau.
        position = new Point2D(
                0, (MainJavaFX.HAUTEUR_ECRAN - taille.getY()) / 2
        );

        velocite = new Point2D(0, 0);
        acceleration = new Point2D(0, 0);
    }

    @Override
    public void draw(GraphicsContext context, Camera camera) {

        Point2D coordoEcran = camera.coordoEcran(position);

        Image image = imageRepos;

        // Une vitesse positive en X signifie que le joueur avance.
        if (velocite.getX() > 0) {
            image = imageAvant;
        }

        if (estInvincible()) {
            image = imageOutch;

            double tempsEcoule = 2 - tempsInvincible;

            // Un cycle de clignotement dure 0,5 seconde.
            // Le modulo donne le temps écoulé dans le cycle.
            // On ne dessine pas le joueur durant la deuxième moitié.
            if (tempsEcoule % 0.5 >= 0.25) {
                return;
            }
        }

        context.drawImage(
                image,
                coordoEcran.getX(),
                coordoEcran.getY(),
                taille.getX(),
                taille.getY()
        );
    }
}