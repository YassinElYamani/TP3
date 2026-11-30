package org.example;

import javafx.scene.input.KeyCode;
import java.util.HashSet;
import java.util.Set;


public class Input {

    // Le HashSet garde les touches enfoncées sans avoir de doublons.
    // Il est static pour que toutes les classes utilisent le même clavier.
    private static Set<KeyCode> touches = new HashSet<>();

    public static boolean isKeyPressed(KeyCode code) {
        return touches.contains(code);
    }

    public static void setKeyPressed(KeyCode code, boolean appuie) {

        // On ajoute la touche quand elle est enfoncée
        // et on la retire quand elle est relâchée.
        if (appuie) {

            touches.add(code);

        } else {
            touches.remove(code);
        }
    }

    public static void vider() {

        // Évite que le joueur bouge tout seul si une touche
        // était encore enfoncée au moment de quitter la partie.
        touches.clear();
    }
}