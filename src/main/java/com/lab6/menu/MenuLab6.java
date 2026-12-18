package com.lab6.menu;

import javafx.scene.control.Alert;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.stage.Stage;

public class MenuLab6 {
    private final MenuBar menuBar;

    public MenuLab6(Stage stage, Runnable onRun) {
        menuBar = new MenuBar();

        Menu menuFile = new Menu("Файл");
        MenuItem exitItem = new MenuItem("Вихід");
        exitItem.setOnAction(e -> stage.close());
        menuFile.getItems().add(exitItem);

        Menu menuWork = new Menu("Робота");
        MenuItem runItem = new MenuItem("Виконати...");
        runItem.setOnAction(e -> onRun.run());
        menuWork.getItems().add(runItem);

        Menu menuHelp = new Menu("Довідка");
        MenuItem aboutItem = new MenuItem("Про програму");
        aboutItem.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Про програму");
            alert.setHeaderText("Лабораторна робота №6 (Варіант 1)");
            alert.setContentText(
                    """
                            Студент: Іванников Владислав Юрійович
                            Група: ІМ-54 (Ж = 13, 13 mod 4 = 1)
                            
                            3 незалежні процеси: Lab6 (менеджер), Object2 (генератор матриці), Object3 (детермінант матриці).
                            Обмін повідомленнями — TCP-сокети, передача матриці — буфер обміну.""");
            alert.showAndWait();
        });
        menuHelp.getItems().add(aboutItem);

        menuBar.getMenus().addAll(menuFile, menuWork, menuHelp);
    }

    public MenuBar getMenuBar() {
        return menuBar;
    }
}
