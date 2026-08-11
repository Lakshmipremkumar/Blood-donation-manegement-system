package com.blooddonation.dao;

import com.blooddonation.database.DBConnection;
import com.blooddonation.model.Admin;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AdminDAO {

    public Admin findByUsername(String username) throws SQLException {
        String sql = "SELECT admin_id, full_name, username, password_hash, created_at FROM admins WHERE username = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Admin admin = new Admin();
                    admin.setAdminId(resultSet.getInt("admin_id"));
                    admin.setFullName(resultSet.getString("full_name"));
                    admin.setUsername(resultSet.getString("username"));
                    admin.setPasswordHash(resultSet.getString("password_hash"));
                    admin.setCreatedAt(resultSet.getTimestamp("created_at"));
                    return admin;
                }
            }
        }
        return null;
    }
}