package com.sumdu.hr.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DbConfig {
    private final String url;
    private final String user;
    private final String password;

    public DbConfig(String host, String port, String dbName, String user, String password) {
        this.url = String.format("jdbc:postgresql://%s:%s/%s", host.trim(), port.trim(), dbName.trim());
        this.user = user.trim();
        this.password = password;
    }

    public static String envOrDefault(String key, String fallback) {
        String val = System.getenv(key);
        return (val == null || val.isBlank()) ? fallback : val.trim();
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
