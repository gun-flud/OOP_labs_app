package com.lab5.shapes.shapes_type;

import com.lab5.shapes.Shape;
import com.lab5.shapes.ShapeType;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class LineShape extends Shape {
    public LineShape(int startX, int startY, int endX, int endY) {
        super(startX, startY, endX, endY);
    }

    @Override
    public void draw(GraphicsContext gc) {
//        gc.setStroke(Color.BLACK);
        gc.setLineWidth(1.5);
        gc.strokeLine(startX, startY, endX, endY);
    }

    @Override
    public ShapeType getType() {
        return ShapeType.LINE;
    }
}
