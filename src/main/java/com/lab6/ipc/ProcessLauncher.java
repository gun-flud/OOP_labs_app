package com.lab6.ipc;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class ProcessLauncher {
    private ProcessLauncher() {
    }

    public static Process ensureRunning(String mainClass, int port) throws IOException, InterruptedException {
        if (IpcClient.isAlive(port)) {
            return null;
        }

        ProcessBuilder pb = new ProcessBuilder(buildCommand(mainClass));
        pb.inheritIO();
        Process process = pb.start();

        waitUntilReady(mainClass, port, process);
        return process;
    }

    private static List<String> buildCommand(String mainClass) {
        String javaBin = System.getProperty("java.home") + File.separator + "bin" + File.separator + "java";
        String classpath = System.getProperty("java.class.path");
        String modulePath = System.getProperty("jdk.module.path");

        List<String> command = new ArrayList<>();
        command.add(javaBin);
        if (modulePath != null && !modulePath.isBlank()) {
            command.add("--module-path");
            command.add(modulePath);
            command.add("--add-modules");
            command.add("javafx.controls");
        }
        command.add("-cp");
        command.add(classpath);
        command.add(mainClass);
        return command;
    }

    private static void waitUntilReady(String mainClass, int port, Process process) throws IOException, InterruptedException {
        long deadline = System.currentTimeMillis() + 6000;
        while (System.currentTimeMillis() < deadline) {
            if (IpcClient.isAlive(port)) {
                return;
            }
            if (!process.isAlive()) {
                throw new IOException("Процес " + mainClass + " завершився з кодом " + process.exitValue());
            }
            Thread.sleep(100);
        }
        throw new IOException("Не дочекалися запуску " + mainClass + " на порту " + port);
    }
}
