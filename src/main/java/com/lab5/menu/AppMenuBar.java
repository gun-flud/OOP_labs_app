package com.lab5.menu;

import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.stage.Stage;

public class AppMenuBar {
    private final MenuBar menuBar;

    public AppMenuBar(Stage stage, Runnable onToggleTable, Runnable onSaveFile, Runnable onOpenFile) {
        menuBar = new MenuBar();

        // файл
        Menu menuFile = new Menu("Файл");

        MenuItem exitItem = new MenuItem("Вихід");
        exitItem.setOnAction(e -> stage.close());

        MenuItem saveFile = new MenuItem("Зберегти файл");
        saveFile.setOnAction(e -> onSaveFile.run());

        MenuItem openFile = new MenuItem("Відкрити файл");
        openFile.setOnAction(e -> onOpenFile.run());

        menuFile.getItems().addAll(exitItem, saveFile, openFile);



        Menu menuWindow = new Menu("Вікно");

        MenuItem tableItem = new MenuItem("Таблиця об'єктів");
        tableItem.setOnAction(e -> onToggleTable.run());

        menuWindow.getItems().add(tableItem);


        menuBar.getMenus().addAll(menuFile, menuWindow);
    }

    public MenuBar getMenuBar() {
        return menuBar;
    }
}
