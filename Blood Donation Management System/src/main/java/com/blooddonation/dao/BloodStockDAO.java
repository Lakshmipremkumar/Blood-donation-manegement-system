package com.blooddonation.dao;

import com.blooddonation.database.DBConnection;
import com.blooddonation.model.BloodStock;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BloodStockDAO {

    public boolean upsert(BloodStock stock) throws SQLException {
        String sql = "INSERT INTO blood_stock (blood_group, units_available, low_stock_threshold) VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE units_available = VALUES(units_available), low_stock_threshold = VALUES(low_stock_threshold)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, stock.getBloodGroup());
            statement.setInt(2, stock.getUnitsAvailable());
            statement.setInt(3, stock.getLowStockThreshold());
            return statement.executeUpdate() > 0;
        }
    }

    public List<BloodStock> listAll() throws SQLException {
        String sql = "SELECT * FROM blood_stock ORDER BY blood_group";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            List<BloodStock> stocks = new ArrayList<>();
            while (resultSet.next()) {
                stocks.add(map(resultSet));
            }
            return stocks;
        }
    }

    public BloodStock findByBloodGroup(String bloodGroup) throws SQLException {
        String sql = "SELECT * FROM blood_stock WHERE blood_group = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, bloodGroup);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return map(resultSet);
                }
            }
        }
        return null;
    }

    public boolean adjustUnits(String bloodGroup, int delta) throws SQLException {
        String sql = "UPDATE blood_stock SET units_available = units_available + ? WHERE blood_group = ? AND units_available + ? >= 0";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, delta);
            statement.setString(2, bloodGroup);
            statement.setInt(3, delta);
            return statement.executeUpdate() > 0;
        }
    }

    public int totalUnitsAvailable() throws SQLException {
        String sql = "SELECT COALESCE(SUM(units_available), 0) FROM blood_stock";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        }
        return 0;
    }

    public List<BloodStock> lowStockList() throws SQLException {
        String sql = "SELECT * FROM blood_stock WHERE units_available <= low_stock_threshold ORDER BY blood_group";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            List<BloodStock> stocks = new ArrayList<>();
            while (resultSet.next()) {
                stocks.add(map(resultSet));
            }
            return stocks;
        }
    }

    private BloodStock map(ResultSet resultSet) throws SQLException {
        BloodStock stock = new BloodStock();
        stock.setStockId(resultSet.getInt("stock_id"));
        stock.setBloodGroup(resultSet.getString("blood_group"));
        stock.setUnitsAvailable(resultSet.getInt("units_available"));
        stock.setLowStockThreshold(resultSet.getInt("low_stock_threshold"));
        stock.setLastUpdated(resultSet.getTimestamp("last_updated"));
        return stock;
    }
}