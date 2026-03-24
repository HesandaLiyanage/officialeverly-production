package com.demo.web.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseUtil {
    private static HikariDataSource dataSource;
    private static Properties dbProperties;

    static {
        loadDatabaseProperties();
        initDataSource();
    }

    public static void initialize(javax.servlet.ServletContext context) {
        if (dataSource == null) {
            loadDatabaseProperties();
            initDataSource();
        }
    }

    private static void loadDatabaseProperties() {
        dbProperties = new Properties();
        try (InputStream input = DatabaseUtil.class.getClassLoader().getResourceAsStream("config/db.properties")) {
            if (input != null) {
                dbProperties.load(input);
                System.out.println("Database properties loaded.");
            } else {
                System.err.println("db.properties not found, falling back strictly to ENV variables.");
            }
        } catch (IOException e) {
            System.err.println("Error loading db.properties: " + e.getMessage());
        }
    }

    private static void initDataSource() {
        // Environment variables override static properties
        String url = System.getenv("DB_URL") != null ? System.getenv("DB_URL") : dbProperties.getProperty("db.url", "jdbc:postgresql://localhost:5432/postgres");
        String username = System.getenv("DB_USER") != null ? System.getenv("DB_USER") : dbProperties.getProperty("db.username", "postgres");
        String password = System.getenv("DB_PASS") != null ? System.getenv("DB_PASS") : dbProperties.getProperty("db.password", "password");

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(url);
        config.setUsername(username);
        config.setPassword(password);
        
        // Optimize HikariCP for PostgreSQL
        config.setDriverClassName("org.postgresql.Driver");
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
        config.addDataSourceProperty("useServerPrepStmts", "true");
        
        config.setMaximumPoolSize(20);
        config.setMinimumIdle(2);
        config.setIdleTimeout(30000);
        config.setConnectionTimeout(30000);

        dataSource = new HikariDataSource(config);
    }

    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static String getDatabaseUrl() {
        return System.getenv("DB_URL") != null ? System.getenv("DB_URL") : dbProperties.getProperty("db.url");
    }
}