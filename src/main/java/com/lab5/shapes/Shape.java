package com.lab5.shapes;

import javafx.scene.canvas.GraphicsContext;

public abstract class Shape {
    protected int startX, startY, endX, endY;

    public Shape(int startX, int startY, int endX, int endY) {
        this.startX = startX;
        this.startY = startY;
        this.endX = endX;
        this.endY = endY;
    }

    public Shape(int startX, int startY) {
        this.startX = startX;
        this.startY = startY;
    }

    public int getStartX() { return startX; }
    public int getStartY() { return startY; }
    public int getEndX() { return endX; }
    public int getEndY() { return endY; }

//    public String getType() {
//        return
//    }
    public String shapeName() {
        return getType().getUkrainianName();
    }

    public abstract ShapeType getType();

    public abstract void draw(GraphicsContext gc);
}
