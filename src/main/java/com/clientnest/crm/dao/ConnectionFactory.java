package com.clientnest.crm.dao;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Opens JDBC connections using db.properties (url, user, password).
 * The file is read from the working directory, or from the path in the system property "db.config".
 */
public class ConnectionFactory {
    private final String url;
    private final String user;
    private final String password;

    public ConnectionFactory(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public static ConnectionFactory fromProperties() {
        String path = System.getProperty("db.config", "db.properties");
        Properties p = new Properties();
        try (InputStream in = new FileInputStream(path)) {
            p.load(in);
        } catch (IOException e) {
            throw new DataAccessException("Cannot read database settings file: " + path, e);
        }
        return new ConnectionFactory(p.getProperty("url"), p.getProperty("user"), p.getProperty("password", ""));
    }

    public Connection getConnection() {
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new DataAccessException("Cannot connect to the database (" + url + "): " + e.getMessage(), e);
        }
    }

    public String getUrl() { return url; }
}
