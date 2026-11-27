package org.example;

import javafx.geometry.Point2D;

public class Camera {

    private Point2D positionCamera = new Point2D(0, 0);

    public Point2D coordoEcran(Point2D positionMonde) {
        return positionMonde.subtract(positionCamera);
    }

    public Point2D getPositionCamera() {
        return positionCamera;
    }

    public void setPositionCamera(Point2D positionCamera) {
        this.positionCamera = positionCamera;
    }
}