package com.lab6;

import com.lab6.constants.AppConstants;
import com.lab6.ipc.IpcClient;
import com.lab6.ipc.ProcessLauncher;
import com.lab6.menu.MenuLab6;
import com.lab6.ui.ParamsDialog;
import com.lab6.ui.ParamsDialog.Params;
import com.lab6.ui.WindowLayout;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class Lab6 {

    public static void main(String[] args) {
        Application.launch(Ui.class, args);
    }

    public static class Ui extends Application {
        private final List<Process> managedProcesses = new ArrayList<>();
        private final ListView<String> logList = new ListView<>();
        private final AtomicBoolean busy = new AtomicBoolean(false);
        private Stage primaryStage;

        @Override
        public void start(Stage primaryStage) {
            this.primaryStage = primaryStage;

            MenuLab6 menuLab6 = new MenuLab6(primaryStage, this::openParamsAndRun);

            Button runButton = new Button("Ввести значення");
            runButton.setMaxWidth(Double.MAX_VALUE);
            runButton.setOnAction(e -> openParamsAndRun());

            VBox.setVgrow(logList, Priority.ALWAYS);
            VBox centerBox = new VBox(8, new Label("Журнал подій:"), runButton, logList);
            centerBox.setPadding(new Insets(10));

            BorderPane root = new BorderPane();
            root.setTop(menuLab6.getMenuBar());
            root.setCenter(centerBox);

            primaryStage.setTitle("Lab6 — Менеджер");
            primaryStage.setScene(new Scene(root));
            WindowLayout.place(primaryStage, 0);
            primaryStage.show();

            addLog("Програма готова. Оберіть пункт меню 'Робота' або натисніть кнопку.");
        }

        private void openParamsAndRun() {
            if (busy.get()) {
                addLog("Попереднє завдання ще виконується, зачекайте.");
                return;
            }
            ParamsDialog.show(primaryStage).ifPresent(this::startWorkflowThread);
        }

        private void startWorkflowThread(Params params) {
            if (!busy.compareAndSet(false, true)) {
                return;
            }
            Thread worker = new Thread(() -> {
                try {
                    executeWorkflow(params);
                } finally {
                    busy.set(false);
                }
            }, "lab6-workflow");
            worker.setDaemon(true);
            worker.start();
        }

        private void executeWorkflow(Params params) {
            try {
                addLog("Починаємо нове завдання: матриця " + params.n() + "×" + params.n()
                        + ", числа від " + params.min() + " до " + params.max() + ".");

                ensureObject("Object2", Object2.class.getName(), AppConstants.OBJECT2_PORT);
                if (!sendCommand("Object2", AppConstants.OBJECT2_PORT,
                        AppConstants.CMD_GENERATE + ":" + params.n() + ":" + params.min() + ":" + params.max())) {
                    return;
                }
                addLog("Матрицю згенеровано та збережено в буфер обміну.");

                ensureObject("Object3", Object3.class.getName(), AppConstants.OBJECT3_PORT);
                if (!sendCommand("Object3", AppConstants.OBJECT3_PORT, AppConstants.CMD_CALC_DET)) {
                    return;
                }
                addLog("Детермінант обчислено та показано у вікні. Можна повторити завдання.");
            } catch (Exception ex) {
                addLog("Сталася помилка: " + ex.getMessage());
            }
        }

        private void ensureObject(String name, String mainClass, int port) throws Exception {
            Process p = ProcessLauncher.ensureRunning(mainClass, port);
            if (p != null) {
                managedProcesses.add(p);
                addLog("Запущено програму " + name + ".");
            } else {
                addLog("Програма " + name + " вже відкрита, працюємо з нею.");
            }
        }

        private boolean sendCommand(String name, int port, String command) throws Exception {
            String resp = IpcClient.send(port, command);
            if (!AppConstants.RESP_OK.equals(resp)) {
                addLog("Помилка під час роботи " + name + ": " + resp);
                return false;
            }
            return true;
        }

        private void addLog(String message) {
            Platform.runLater(() -> {
                logList.getItems().add(message);
                logList.scrollTo(logList.getItems().size() - 1);
            });
        }

        @Override
        public void stop() {
            IpcClient.sendQuietly(AppConstants.OBJECT2_PORT, AppConstants.CMD_EXIT);
            IpcClient.sendQuietly(AppConstants.OBJECT3_PORT, AppConstants.CMD_EXIT);

            for (Process p : managedProcesses) {
                if (p != null && p.isAlive()) {
                    try {
                        if (!p.waitFor(400, TimeUnit.MILLISECONDS)) {
                            p.destroy();
                        }
                    } catch (InterruptedException e) {
                        p.destroy();
                    }
                }
            }
        }
    }
}
