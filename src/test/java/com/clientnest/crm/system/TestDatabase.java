package com.clientnest.crm.system;

import com.clientnest.crm.dao.ConnectionFactory;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import org.junit.Assume;

/**
 * Rebuilds the clientnest_crm database from sql/schema.sql and sql/seed.sql before each system test.
 * Connection settings come from the file named by -Ddb.config (default db.properties).
 * The URL in that file must point to the server; the scripts create the database themselves.
 */
final class TestDatabase {
    private TestDatabase() { }

    static ConnectionFactory fresh() {
        ConnectionFactory db;
        try {
            db = ConnectionFactory.fromProperties();
            db.getConnection().close();
        } catch (RuntimeException | SQLException e) {
            Assume.assumeNoException("MySQL is not available - system tests skipped", e);
            return null;
        }
        run(db, "sql/schema.sql");
        run(db, "sql/seed.sql");
        return db;
    }

    /** Runs a script statement by statement (statements end with ';' at the end of a line). */
    static void run(ConnectionFactory db, String path) {
        String text;
        try {
            text = new String(Files.readAllBytes(Paths.get(path)), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + path, e);
        }
        StringBuilder sql = new StringBuilder();
        try (Connection c = db.getConnection(); Statement st = c.createStatement()) {
            for (String line : text.split("\\r?\\n")) {
                String t = line.trim();
                if (t.isEmpty() || t.startsWith("--")) continue;
                sql.append(line).append('\n');
                if (t.endsWith(";")) {
                    st.execute(sql.substring(0, sql.lastIndexOf(";")));
                    sql.setLength(0);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Script " + path + " failed: " + e.getMessage(), e);
        }
    }
}
