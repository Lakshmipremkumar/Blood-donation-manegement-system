package com.blooddonation.dao;

import com.blooddonation.database.DBConnection;
import com.blooddonation.model.Donation;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DonationDAO {

    public int insert(Donation donation) throws SQLException {
        String sql = "INSERT INTO donations (donor_id, blood_group, units_donated, donation_date, certificate_no, notes) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, donation.getDonorId());
            statement.setString(2, donation.getBloodGroup());
            statement.setInt(3, donation.getUnitsDonated());
            statement.setDate(4, donation.getDonationDate());
            statement.setString(5, donation.getCertificateNo());
            statement.setString(6, donation.getNotes());
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        }
        return 0;
    }

    public List<Donation> listAll() throws SQLException {
        String sql = "SELECT d.*, r.full_name AS donor_name FROM donations d JOIN donors r ON r.donor_id = d.donor_id ORDER BY d.donation_date DESC";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            List<Donation> donations = new ArrayList<>();
            while (resultSet.next()) {
                donations.add(map(resultSet));
            }
            return donations;
        }
    }

    public List<Donation> listByDonor(int donorId) throws SQLException {
        String sql = "SELECT d.*, r.full_name AS donor_name FROM donations d JOIN donors r ON r.donor_id = d.donor_id WHERE d.donor_id = ? ORDER BY d.donation_date DESC";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, donorId);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<Donation> donations = new ArrayList<>();
                while (resultSet.next()) {
                    donations.add(map(resultSet));
                }
                return donations;
            }
        }
    }

    public Donation findByCertificateNo(String certificateNo) throws SQLException {
        String sql = "SELECT d.*, r.full_name AS donor_name FROM donations d JOIN donors r ON r.donor_id = d.donor_id WHERE d.certificate_no = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, certificateNo);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return map(resultSet);
                }
            }
        }
        return null;
    }

    public List<Donation> reportByDateRange(Date startDate, Date endDate) throws SQLException {
        String sql = "SELECT d.*, r.full_name AS donor_name FROM donations d JOIN donors r ON r.donor_id = d.donor_id WHERE d.donation_date BETWEEN ? AND ? ORDER BY d.donation_date DESC";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDate(1, startDate);
            statement.setDate(2, endDate);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<Donation> donations = new ArrayList<>();
                while (resultSet.next()) {
                    donations.add(map(resultSet));
                }
                return donations;
            }
        }
    }

    public int totalDonations() throws SQLException {
        String sql = "SELECT COUNT(*) FROM donations";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        }
        return 0;
    }

    private Donation map(ResultSet resultSet) throws SQLException {
        Donation donation = new Donation();
        donation.setDonationId(resultSet.getInt("donation_id"));
        donation.setDonorId(resultSet.getInt("donor_id"));
        donation.setDonorName(resultSet.getString("donor_name"));
        donation.setBloodGroup(resultSet.getString("blood_group"));
        donation.setUnitsDonated(resultSet.getInt("units_donated"));
        donation.setDonationDate(resultSet.getDate("donation_date"));
        donation.setCertificateNo(resultSet.getString("certificate_no"));
        donation.setNotes(resultSet.getString("notes"));
        donation.setCreatedAt(resultSet.getTimestamp("created_at"));
        return donation;
    }
}