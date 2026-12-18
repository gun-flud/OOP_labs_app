package com.lab6;

import com.lab6.constants.AppConstants;
import com.lab6.ipc.IpcServer;
import com.lab6.matrix.MatrixService;
import com.lab6.ui.Fx;
import com.lab6.ui.WindowLayout;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.input.Clipboard;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Object3 {

    public static void main(String[] args) {
        Application.launch(Ui.class, args);
    }

    public static class Ui extends Application {
        private final IpcServer server = new IpcServer();
        private final Label infoLabel = new Label("Очікування матриці з буфера обміну");
        private final Label resultLabel = new Label("det = —");
        private Stage stage;

        @Override
        public void start(Stage stage) throws Exception {
            this.stage = stage;

            Label titleLabel = new Label("Детермінант матриці");
            titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 18px;");
            infoLabel.setStyle("-fx-text-fill: #555555; -fx-font-size: 12px;");
            resultLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 26px; -fx-font-family: Consolas;");

            VBox root = new VBox(12, titleLabel, infoLabel, resultLabel);
            root.setPadding(new Insets(16));
            root.setAlignment(Pos.TOP_LEFT);

            stage.setTitle("Object3 — Детермінант");
            stage.setScene(new Scene(root));
            WindowLayout.place(stage, 2);
            stage.show();

            server.start(AppConstants.OBJECT3_PORT, this::handle);
        }

        private String handle(String msg) {
            if (!AppConstants.CMD_CALC_DET.equals(msg)) {
                return "ERR:Unknown command";
            }
            try {
                String raw = Fx.callAndWait(() -> Clipboard.getSystemClipboard().getString());
                if (raw == null || raw.isBlank()) {
                    return "ERR:Буфер обміну порожній";
                }

                double[][] matrix = MatrixService.fromClipboardText(raw);
                String formattedDet = MatrixService.formatDeterminant(MatrixService.determinant(matrix));
                int n = matrix.length;

                Fx.runAndWait(() -> updateUi(n, formattedDet));
                return AppConstants.RESP_OK;
            } catch (Exception e) {
                return "ERR:" + e.getMessage();
            }
        }

        private void updateUi(int n, String formattedDet) {
            infoLabel.setText("Обчислено для матриці " + n + "×" + n + " з буфера обміну");
            resultLabel.setText("det = " + formattedDet);
            WindowLayout.bringToFront(stage, 2);
        }

        @Override
        public void stop() {
            server.stop();
        }
    }
}
