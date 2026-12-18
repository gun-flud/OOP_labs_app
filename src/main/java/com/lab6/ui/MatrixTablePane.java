package com.lab6.ui;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.Arrays;

public class MatrixTablePane extends VBox {
    private final Label infoLabel = new Label("Очікування даних...");
    private final TableView<int[]> table = new TableView<>();

    public MatrixTablePane() {
        setSpacing(8);
        setPadding(new Insets(12));

        Label titleLabel = new Label("Матриця");
        titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 18px;");
        infoLabel.setStyle("-fx-text-fill: #555555; -fx-font-size: 12px;");

        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPlaceholder(new Label("Матрицю ще не згенеровано"));
        VBox.setVgrow(table, Priority.ALWAYS);

        getChildren().addAll(titleLabel, infoLabel, table);
    }

    public void setMatrix(int[][] matrix, String subtitle) {
        infoLabel.setText(subtitle);
        table.getColumns().clear();
        table.getItems().clear();

        if (matrix.length == 0) {
            return;
        }

        int cols = matrix[0].length;
        for (int c = 0; c < cols; c++) {
            table.getColumns().add(createColumn(c));
        }
        table.getItems().addAll(Arrays.asList(matrix));
    }

    private TableColumn<int[], Number> createColumn(int colIndex) {
        TableColumn<int[], Number> col = new TableColumn<>(String.valueOf(colIndex + 1));
        col.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue()[colIndex]));
        col.setStyle("-fx-alignment: CENTER;");
        col.setSortable(false);
        return col;
    }
}
