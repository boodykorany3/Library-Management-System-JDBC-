package com.library.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

public class TransactionDao {
    public int createBorrowTransaction(int bookId, int userId, Connection connection) throws SQLException {
        String sql = """
                INSERT INTO transactions (book_id, user_id, status)
                VALUES (?, ?, 'BORROWED')
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, bookId);
            statement.setInt(2, userId);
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

    public Optional<Integer> findActiveTransactionId(int bookId, int userId, Connection connection) throws SQLException {
        String sql = """
                SELECT id
                FROM transactions
                WHERE book_id = ? AND user_id = ? AND status = 'BORROWED'
                ORDER BY borrow_date DESC
                LIMIT 1
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bookId);
            statement.setInt(2, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(resultSet.getInt("id"));
                }
            }
        }

        return Optional.empty();
    }

    public boolean closeTransaction(int transactionId, Connection connection) throws SQLException {
        String sql = """
                UPDATE transactions
                SET return_date = CURRENT_TIMESTAMP, status = 'RETURNED'
                WHERE id = ? AND status = 'BORROWED'
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, transactionId);
            return statement.executeUpdate() > 0;
        }
    }
}
