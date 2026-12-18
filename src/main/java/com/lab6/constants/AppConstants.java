package com.lab6.constants;

public final class AppConstants {
    private AppConstants() {
    }

    public static final String HOST = "127.0.0.1";
    public static final int OBJECT2_PORT = 5002;
    public static final int OBJECT3_PORT = 5003;

    public static final String CMD_PING = "PING";
    public static final String CMD_GENERATE = "GENERATE";
    public static final String CMD_CALC_DET = "CALC_DET";
    public static final String CMD_EXIT = "EXIT";

    public static final String RESP_PONG = "PONG";
    public static final String RESP_OK = "OK";

    public static final int MIN_MATRIX_SIZE = 1;
    public static final int MAX_MATRIX_SIZE = 20;

    public static final int DEFAULT_N = 3;
    public static final int DEFAULT_MIN = -10;
    public static final int DEFAULT_MAX = 10;

    public static final double WINDOW_GAP = 12;
    public static final double WINDOW_TOP = 60;
    public static final double WINDOW_HEIGHT = 420;
}
