package com.blooddonation.dao;

import com.blooddonation.database.DBConnection;
import com.blooddonation.model.ContactMessage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ContactMessageDAO {

    public int insert(ContactMessage message) throws SQLException {
        String sql = "INSERT INTO contact_messages (donor_id, hospital_id, sender_name, sender_email, sender_phone, subject, message, sender_type, reply_status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (message.getDonorId() == null) {
                statement.setNull(1, java.sql.Types.INTEGER);
            } else {
                statement.setInt(1, message.getDonorId());
            }
            if (message.getHospitalId() == null) {
                statement.setNull(2, java.sql.Types.INTEGER);
            } else {
                statement.setInt(2, message.getHospitalId());
            }
            statement.setString(3, message.getSenderName());
            statement.setString(4, message.getSenderEmail());
            statement.setString(5, message.getSenderPhone());
            statement.setString(6, message.getSubject());
            statement.setString(7, message.getMessage());
            statement.setString(8, message.getSenderType());
            statement.setString(9, message.getReplyStatus());
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        }
        return 0;
    }

    public List<ContactMessage> listAll() throws SQLException {
        String sql = "SELECT * FROM contact_messages ORDER BY created_at DESC";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            List<ContactMessage> messages = new ArrayList<>();
            while (resultSet.next()) {
                messages.add(map(resultSet));
            }
            return messages;
        }
    }

    public boolean closeMessage(int messageId) throws SQLException {
        String sql = "UPDATE contact_messages SET reply_status = 'Closed', replied_at = CURRENT_TIMESTAMP WHERE message_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, messageId);
            return statement.executeUpdate() > 0;
        }
    }

    private ContactMessage map(ResultSet resultSet) throws SQLException {
        ContactMessage message = new ContactMessage();
        message.setMessageId(resultSet.getInt("message_id"));
        int donorId = resultSet.getInt("donor_id");
        message.setDonorId(resultSet.wasNull() ? null : donorId);
        int hospitalId = resultSet.getInt("hospital_id");
        message.setHospitalId(resultSet.wasNull() ? null : hospitalId);
        message.setSenderName(resultSet.getString("sender_name"));
        message.setSenderEmail(resultSet.getString("sender_email"));
        message.setSenderPhone(resultSet.getString("sender_phone"));
        message.setSubject(resultSet.getString("subject"));
        message.setMessage(resultSet.getString("message"));
        message.setSenderType(resultSet.getString("sender_type"));
        message.setReplyStatus(resultSet.getString("reply_status"));
        message.setCreatedAt(resultSet.getTimestamp("created_at"));
        message.setRepliedAt(resultSet.getTimestamp("replied_at"));
        return message;
    }
}