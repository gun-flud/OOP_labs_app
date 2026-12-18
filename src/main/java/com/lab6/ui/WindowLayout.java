package com.lab6.ui;

import com.lab6.constants.AppConstants;
import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;
import javafx.stage.Stage;

public final class WindowLayout {
    private WindowLayout() {
    }

    public static void place(Stage stage, int column) {
        Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
        double width = (bounds.getWidth() - AppConstants.WINDOW_GAP * 4) / 3.0;
        double x = bounds.getMinX() + AppConstants.WINDOW_GAP + column * (width + AppConstants.WINDOW_GAP);

        stage.setWidth(width);
        stage.setHeight(AppConstants.WINDOW_HEIGHT);
        stage.setX(x);
        stage.setY(bounds.getMinY() + AppConstants.WINDOW_TOP);
    }

    public static void bringToFront(Stage stage, int column) {
        if (stage.isIconified()) {
            stage.setIconified(false);
        }
        place(stage, column);
        stage.toFront();
    }
}
