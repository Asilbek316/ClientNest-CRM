package com.clientnest.crm.ui;

import java.util.ArrayList;
import java.util.List;

/** Prints rows as a fixed-width text table. */
public class TablePrinter {
    private final String[] headers;
    private final List<String[]> rows = new ArrayList<>();

    public TablePrinter(String... headers) { this.headers = headers; }

    public TablePrinter row(Object... cells) {
        String[] r = new String[headers.length];
        for (int i = 0; i < headers.length; i++) r[i] = i < cells.length && cells[i] != null ? String.valueOf(cells[i]) : "";
        rows.add(r);
        return this;
    }

    public void print(ConsoleIO io) {
        if (rows.isEmpty()) {
            io.println("(no records)");
            return;
        }
        int[] w = new int[headers.length];
        for (int i = 0; i < headers.length; i++) w[i] = headers[i].length();
        for (String[] r : rows) for (int i = 0; i < r.length; i++) w[i] = Math.min(40, Math.max(w[i], r[i].length()));
        io.println(format(headers, w));
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < w.length; i++) line.append(i == 0 ? "" : "-+-").append(ConsoleIO.repeat('-', w[i]));
        io.println(line.toString());
        for (String[] r : rows) io.println(format(r, w));
        io.println(rows.size() + " record(s)");
    }

    private static String format(String[] cells, int[] w) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cells.length; i++) {
            String c = cells[i].length() > w[i] ? cells[i].substring(0, w[i] - 1) + "~" : cells[i];
            sb.append(i == 0 ? "" : " | ").append(c);
            for (int k = c.length(); k < w[i]; k++) sb.append(' ');
        }
        return sb.toString().replaceAll("\\s+$", "");
    }
}
