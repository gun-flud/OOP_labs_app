package com.lab5.table;

import com.lab5.shapes.Shape;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.ToIntFunction;

public class MyTable {
    private final Stage stage = new Stage();

    private IntConsumer onSelect;
    private IntConsumer onDelete;

    public void setOnSelect(IntConsumer onSelect) {
        this.onSelect = onSelect;
    }

    public void setOnDelete (IntConsumer onDelete) {
        this.onDelete = onDelete;
    }



    public MyTable(ObservableList<Shape> shapes, Stage owner) {
        stage.setMaxWidth(400);
        stage.initStyle(StageStyle.UTILITY);
        stage.setTitle("Таблиця об'єктів");
        stage.initOwner(owner); // прив'язка до головного вікна

        TableView<Shape> table = new TableView<>(shapes);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        table.getSelectionModel()
                .selectedIndexProperty()
                .addListener((obs, oldVal, newVal) -> {
                    if (onSelect != null) {
                        onSelect.accept(newVal.intValue());
                    }
                });

        stage.setOnHidden(e ->
                table.getSelectionModel().clearSelection());

        TableColumn<Shape, String> nameCol = new TableColumn<>("Назва");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().shapeName()));
        nameCol.setPrefWidth(130);

        table.getColumns().addAll(List.of(
                nameCol,
                intCol("x1", Shape::getStartX),
                intCol("y1", Shape::getStartY),
                intCol("x2", Shape::getEndX),
                intCol("y2", Shape::getEndY)
        ));

        Button deleteBtn = new Button("Видалити");
        deleteBtn.setMaxWidth(Double.MAX_VALUE);
        deleteBtn.setOnAction(e -> deleteSelected(table));
        // кнопка неактивна, поки нічого не вибрано в таблиці:
        deleteBtn.disableProperty().bind(
                table.getSelectionModel().selectedIndexProperty().lessThan(0)
        );
        table.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.DELETE) {
                deleteSelected(table);
            }
        });
        BorderPane root = new BorderPane(table);
        root.setBottom(deleteBtn);
        stage.setScene(new Scene(root, 380, 350));
    }

    private void deleteSelected(TableView<Shape> table) {
        int idx = table.getSelectionModel().getSelectedIndex();
        if (idx >= 0 && onDelete != null) {
            onDelete.accept(idx);
        }
    }

    // хелпер
    private TableColumn<Shape, Number> intCol(String title, ToIntFunction<Shape> getter) {
        TableColumn<Shape, Number> col = new TableColumn<>(title);
        col.setCellValueFactory(c -> new SimpleIntegerProperty(getter.applyAsInt(c.getValue())));
        col.setPrefWidth(60);
        return col;
    }

    public void toggle() {
        if (stage.isShowing()) stage.hide();
        else stage.show();
    }

    public void close() {
        stage.close();
    }
}