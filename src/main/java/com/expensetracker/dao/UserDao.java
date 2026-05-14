package com.expensetracker.dao;

import com.expensetracker.model.User;
import com.expensetracker.util.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

public class UserDao {
    public User save(User user) throws SQLException {
        String sql = "INSERT INTO users (name, email, created_at) VALUES (?, ?, ?) " +
            "ON CONFLICT(email) DO UPDATE SET name = excluded.name, created_at = excluded.created_at";

        LocalDateTime now = LocalDateTime.now();
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getName());
            statement.setString(2, user.getEmail());
            statement.setString(3, now.toString());
            statement.executeUpdate();
        }

        return findByEmail(user.getEmail());
    }

    public User findByEmail(String email) throws SQLException {
        String sql = "SELECT id, name, email, created_at FROM users WHERE email = ?";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }

                User user = new User();
                user.setId(resultSet.getLong("id"));
                user.setName(resultSet.getString("name"));
                user.setEmail(resultSet.getString("email"));
                user.setCreatedAt(LocalDateTime.parse(resultSet.getString("created_at")));
                return user;
            }
        }
    }
}