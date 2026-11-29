package edu.uwlax.cs364.kantodex.database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseManager {

    private static final String PROPERTIES_FILE = "database.properties";
    private static final String url;
    private static final String username;
    private static final String password;

    static {
        Properties props = new Properties();
        try (InputStream input = DatabaseManager.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (input == null) {
                throw new IllegalStateException(PROPERTIES_FILE + " not found in src/main/resources/");
            }
            props.load(input);
            url = props.getProperty("db.url");
            username = props.getProperty("db.username");
            password = props.getProperty("db.password");

            if (url == null || url.isBlank() || username == null || password == null) {
                throw new IllegalStateException("Missing required database properties in " + PROPERTIES_FILE);
            }
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Failed to load " + PROPERTIES_FILE + ": " + e.getMessage());
        }
    }

    private DatabaseManager() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }
}