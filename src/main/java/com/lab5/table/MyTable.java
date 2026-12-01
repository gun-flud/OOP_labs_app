package com.lab5.table;

import com.lab5.shapes.Shape;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;

import java.util.List;
import java.util.function.ToIntFunction;

public class MyTable {
    private final Stage stage = new Stage();

    public MyTable(ObservableList<Shape> shapes, Stage owner) {
        stage.setTitle("Таблиця об'єктів");
        stage.initOwner(owner); // прив'язка до головного вікна

        TableView<Shape> table = new TableView<>(shapes);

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

        stage.setScene(new Scene(table, 380, 350));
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