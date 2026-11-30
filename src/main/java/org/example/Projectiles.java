package org.example;
import javafx.geometry.Point2D;
import java.util.ArrayList;
import java.util.List;
/** Un projectile est centré sur le point de tir fourni à son constructeur. */
public abstract class Projectiles extends Objets {
    public enum Type {
        ETOILE,HIPPOCAMPE,SARDINE
    }
    private final Type type;
    protected Projectiles(Type type, Point2D centre, double largeur) {
        private final Type type;

    protected Projectiles(Type type, Point2D centre, double largeur,
        double hauteur, String nomImage) {
            super(centre.subtract(largeur / 2, hauteur / 2),
                    largeur, hauteur, nomImage);

            this.type = type;
        }

        public Type getType() {
            return type;
        }

        /** Le projectile doit être entièrement hors écran pour être supprimé. */
        public boolean estHorsEcran(double cameraX,
        double largeurEcran,
        double hauteurEcran) {
            return position.getX() + largeur < cameraX
                    || position.getX() > cameraX + largeurEcran
                    || position.getY() + hauteur < 0
                    || position.getY() > hauteurEcran;
        }

        /** Le délai entre les tirs est géré par le lanceur existant. */
        public static ArrayList<Projectiles> creerSalve(
                Type type,
                Point2D centre,
                List<PoissonEnemis> poissons,
        double hauteurJeu) {

            ArrayList<Projectiles> salve = new ArrayList<>();
            switch (type) {
                case ETOILE -> salve.add(new Etoiles(centre));

                case HIPPOCAMPE -> {
                    for (int i = 0; i < 3; i++) {
                        salve.add(new Hippocampes(centre));
                    }
                }

                case SARDINE ->
                        salve.add(new Sardines(centre, poissons, hauteurJeu));
            }

            return salve;
    }
}
