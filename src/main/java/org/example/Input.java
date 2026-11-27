package org.example;

import javafx.scene.input.KeyCode;
import java.util.HashSet;
import java.util.Set;

public class Input {

    // Contient toutes les touches actuellement enfoncées.
    private static Set<KeyCode> touches = new HashSet<>();

    public static boolean isKeyPressed(KeyCode code) {
        return touches.contains(code);
    }

    public static void setKeyPressed(KeyCode code, boolean appuie) {
        // Ajoute la touche lorsqu'elle est enfoncée
        // et la retire lorsqu'elle est relâchée.
        if (appuie) {
            touches.add(code);
        } else {
            touches.remove(code);
        }
    }
}