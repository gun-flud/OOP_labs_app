package com.lab6;

import com.lab6.constants.AppConstants;
import com.lab6.ipc.IpcServer;
import com.lab6.matrix.MatrixService;
import com.lab6.ui.Fx;
import com.lab6.ui.MatrixTablePane;
import com.lab6.ui.WindowLayout;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.stage.Stage;

public class Object2 {

    public static void main(String[] args) {
        Application.launch(Ui.class, args);
    }

    public static class Ui extends Application {
        private final IpcServer server = new IpcServer();
        private MatrixTablePane tablePane;
        private Stage stage;

        @Override
        public void start(Stage stage) throws Exception {
            this.stage = stage;
            this.tablePane = new MatrixTablePane();

            stage.setTitle("Object2 — Генератор матриці");
            stage.setScene(new Scene(tablePane));
            WindowLayout.place(stage, 1);
            stage.show();

            server.start(AppConstants.OBJECT2_PORT, this::handle);
        }

        private String handle(String msg) {
            if (!msg.startsWith(AppConstants.CMD_GENERATE + ":")) {
                return "ERR:Unknown command";
            }
            try {
                String[] parts = msg.split(":");
                int n = Integer.parseInt(parts[1]);
                int min = Integer.parseInt(parts[2]);
                int max = Integer.parseInt(parts[3]);
                if (n < AppConstants.MIN_MATRIX_SIZE || n > AppConstants.MAX_MATRIX_SIZE || min > max) {
                    return "ERR:Некоректні параметри матриці";
                }

                int[][] matrix = MatrixService.generate(n, min, max);
                String text = MatrixService.toClipboardText(matrix);
                String info = "Розмір " + n + "×" + n + ", діапазон [" + min + "; " + max + "]";

                Fx.runAndWait(() -> updateUiAndClipboard(matrix, text, info));
                return AppConstants.RESP_OK;
            } catch (Exception e) {
                return "ERR:" + e.getMessage();
            }
        }

        private void updateUiAndClipboard(int[][] matrix, String text, String info) {
            ClipboardContent content = new ClipboardContent();
            content.putString(text);
            Clipboard.getSystemClipboard().setContent(content);

            tablePane.setMatrix(matrix, info);
            WindowLayout.bringToFront(stage, 1);
        }

        @Override
        public void stop() {
            server.stop();
        }
    }
}
