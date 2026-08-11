package com.blooddonation.dao;

import com.blooddonation.database.DBConnection;
import com.blooddonation.model.BloodRequest;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class BloodRequestDAO {

    public int insert(BloodRequest request) throws SQLException {
        String sql = "INSERT INTO blood_requests (hospital_id, patient_name, blood_group, units_required, urgency_level, reason, request_status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, request.getHospitalId());
            statement.setString(2, request.getPatientName());
            statement.setString(3, request.getBloodGroup());
            statement.setInt(4, request.getUnitsRequired());
            statement.setString(5, request.getUrgencyLevel());
            statement.setString(6, request.getReason());
            statement.setString(7, request.getRequestStatus());
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        }
        return 0;
    }

    public List<BloodRequest> listAll() throws SQLException {
        String sql = "SELECT r.*, h.hospital_name FROM blood_requests r JOIN hospitals h ON h.hospital_id = r.hospital_id ORDER BY r.request_id DESC";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            List<BloodRequest> requests = new ArrayList<>();
            while (resultSet.next()) {
                requests.add(map(resultSet));
            }
            return requests;
        }
    }

    public List<BloodRequest> listByHospital(int hospitalId) throws SQLException {
        String sql = "SELECT r.*, h.hospital_name FROM blood_requests r JOIN hospitals h ON h.hospital_id = r.hospital_id WHERE r.hospital_id = ? ORDER BY r.request_id DESC";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, hospitalId);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<BloodRequest> requests = new ArrayList<>();
                while (resultSet.next()) {
                    requests.add(map(resultSet));
                }
                return requests;
            }
        }
    }

    public boolean updateStatus(int requestId, String status, Integer adminId) throws SQLException {
        String sql = "UPDATE blood_requests SET request_status = ?, processed_by_admin = ?, processed_at = ? WHERE request_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            if (adminId == null) {
                statement.setNull(2, java.sql.Types.INTEGER);
            } else {
                statement.setInt(2, adminId);
            }
            statement.setTimestamp(3, new Timestamp(System.currentTimeMillis()));
            statement.setInt(4, requestId);
            return statement.executeUpdate() > 0;
        }
    }

    public BloodRequest findById(int requestId) throws SQLException {
        String sql = "SELECT r.*, h.hospital_name FROM blood_requests r JOIN hospitals h ON h.hospital_id = r.hospital_id WHERE r.request_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, requestId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return map(resultSet);
                }
            }
        }
        return null;
    }

    public int countByStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM blood_requests WHERE request_status = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        }
        return 0;
    }

    private BloodRequest map(ResultSet resultSet) throws SQLException {
        BloodRequest request = new BloodRequest();
        request.setRequestId(resultSet.getInt("request_id"));
        request.setHospitalId(resultSet.getInt("hospital_id"));
        request.setHospitalName(resultSet.getString("hospital_name"));
        request.setPatientName(resultSet.getString("patient_name"));
        request.setBloodGroup(resultSet.getString("blood_group"));
        request.setUnitsRequired(resultSet.getInt("units_required"));
        request.setUrgencyLevel(resultSet.getString("urgency_level"));
        request.setReason(resultSet.getString("reason"));
        request.setRequestStatus(resultSet.getString("request_status"));
        request.setRequestDate(resultSet.getTimestamp("request_date"));
        int adminId = resultSet.getInt("processed_by_admin");
        request.setProcessedByAdmin(resultSet.wasNull() ? null : adminId);
        request.setProcessedAt(resultSet.getTimestamp("processed_at"));
        return request;
    }
}