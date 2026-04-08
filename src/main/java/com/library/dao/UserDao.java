package com.library.dao;

import com.library.db.DatabaseConnection;
import com.library.model.LibraryUser;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDao {
    public int addUser(LibraryUser user) throws SQLException {
        String sql = "INSERT INTO users (full_name, email) VALUES (?, ?)";

        try (Connection connection = DatabaseConnection.getDatabaseConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, user.getFullName());
            statement.setString(2, user.getEmail());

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

    public Optional<LibraryUser> getUserById(int userId) throws SQLException {
        String sql = "SELECT id, full_name, email FROM users WHERE id = ?";

        try (Connection connection = DatabaseConnection.getDatabaseConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapUser(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    public boolean userExists(int userId, Connection connection) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    public List<LibraryUser> getAllUsers() throws SQLException {
        String sql = "SELECT id, full_name, email FROM users ORDER BY id";
        List<LibraryUser> users = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getDatabaseConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                users.add(mapUser(resultSet));
            }
        }

        return users;
    }

    private LibraryUser mapUser(ResultSet resultSet) throws SQLException {
        return new LibraryUser(
                resultSet.getInt("id"),
                resultSet.getString("full_name"),
                resultSet.getString("email")
        );
    }
}
