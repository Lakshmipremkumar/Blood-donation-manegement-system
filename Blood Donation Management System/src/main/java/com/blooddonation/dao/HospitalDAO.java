package com.blooddonation.dao;

import com.blooddonation.database.DBConnection;
import com.blooddonation.model.Hospital;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class HospitalDAO {

    public int insert(Hospital hospital) throws SQLException {
        String sql = "INSERT INTO hospitals (hospital_name, contact_person, email, phone, city, address, password_hash) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, hospital.getHospitalName());
            statement.setString(2, hospital.getContactPerson());
            statement.setString(3, hospital.getEmail());
            statement.setString(4, hospital.getPhone());
            statement.setString(5, hospital.getCity());
            statement.setString(6, hospital.getAddress());
            statement.setString(7, hospital.getPasswordHash());
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        }
        return 0;
    }

    public Hospital findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM hospitals WHERE email = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return map(resultSet);
                }
            }
        }
        return null;
    }

    public Hospital findById(int hospitalId) throws SQLException {
        String sql = "SELECT * FROM hospitals WHERE hospital_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, hospitalId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return map(resultSet);
                }
            }
        }
        return null;
    }

    public List<Hospital> listAll() throws SQLException {
        String sql = "SELECT * FROM hospitals ORDER BY hospital_name";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            List<Hospital> hospitals = new ArrayList<>();
            while (resultSet.next()) {
                hospitals.add(map(resultSet));
            }
            return hospitals;
        }
    }

    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM hospitals";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        }
        return 0;
    }

    private Hospital map(ResultSet resultSet) throws SQLException {
        Hospital hospital = new Hospital();
        hospital.setHospitalId(resultSet.getInt("hospital_id"));
        hospital.setHospitalName(resultSet.getString("hospital_name"));
        hospital.setContactPerson(resultSet.getString("contact_person"));
        hospital.setEmail(resultSet.getString("email"));
        hospital.setPhone(resultSet.getString("phone"));
        hospital.setCity(resultSet.getString("city"));
        hospital.setAddress(resultSet.getString("address"));
        hospital.setPasswordHash(resultSet.getString("password_hash"));
        hospital.setCreatedAt(resultSet.getTimestamp("created_at"));
        return hospital;
    }
}