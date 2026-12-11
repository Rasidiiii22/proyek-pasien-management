package com.pms.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.SQLNonTransientConnectionException;
import java.util.Properties;

public final class DatabaseConnection {
    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        String url = requireEnvironment("PMS_DB_URL");
        if (!url.startsWith("jdbc:postgresql:")) {
            throw new SQLNonTransientConnectionException("PMS_DB_URL harus menggunakan URL JDBC PostgreSQL.");
        }

        Properties properties = new Properties();
        properties.setProperty("user", requireEnvironment("PMS_DB_USER"));
        properties.setProperty("password", requireEnvironment("PMS_DB_PASSWORD"));
        properties.setProperty("connectTimeout", "5");
        properties.setProperty("loginTimeout", "10");
        return DriverManager.getConnection(url, properties);
    }

    private static String requireEnvironment(String name) throws SQLException {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new SQLNonTransientConnectionException(name + " belum diatur di terminal yang membuka aplikasi.");
        }
        return value;
    }
}
