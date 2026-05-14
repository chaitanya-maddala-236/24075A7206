package com.expensetracker.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class Database {
    private static final String DB_PATH_PROPERTY = "expense.db.path";
    private static final String DEFAULT_DB_NAME = "expenses.db";
    private static final String EXPENSES_TABLE_SQL =
            "CREATE TABLE IF NOT EXISTS expenses (" +
            " id INTEGER PRIMARY KEY AUTOINCREMENT," +
            " expense_date TEXT NOT NULL," +
            " category TEXT NOT NULL," +
            " description TEXT," +
            " amount NUMERIC NOT NULL," +
            " created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP" +
            ")";
    private static final String USERS_TABLE_SQL =
            "CREATE TABLE IF NOT EXISTS users (" +
            " id INTEGER PRIMARY KEY AUTOINCREMENT," +
            " name TEXT NOT NULL," +
            " email TEXT NOT NULL UNIQUE," +
            " created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP" +
            ")";

    private Database() {
    }

    public static Connection getConnection() throws SQLException {
        String dbPath = resolveDatabasePath();
        String jdbcUrl = "jdbc:sqlite:" + dbPath;
        Connection connection = DriverManager.getConnection(jdbcUrl);
        initialize(connection);
        return connection;
    }

    private static String resolveDatabasePath() throws SQLException {
        String configuredPath = System.getProperty(DB_PATH_PROPERTY);
        Path path;
        if (configuredPath != null && !configuredPath.isBlank()) {
            path = Paths.get(configuredPath.trim());
        } else {
            path = Paths.get(System.getProperty("user.home"), "expense-tracker", DEFAULT_DB_NAME);
        }

        Path parent = path.getParent();
        if (parent != null) {
            try {
                Files.createDirectories(parent);
            } catch (IOException ex) {
                throw new SQLException("Unable to create database directory: " + parent, ex);
            }
        }

        return path.toAbsolutePath().toString();
    }

    private static void initialize(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute(EXPENSES_TABLE_SQL);
            statement.execute(USERS_TABLE_SQL);
        }
    }
}
