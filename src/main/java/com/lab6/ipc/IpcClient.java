package com.lab6.ipc;

import com.lab6.constants.AppConstants;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public final class IpcClient {
    private IpcClient() {
    }

    // надсилає повідомлення процесу на вказаному порту та чекає відповідь
    public static String send(int port, String message) throws IOException {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(AppConstants.HOST, port), 1500);
            socket.setSoTimeout(10000);

            PrintWriter out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));

            out.println(message);
            return in.readLine();
        }
    }

    // перевіряє, чи вже запущений процес (відповідає на PING)
    public static boolean isAlive(int port) {
        try {
            return AppConstants.RESP_PONG.equals(send(port, AppConstants.CMD_PING));
        } catch (IOException e) {
            return false;
        }
    }

    // безпечно надсилає команду без винятку, якщо процес вже закрито
    public static void sendQuietly(int port, String message) {
        try {
            send(port, message);
        } catch (IOException ignored) {
        }
    }
}
