package com.library.dao;

import com.library.db.DatabaseConnection;
import com.library.model.Book;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookDao {
    public int addBook(Book book) throws SQLException {
        String sql = """
                INSERT INTO books (title, author, isbn, total_copies, available_copies)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getDatabaseConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, book.getTitle());
            statement.setString(2, book.getAuthor());
            statement.setString(3, book.getIsbn());
            statement.setInt(4, book.getTotalCopies());
            statement.setInt(5, book.getAvailableCopies());

            int affectedRows = statement.executeUpdate();
            if (affectedRows == 0) {
                return -1;
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        }
        return -1;
    }

    public List<Book> getAllBooks() throws SQLException {
        String sql = """
                SELECT id, title, author, isbn, total_copies, available_copies
                FROM books
                ORDER BY id
                """;
        List<Book> books = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getDatabaseConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                books.add(mapBook(resultSet));
            }
        }

        return books;
    }

    public Optional<Book> getBookById(int bookId) throws SQLException {
        try (Connection connection = DatabaseConnection.getDatabaseConnection()) {
            return getBookById(bookId, connection);
        }
    }

    public Optional<Book> getBookById(int bookId, Connection connection) throws SQLException {
        String sql = """
                SELECT id, title, author, isbn, total_copies, available_copies
                FROM books
                WHERE id = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bookId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapBook(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    public boolean decrementAvailableCopies(int bookId, Connection connection) throws SQLException {
        String sql = """
                UPDATE books
                SET available_copies = available_copies - 1
                WHERE id = ? AND available_copies > 0
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bookId);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean incrementAvailableCopies(int bookId, Connection connection) throws SQLException {
        String sql = """
                UPDATE books
                SET available_copies = available_copies + 1
                WHERE id = ? AND available_copies < total_copies
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bookId);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean deleteBook(int bookId) throws SQLException {
        String sql = "DELETE FROM books WHERE id = ?";

        try (Connection connection = DatabaseConnection.getDatabaseConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bookId);
            return statement.executeUpdate() > 0;
        }
    }

    private Book mapBook(ResultSet resultSet) throws SQLException {
        return new Book(
                resultSet.getInt("id"),
                resultSet.getString("title"),
                resultSet.getString("author"),
                resultSet.getString("isbn"),
                resultSet.getInt("total_copies"),
                resultSet.getInt("available_copies")
        );
    }
}
