package com.lab6.ipc;

import com.lab6.constants.AppConstants;
import javafx.application.Platform;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.function.Function;

public class IpcServer {
    private ServerSocket serverSocket;
    private volatile boolean running = true;

    public void start(int port, Function<String, String> commandHandler) throws IOException {
        running = true;
        serverSocket = new ServerSocket(port);

        Thread thread = new Thread(() -> listen(port, commandHandler), "ipc-server-" + port);
        thread.setDaemon(true);
        thread.start();
    }

    private void listen(int port, Function<String, String> commandHandler) {
        while (running && !serverSocket.isClosed()) {
            try (Socket client = serverSocket.accept()) {
                BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
                PrintWriter out = new PrintWriter(client.getOutputStream(), true, StandardCharsets.UTF_8);

                String line = in.readLine();
                if (line != null) {
                    out.println(route(line.trim(), commandHandler));
                }
            } catch (IOException e) {
                if (running) {
                    System.err.println("Помилка IPC сервера (порт " + port + "): " + e.getMessage());
                }
            }
        }
    }

    private String route(String message, Function<String, String> commandHandler) {
        if (AppConstants.CMD_PING.equals(message)) {
            return AppConstants.RESP_PONG;
        }
        if (AppConstants.CMD_EXIT.equals(message)) {
            Platform.runLater(Platform::exit);
            return AppConstants.RESP_OK;
        }
        return commandHandler.apply(message);
    }

    public void stop() {
        running = false;
        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
            } catch (IOException ignored) {
            }
        }
    }
}
