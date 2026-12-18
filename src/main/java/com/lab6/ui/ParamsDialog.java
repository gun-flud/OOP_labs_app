package com.lab6.ui;

import com.lab6.constants.AppConstants;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.util.Optional;

public final class ParamsDialog {
    private ParamsDialog() {
    }

    public record Params(int n, int min, int max) {
    }

    public static Optional<Params> show(Stage owner) {
        Dialog<Params> dialog = new Dialog<>();
        dialog.setTitle("Параметри матриці");
        dialog.setHeaderText("Введіть параметри матриці n×n:");
        dialog.initOwner(owner);

        ButtonType okBtn = new ButtonType("Виконати", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelBtn = new ButtonType("Відміна", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(okBtn, cancelBtn);

        TextField nField = new TextField(String.valueOf(AppConstants.DEFAULT_N));
        TextField minField = new TextField(String.valueOf(AppConstants.DEFAULT_MIN));
        TextField maxField = new TextField(String.valueOf(AppConstants.DEFAULT_MAX));

        dialog.getDialogPane().setContent(createGrid(nField, minField, maxField));
        attachValidation(dialog, okBtn, nField, minField, maxField);

        dialog.setResultConverter(btn -> btn == okBtn ? parse(nField, minField, maxField) : null);
        return dialog.showAndWait();
    }

    private static GridPane createGrid(TextField nField, TextField minField, TextField maxField) {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.setPadding(new Insets(12));
        grid.addRow(0, new Label("n (розмір):"), nField);
        grid.addRow(1, new Label("Min:"), minField);
        grid.addRow(2, new Label("Max:"), maxField);
        return grid;
    }

    private static void attachValidation(Dialog<Params> dialog, ButtonType okBtn,
                                         TextField nField, TextField minField, TextField maxField) {
        Button okButton = (Button) dialog.getDialogPane().lookupButton(okBtn);
        okButton.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                parse(nField, minField, maxField);
            } catch (Exception ex) {
                event.consume();
                new Alert(Alert.AlertType.WARNING, "Некоректні дані: " + ex.getMessage()).showAndWait();
            }
        });
    }

    private static Params parse(TextField nField, TextField minField, TextField maxField) {
        int n;
        int min;
        int max;
        try {
            n = Integer.parseInt(nField.getText().trim());
            min = Integer.parseInt(minField.getText().trim());
            max = Integer.parseInt(maxField.getText().trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Введіть коректні цілі числа для n, Min та Max.");
        }
        if (n < AppConstants.MIN_MATRIX_SIZE || n > AppConstants.MAX_MATRIX_SIZE || min > max) {
            throw new IllegalArgumentException("Потрібно: "
                    + AppConstants.MIN_MATRIX_SIZE + " <= n <= " + AppConstants.MAX_MATRIX_SIZE
                    + " та Min <= Max.");
        }
        return new Params(n, min, max);
    }
}
