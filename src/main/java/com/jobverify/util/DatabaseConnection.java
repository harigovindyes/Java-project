package com.jobverify.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    private static final String DB_NAME = "jobverify_db";
    // Connection options are chosen for MySQL 8.0 CE (also valid on 8.4):
    //  - connectionTimeZone replaces serverTimezone, which Connector/J 8.0.23+ removed.
    //  - allowPublicKeyRetrieval is required for caching_sha2_password (the 8.0 default).
    //  - allowMultiQueries lets initializeDatabase() run database/schema.sql as one script.
    // Credentials are compile-time constants so a stray JOBVERIFY_DB_* environment
    // variable in a terminal or IDE run configuration cannot silently override them and
    // cause "Access denied for user 'root'@'localhost'". Overrides are opt-in via the
    // JOBVERIFY_DB_ALLOW_ENV_OVERRIDE environment variable.
    private static final boolean ALLOW_ENV_OVERRIDE =
            "true".equalsIgnoreCase(System.getenv().getOrDefault("JOBVERIFY_DB_ALLOW_ENV_OVERRIDE", "false"));

    private static String resolve(String systemProperty, String envName, String fallback) {
        String value = System.getProperty(systemProperty);
        if (value != null && !value.isBlank()) {
            return value;
        }
        if (ALLOW_ENV_OVERRIDE) {
            String fromEnv = System.getenv(envName);
            if (fromEnv != null && !fromEnv.isBlank()) {
                return fromEnv;
            }
        }
        return fallback;
    }

    private static final String URL = resolve(
            "jobverify.db.url",
            "JOBVERIFY_DB_URL",
            "jdbc:mysql://127.0.0.1:3306/" + DB_NAME
                    + "?useSSL=false&allowPublicKeyRetrieval=true"
                    + "&connectionTimeZone=UTC&allowMultiQueries=true");
    private static final String USERNAME = resolve(
            "jobverify.db.username",
            "JOBVERIFY_DB_USERNAME",
            "root");
    private static final String PASSWORD = resolve(
            "jobverify.db.password",
            "JOBVERIFY_DB_PASSWORD",
            "root");

    private static DatabaseConnection instance;

    private DatabaseConnection() {
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found.", e);
        }
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    public static void initializeDatabase() throws SQLException {
        String rootUrl = resolve(
                "jobverify.db.root.url",
                "JOBVERIFY_DB_ROOT_URL",
                "jdbc:mysql://127.0.0.1:3306/?useSSL=false&allowPublicKeyRetrieval=true"
                        + "&connectionTimeZone=UTC");
        try (Connection connection = DriverManager.getConnection(rootUrl, USERNAME, PASSWORD);
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
        }

        String schemaSql = readSchemaSql();
        if (schemaSql == null || schemaSql.isBlank()) {
            return;
        }

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(schemaSql);
        }
    }

    private static String readSchemaSql() {
        try {
            Path schemaPath = Path.of("database", "schema.sql");
            if (Files.exists(schemaPath)) {
                return Files.readString(schemaPath);
            }
            Path altPath = Path.of("src", "main", "resources", "database", "schema.sql");
            if (Files.exists(altPath)) {
                return Files.readString(altPath);
            }
        } catch (IOException e) {
            return "";
        }
        return "";
    }
}
