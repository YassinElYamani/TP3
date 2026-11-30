package org.example;

import javafx.geometry.Point2D;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.concurrent.ThreadLocalRandom;

/** Élément du fond marin, placé au début du niveau. */
public class Decor extends Objets {

    public Decor(double x, double hauteurJeu, int numeroImage) {
        super(
                new Point2D(x, hauteurJeu - 119 + 10),
                80,
                119,
                null
        );

        if (numeroImage < 1 || numeroImage > 6) {
            throw new IllegalArgumentException(
                    "Le numéro du décor doit être entre 1 et 6."
            );
        }