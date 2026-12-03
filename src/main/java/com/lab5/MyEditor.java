package com.lab5;

import com.lab5.shapes.Shape;
import com.lab5.shapes.ShapeType;
import com.lab5.shapes.shapes_type.EllipseShape;
import com.lab5.shapes.shapes_type.LineShape;
import com.lab5.shapes.shapes_type.PointShape;
import com.lab5.shapes.shapes_type.RectangleShape;
import com.lab5.shapes.shapes_type.CubeShape;
import com.lab5.shapes.shapes_type.LineWithCirclesShape;

import com.lab5.util.AppConstants;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;

import java.util.List;

public class MyEditor {
    private static MyEditor instance;

    private final Canvas canvas;
    private final GraphicsContext gc;

    // якщо null — малювання вимкнено (наприклад, обрано лупу чи руку)
    private ShapeType currentShapeType = ShapeType.POINT;
    private int startX, startY;

    private int selectedIndex = -1;

    private final ObservableList<Shape> shapes = FXCollections.observableArrayList();

    public ObservableList<Shape> getShapes () {
        return shapes;
    }

    public void selectShape(int index) {
        this.selectedIndex = index;
        clearCanvas();
        redrawAll();
    }

    private MyEditor (Canvas canvas) {
        this.canvas = canvas;
        this.gc = canvas.getGraphicsContext2D();

        clearCanvas();
        mouseHandlers();
    }

    public static MyEditor getInstance(Canvas canvas) {
        if (instance == null) {
            instance = new MyEditor(canvas);
        }

        return instance;
    }

    public static MyEditor getInstance() {
        return instance;
    }

    public void setShapes (List<Shape> newShapes) {
        this.selectedIndex = -1;
        shapes.setAll(newShapes);

        clearCanvas();
        redrawAll();
    }

    public void mouseHandlers () {
        // обробка подій миші + гумовий слід
        canvas.setOnMousePressed((MouseEvent e) -> {
            if (currentShapeType == null) return;

            startX = (int) e.getX();
            startY = (int) e.getY();
        });

        canvas.setOnMouseDragged((MouseEvent e) -> {
            if (currentShapeType == null) return;

            // клір полотна і перемальовуємо перед новим гумовим слідом
            clearCanvas();
            redrawAll();

            int currentX = (int) e.getX();
            int currentY = (int) e.getY();

            // синій штриховий гумовий слід (Ж mod 4 = 3)
            gc.setStroke(Color.BLUE);
            gc.setLineWidth(1);
            gc.setLineDashes(5, 5);

            switch (currentShapeType) {
                case LINE -> gc.strokeLine(startX, startY, currentX, currentY);
                case RECTANGLE -> {
                    double rx = Math.min(startX, currentX);
                    double ry = Math.min(startY, currentY);
                    gc.strokeRoundRect(rx, ry, Math.abs(currentX - startX), Math.abs(currentY - startY), 20, 20);
                }
                case ELLIPSE -> {
                    double ex = Math.min(startX, currentX);
                    double ey = Math.min(startY, currentY);
                    gc.strokeOval(ex, ey, Math.abs(currentX - startX), Math.abs(currentY - startY));
                }
                case CUBE -> {
                    double minX = Math.min(startX, currentX);
                    double minY = Math.min(startY, currentY);
                    double maxX = Math.max(startX, currentX);
                    double maxY = Math.max(startY, currentY);

                    double offX = (maxX - minX) / 3;
                    double offY = (maxY - minY) / 3;

                    gc.strokeRoundRect(minX, minY + offY, (maxX - minX) - offX, (maxY - minY) - offY, 20, 20);
                    gc.strokeRoundRect(minX + offX, minY, (maxX - minX) - offX, (maxY - minY) - offY, 20, 20);

                    gc.strokeLine(minX + 3, minY + offY + 3, minX + offX + 3, minY + 3);
                    gc.strokeLine(maxX - offX - 3, minY + offY + 3, maxX - 3, minY + 3);
                    gc.strokeLine(minX + 3, maxY - 3, minX + offX + 3, maxY - offY - 3);
                    gc.strokeLine(maxX - offX - 3, maxY - 3, maxX - 3, maxY - offY - 3);
                }
                case LINE_WITH_CIRCLES -> {
                    gc.strokeLine(startX, startY, currentX, currentY);

                    int r = 6;
                    gc.strokeOval(startX - r, startY - r, r * 2, r * 2);
                    gc.strokeOval(currentX - r, currentY - r, r * 2, r * 2);
                }

                default -> {}
            }

            gc.setLineDashes(null);
        });

        canvas.setOnMouseReleased((MouseEvent e) -> {
            if (currentShapeType == null) return;

            int endX = (int) e.getX();
            int endY = (int) e.getY();

            if (shapes.size() < AppConstants.ARRAY_SIZE) {
                Shape newShape = switch (currentShapeType) {
                    case POINT -> new PointShape(startX, startY);
                    case LINE -> new LineShape(startX, startY, endX, endY);
                    case RECTANGLE -> new RectangleShape(startX, startY, endX, endY);
                    case ELLIPSE -> new EllipseShape(startX, startY, endX, endY);
                    case CUBE -> new CubeShape(startX, startY, endX, endY);
                    case LINE_WITH_CIRCLES -> new LineWithCirclesShape(startX, startY, endX, endY);
                };

                shapes.add(newShape);
            }

            // очищуємо і малюємо все знову
            clearCanvas();
            redrawAll();
        });
    }

    // метод встановлення інструменту або вимкнення малювання
    public void setTool (ShapeType type) {
        this.currentShapeType = type;
    }

    public void destroy () {
        canvas.setOnMousePressed(null);
        canvas.setOnMouseDragged(null);
        canvas.setOnMouseReleased(null);

        this.selectedIndex = -1;
        shapes.clear();
    }

    private void clearCanvas() {
        gc.setLineDashes(null);
        gc.setFill(Color.WHITESMOKE);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
    }

    private void redrawAll() {
        gc.setLineDashes(null);
        for (int i = 0; i < shapes.size(); i++) {
            Shape shape = shapes.get(i);
            if (shape != null) {
                Color color = (i == selectedIndex) ? Color.RED : Color.BLACK;
                gc.setStroke(color);
                gc.setFill(color);
                gc.setLineWidth(i == selectedIndex ? 2.5 : 1.5);
                shape.draw(gc);
            }
        }
    }

    public void removeShape (int index) {
        if (index >= 0 && index < shapes.size()) {
            shapes.remove(index);

            clearCanvas();
            redrawAll();
        }
    }
}

