package com.lab5.io;

import com.lab5.shapes.Shape;
import com.lab5.shapes.ShapeType;
import com.lab5.shapes.shapes_type.*;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class ShapeFileManager {

    public static void saveToFile (File file, List<Shape> shapes) throws IOException {
        try(PrintWriter writer = new PrintWriter(file, StandardCharsets.UTF_8)) {
            for(Shape shape : shapes) {
                writer.printf("%s,%d,%d,%d,%d%n",
                        shape.getType().name(),
                        shape.getStartX(),
                        shape.getStartY(),
                        shape.getEndX(),
                        shape.getEndY());

            }
        }
    }

    public static List<Shape> loadFromFile (File file) throws IOException {
        List<Shape> loaded = new ArrayList<>();
        List<String> lines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);

        for (String line : lines) {
            if (line.isBlank()) continue;

            String[] parts = line.trim().split(",");
            if (parts.length != 5) continue;

            ShapeType type = ShapeType.valueOf(parts[0].trim());
            int x1 = Integer.parseInt(parts[1].trim());
            int y1 = Integer.parseInt(parts[2].trim());
            int x2 = Integer.parseInt(parts[3].trim());
            int y2 = Integer.parseInt(parts[4].trim());
            Shape shape = switch (type) {
                case POINT -> new PointShape(x1, y1, x2, y2);
                case LINE -> new LineShape(x1, y1, x2, y2);
                case RECTANGLE -> new RectangleShape(x1, y1, x2, y2);
                case ELLIPSE -> new EllipseShape(x1, y1, x2, y2);
                case CUBE -> new CubeShape(x1, y1, x2, y2);
                case LINE_WITH_CIRCLES -> new LineWithCirclesShape(x1, y1, x2, y2);
            };
            loaded.add(shape);


        }
        return loaded;
    }

}
