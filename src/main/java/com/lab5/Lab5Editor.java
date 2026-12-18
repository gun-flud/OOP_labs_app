package com.lab5;

import com.lab5.menu.AppMenuBar;
import com.lab5.table.MyTable;
import com.lab5.toolbar.AppToolBar;
import com.lab5.util.ZoomHandler;
import com.lab5.workspace.WorkspaceFactory;
import com.lab5.workspace.WorkspaceView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import com.lab5.io.ShapeFileManager;
import javafx.scene.control.Alert;
import javafx.stage.FileChooser;
import java.io.File;

public class Lab5Editor extends Application {
    private MyEditor myEditor;
    private MyTable myTable;

    @Override
    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();
        Canvas canvas = new Canvas(800, 500);

        this.myEditor = MyEditor.getInstance(canvas);

        this.myTable = new MyTable(myEditor.getShapes(), primaryStage);
        myTable.setOnSelect(myEditor::selectShape);
        myTable.setOnDelete(myEditor::removeShape);

        ScrollPane workspace = WorkspaceFactory.createWorkspace(canvas);

        ZoomHandler zoomHandler = new ZoomHandler(canvas, workspace);
        zoomHandler.attachScrollEvent(workspace);

        WorkspaceView workspaceView = new WorkspaceView(workspace, canvas);

        // меню та тулбар
        AppMenuBar menuBar = new AppMenuBar(
                primaryStage,
                myTable::toggle,
                () -> saveFile(primaryStage),
                () -> openFile(primaryStage));
        AppToolBar toolBar = new AppToolBar(
                primaryStage,
                myEditor::setTool,
                zoomHandler,
                workspaceView);

        VBox topPanel = new VBox(menuBar.getMenuBar(), toolBar.getToolBar());

//        Group canvasGroup = new Group(canvas);
//        ScrollPane scrollPane = new ScrollPane(canvasGroup);
//        scrollPane.setPannable(true);

        root.setTop(topPanel);
        root.setCenter(workspace);


        Scene scene = new Scene(root, 1000, 700);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    @Override
    public void stop() {
        if (myEditor != null) {
            myEditor.destroy();
            myEditor = null;
        }

        if (myTable != null) myTable.close();
    }

    private void saveFile (Stage stage) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Зберегти файл");
        chooser.getExtensionFilters()
                .add(new FileChooser.ExtensionFilter("CSV файли (*.csv)", "*.csv"));

        File file = chooser.showSaveDialog(stage);

        if (file != null) {
            try {
                ShapeFileManager.saveToFile(file, myEditor.getShapes());
            } catch (Exception e) {
                new Alert(
                        Alert.AlertType.ERROR,
                        "Помилка збереження файлу" + e.getMessage()
                ).showAndWait();
            }
        }
    }

    private void openFile (Stage stage) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Відкрити файл");
        chooser.getExtensionFilters()
                .add(new FileChooser.ExtensionFilter("CSV файли (*.csv)", "*.csv"));

        File file = chooser.showOpenDialog(stage);

        if (file != null) {
            try {
                myEditor.setShapes(ShapeFileManager.loadFromFile(file));
            } catch (Exception e) {
                new Alert(
                        Alert.AlertType.ERROR,
                        "Помилка відкриття файлу" + e.getMessage()
                ).showAndWait();
            }
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
