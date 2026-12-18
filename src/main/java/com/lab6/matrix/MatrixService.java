package com.lab6.matrix;

import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public final class MatrixService {
    private MatrixService() {
    }

    public static int[][] generate(int n, int min, int max) {
        int[][] matrix = new int[n][n];
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        for (int r = 0; r < n; r++) {
            for (int c = 0; c < n; c++) {
                matrix[r][c] = (min == max) ? min : (int) rnd.nextLong(min, (long) max + 1);
            }
        }
        return matrix;
    }

    public static String toClipboardText(int[][] matrix) {
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < matrix.length; r++) {
            for (int c = 0; c < matrix[r].length; c++) {
                sb.append(matrix[r][c]);
                if (c + 1 < matrix[r].length) {
                    sb.append(' ');
                }
            }
            if (r + 1 < matrix.length) {
                sb.append(System.lineSeparator());
            }
        }
        return sb.toString();
    }

    public static double[][] fromClipboardText(String raw) {
        String[] lines = raw.trim().split("\\R+");
        int n = lines.length;
        double[][] matrix = new double[n][n];

        for (int r = 0; r < n; r++) {
            String[] tokens = lines[r].trim().split("\\s+");
            if (tokens.length != n) {
                throw new IllegalArgumentException("Матриця повинна бути квадратною");
            }
            for (int c = 0; c < n; c++) {
                matrix[r][c] = Double.parseDouble(tokens[c]);
            }
        }
        return matrix;
    }

    // обчислення детермінанту методом Гауса з вибором головного елемента
    public static double determinant(double[][] m) {
        int n = m.length;
        double det = 1.0;

        for (int i = 0; i < n; i++) {
            int pivot = findPivotRow(m, i);
            if (Math.abs(m[pivot][i]) < 1e-12) {
                return 0.0;
            }
            if (pivot != i) {
                swapRows(m, i, pivot);
                det = -det;
            }
            det *= m[i][i];
            eliminateColumn(m, i);
        }
        return det;
    }

    public static String formatDeterminant(double det) {
        if (Math.abs(det) < 1e-9) {
            return "0";
        }
        if (Math.abs(det - Math.rint(det)) < 1e-5 && Math.abs(det) <= 9e15) {
            return String.valueOf(Math.round(det));
        }
        return String.format(Locale.US, "%.4f", det);
    }

    private static int findPivotRow(double[][] m, int col) {
        int pivot = col;
        for (int r = col + 1; r < m.length; r++) {
            if (Math.abs(m[r][col]) > Math.abs(m[pivot][col])) {
                pivot = r;
            }
        }
        return pivot;
    }

    private static void swapRows(double[][] m, int r1, int r2) {
        double[] tmp = m[r1];
        m[r1] = m[r2];
        m[r2] = tmp;
    }

    private static void eliminateColumn(double[][] m, int pivotCol) {
        for (int r = pivotCol + 1; r < m.length; r++) {
            double factor = m[r][pivotCol] / m[pivotCol][pivotCol];
            for (int c = pivotCol + 1; c < m.length; c++) {
                m[r][c] -= factor * m[pivotCol][c];
            }
        }
    }
}
