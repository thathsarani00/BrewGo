package com.brewgo.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Logger;

public class DatabaseUtil {

    private static final Logger log = Logger.getLogger(DatabaseUtil.class.getName());
    private static String url;
    private static String username;
    private static String password;

    static {
        try (InputStream in = DatabaseUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            Properties props = new Properties();
            if (in != null) {
                props.load(in);
            }

            url = readSetting("DB_URL", props.getProperty("db.url"));
            username = readSetting("DB_USERNAME", props.getProperty("db.username"));
            password = readSetting("DB_PASSWORD", props.getProperty("db.password"));

            if (url == null || username == null || password == null) {
                throw new IOException("Database settings are missing. Set DB_URL/DB_USERNAME/DB_PASSWORD or provide db.properties.");
            }

            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (IOException | ClassNotFoundException e) {
            log.severe("Failed to load database configuration: " + e.getMessage());
        }
    }

    private static String readSetting(String envKey, String fallback) {
        String envValue = System.getenv(envKey);
        return envValue != null && !envValue.isBlank() ? envValue : fallback;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }
}
