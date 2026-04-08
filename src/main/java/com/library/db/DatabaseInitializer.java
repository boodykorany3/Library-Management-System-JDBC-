package com.library.db;

import com.library.config.DatabaseConfig;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseInitializer {
    private DatabaseInitializer() {
    }

    public static boolean initialize() {
        try {
            if (!DatabaseConfig.isDatabaseUrlOverrideEnabled()) {
                createDatabaseIfNotExists();
            }
            createBooksTableIfNotExists();
            createUsersTableIfNotExists();
            createTransactionsTableIfNotExists();
            return true;
        } catch (SQLException exception) {
            System.err.println("Database initialization error: " + exception.getMessage());
            return false;
        }
    }

    private static void createDatabaseIfNotExists() throws SQLException {
        String sql = "CREATE DATABASE IF NOT EXISTS " + DatabaseConfig.getDatabaseName()
                + " CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci";

        try (Connection connection = DatabaseConnection.getServerConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(sql);
        }
    }

    private static void createBooksTableIfNotExists() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS books (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    title VARCHAR(150) NOT NULL,
                    author VARCHAR(120) NOT NULL,
                    isbn VARCHAR(20) NOT NULL UNIQUE,
                    total_copies INT NOT NULL,
                    available_copies INT NOT NULL,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
                """;

        try (Connection connection = DatabaseConnection.getDatabaseConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(sql);
        }
    }

    private static void createUsersTableIfNotExists() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS users (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    full_name VARCHAR(120) NOT NULL,
                    email VARCHAR(120) NOT NULL UNIQUE,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
                """;

        try (Connection connection = DatabaseConnection.getDatabaseConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(sql);
        }
    }

    private static void createTransactionsTableIfNotExists() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS transactions (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    book_id INT NOT NULL,
                    user_id INT NOT NULL,
                    borrow_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    return_date TIMESTAMP NULL,
                    status VARCHAR(20) NOT NULL DEFAULT 'BORROWED',
                    CONSTRAINT fk_transaction_book
                        FOREIGN KEY (book_id) REFERENCES books(id),
                    CONSTRAINT fk_transaction_user
                        FOREIGN KEY (user_id) REFERENCES users(id)
                )
                """;

        try (Connection connection = DatabaseConnection.getDatabaseConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(sql);
        }
    }
}
