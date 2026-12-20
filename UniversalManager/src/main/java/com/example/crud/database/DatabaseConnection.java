package com.example.crud.database;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseConnection {
    private static final Path DB_DIRECTORY =
            Path.of(System.getProperty("user.home"), ".universal-manager");
    private static final String DB_URL =
            "jdbc:sqlite:" + DB_DIRECTORY.resolve("app.db");

    private DatabaseConnection() { }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public static void initializeDatabase() {
        try {
            Files.createDirectories(DB_DIRECTORY);
            try (Connection connection = getConnection();
                 Statement statement = connection.createStatement()) {
                statement.execute("""
                    CREATE TABLE IF NOT EXISTS entities (
                        id TEXT PRIMARY KEY,
                        name TEXT NOT NULL CHECK(length(name) BETWEEN 3 AND 50),
                        description TEXT NOT NULL DEFAULT '' CHECK(length(description) <= 255),
                        created_at TEXT NOT NULL,
                        updated_at TEXT NOT NULL
                    )
                    """);
                statement.execute("""
                    CREATE INDEX IF NOT EXISTS idx_entities_name
                    ON entities(name COLLATE NOCASE)
                    """);
            }
        } catch (Exception e) {
            throw new IllegalStateException("Не удалось инициализировать SQLite", e);
        }
    }
}
