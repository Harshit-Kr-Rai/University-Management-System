package com.university.ui;

import java.util.List;

/** Prints aligned plain-text tables. */
public final class TablePrinter {
    private TablePrinter() { }

    public static void print(String[] headers, List<String[]> rows) {
        if (rows.isEmpty()) {
            System.out.println("  (no records)");
            return;
        }
        int[] w = new int[headers.length];
        for (int i = 0; i < headers.length; i++) w[i] = headers[i].length();
        for (String[] r : rows) {
            for (int i = 0; i < r.length; i++) w[i] = Math.max(w[i], r[i] == null ? 0 : r[i].length());
        }
        printRow(headers, w);
        StringBuilder sep = new StringBuilder();
        for (int x : w) sep.append("-".repeat(x)).append("-+-");
        System.out.println(sep.substring(0, sep.length() - 3));
        for (String[] r : rows) printRow(r, w);
        System.out.println("  " + rows.size() + " record(s)");
    }

    private static void printRow(String[] cells, int[] w) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < w.length; i++) {
            String c = i < cells.length && cells[i] != null ? cells[i] : "";
            sb.append(String.format("%-" + w[i] + "s", c));
            if (i < w.length - 1) sb.append(" | ");
        }
        System.out.println(sb);
    }
}
