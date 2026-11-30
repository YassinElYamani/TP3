package org.example;
import javafx.geometry.Point2D;
import java.util.concurrent.ThreadLocalRandom;
public class Baril extends Objets {
    private static final double PERIODE = 3;

    private final double hauteurJeu;

    private double tempsEcoule;
    private boolean utilise;

    public Baril(double largeurNiveau, double hauteurJeu) {
        super(Point2D.ZERO, 70, 83, "baril.png");

        if (!Double.isFinite(largeurNiveau)
                || largeurNiveau <= largeur
                || !Double.isFinite(hauteurJeu)
                || hauteurJeu <= hauteur) {

            throw new IllegalArgumentException(
                    "Le niveau doit être plus grand que le baril."
            );
        }this.hauteurJeu = hauteurJeu;

        double x = ThreadLocalRandom.current().nextDouble(
                largeurNiveau / 5,
                4 * largeurNiveau / 5
        );

        position = new Point2D(x, (hauteurJeu - hauteur) / 2);
    }

    @Override
    public void update(double deltaTemps) {
        verifierDeltaTemps(deltaTemps);

        tempsEcoule += deltaTemps;

        double amplitude = (hauteurJeu - hauteur) / 2;

        double y = amplitude
                * Math.sin(2 * Math.PI * tempsEcoule / PERIODE)
                + amplitude;

        position = new Point2D(position.getX(), y);
    }

    /** À appeler après une collision avec le joueur. */
    public Projectiles.Type utiliser(Projectiles.Type typeActuel) {
        java.util.Objects.requireNonNull(typeActuel);

        if (utilise) {
            return typeActuel;
        }

        Projectiles.Type[] types = Projectiles.Type.values();

        int decalage = ThreadLocalRandom.current().nextInt(
                1,
                types.length
        );

        Projectiles.Type nouveau =
                types[(typeActuel.ordinal() + decalage) % types.length];

        utilise = true;
        nomImage = "baril-ouvert.png";

        return nouveau;
    }

    public boolean estUtilise() {
        return utilise;
    }
}