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

public class Lab5Editor extends Application {
    private MyEditor myEditor;
    private MyTable myTable;

    @Override
    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();
        Canvas canvas = new Canvas(800, 500);

        this.myEditor = MyEditor.getInstance(canvas);

        this.myTable = new MyTable(myEditor.getShapes(), primaryStage);

        ScrollPane workspace = WorkspaceFactory.createWorkspace(canvas);

        ZoomHandler zoomHandler = new ZoomHandler(canvas, workspace);
        zoomHandler.attachScrollEvent(workspace);

        WorkspaceView workspaceView = new WorkspaceView(workspace, canvas);

        // меню та тулбар
        AppMenuBar menuBar = new AppMenuBar(primaryStage, myTable::toggle);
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

    public static void main(String[] args) {
        launch(args);
    }
}
