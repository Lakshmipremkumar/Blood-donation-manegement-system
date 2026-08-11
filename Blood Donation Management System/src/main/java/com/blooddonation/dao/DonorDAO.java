package com.blooddonation.dao;

import com.blooddonation.database.DBConnection;
import com.blooddonation.model.Donor;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DonorDAO {

    public int insert(Donor donor) throws SQLException {
        String sql = "INSERT INTO donors (full_name, gender, date_of_birth, blood_group, phone, email, city, address, last_donation_date, eligibility_status, password_hash) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, donor.getFullName());
            statement.setString(2, donor.getGender());
            statement.setDate(3, donor.getDateOfBirth());
            statement.setString(4, donor.getBloodGroup());
            statement.setString(5, donor.getPhone());
            statement.setString(6, donor.getEmail());
            statement.setString(7, donor.getCity());
            statement.setString(8, donor.getAddress());
            statement.setDate(9, donor.getLastDonationDate());
            statement.setString(10, donor.getEligibilityStatus());
            statement.setString(11, donor.getPasswordHash());
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        }
        return 0;
    }

    public boolean update(Donor donor) throws SQLException {
        String sql = "UPDATE donors SET full_name = ?, gender = ?, date_of_birth = ?, blood_group = ?, phone = ?, email = ?, city = ?, address = ?, last_donation_date = ?, eligibility_status = ? WHERE donor_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, donor.getFullName());
            statement.setString(2, donor.getGender());
            statement.setDate(3, donor.getDateOfBirth());
            statement.setString(4, donor.getBloodGroup());
            statement.setString(5, donor.getPhone());
            statement.setString(6, donor.getEmail());
            statement.setString(7, donor.getCity());
            statement.setString(8, donor.getAddress());
            statement.setDate(9, donor.getLastDonationDate());
            statement.setString(10, donor.getEligibilityStatus());
            statement.setInt(11, donor.getDonorId());
            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(int donorId) throws SQLException {
        String sql = "DELETE FROM donors WHERE donor_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, donorId);
            return statement.executeUpdate() > 0;
        }
    }

    public Donor findById(int donorId) throws SQLException {
        String sql = "SELECT * FROM donors WHERE donor_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, donorId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return map(resultSet);
                }
            }
        }
        return null;
    }

    public Donor findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM donors WHERE email = ?";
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

    public List<Donor> listAll() throws SQLException {
        String sql = "SELECT * FROM donors ORDER BY donor_id DESC";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            List<Donor> donors = new ArrayList<>();
            while (resultSet.next()) {
                donors.add(map(resultSet));
            }
            return donors;
        }
    }

    public List<Donor> searchByBloodGroup(String bloodGroup) throws SQLException {
        String sql = "SELECT * FROM donors WHERE blood_group = ? ORDER BY full_name";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, bloodGroup);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<Donor> donors = new ArrayList<>();
                while (resultSet.next()) {
                    donors.add(map(resultSet));
                }
                return donors;
            }
        }
    }

    public List<Donor> searchByCity(String city) throws SQLException {
        String sql = "SELECT * FROM donors WHERE city LIKE ? ORDER BY full_name";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "%" + city + "%");
            try (ResultSet resultSet = statement.executeQuery()) {
                List<Donor> donors = new ArrayList<>();
                while (resultSet.next()) {
                    donors.add(map(resultSet));
                }
                return donors;
            }
        }
    }

    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM donors";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        }
        return 0;
    }

    public boolean updateEligibility(int donorId, String eligibilityStatus, Date lastDonationDate) throws SQLException {
        String sql = "UPDATE donors SET eligibility_status = ?, last_donation_date = ? WHERE donor_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, eligibilityStatus);
            statement.setDate(2, lastDonationDate);
            statement.setInt(3, donorId);
            return statement.executeUpdate() > 0;
        }
    }

    private Donor map(ResultSet resultSet) throws SQLException {
        Donor donor = new Donor();
        donor.setDonorId(resultSet.getInt("donor_id"));
        donor.setFullName(resultSet.getString("full_name"));
        donor.setGender(resultSet.getString("gender"));
        donor.setDateOfBirth(resultSet.getDate("date_of_birth"));
        donor.setBloodGroup(resultSet.getString("blood_group"));
        donor.setPhone(resultSet.getString("phone"));
        donor.setEmail(resultSet.getString("email"));
        donor.setCity(resultSet.getString("city"));
        donor.setAddress(resultSet.getString("address"));
        donor.setLastDonationDate(resultSet.getDate("last_donation_date"));
        donor.setEligibilityStatus(resultSet.getString("eligibility_status"));
        donor.setPasswordHash(resultSet.getString("password_hash"));
        donor.setCreatedAt(resultSet.getTimestamp("created_at"));
        donor.setUpdatedAt(resultSet.getTimestamp("updated_at"));
        return donor;
    }
}