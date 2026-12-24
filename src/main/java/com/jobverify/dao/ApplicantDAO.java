package com.jobverify.dao;

import com.jobverify.model.Applicant;
import com.jobverify.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * CRUD for the applicants extension table (one row per applicant user).
 * saveProfile uses INSERT ... ON DUPLICATE KEY UPDATE so both
 * registration and profile-editing share one method (method overloading demo in service).
 */
public class ApplicantDAO {

    public boolean saveProfile(Applicant applicant) {
        // Row-alias upsert syntax (MySQL 8.0.19+): works on MySQL 8.0 CE and 8.4.
        // The older VALUES(col) form is deprecated in 8.0.20+ and removed in 8.4.
        String sql = "INSERT INTO applicants (user_id, education, experience, skills, resume_path, preferred_location, verification_status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?) AS new " +
                "ON DUPLICATE KEY UPDATE education = new.education, experience = new.experience, " +
                "skills = new.skills, resume_path = new.resume_path, preferred_location = new.preferred_location, " +
                "verification_status = new.verification_status";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, applicant.getUserId());
            statement.setString(2, nvl(applicant.getEducation(), "Not specified"));
            statement.setString(3, nvl(applicant.getExperience(), "Not specified"));
            statement.setString(4, nvl(applicant.getSkills(), "Not specified"));
            statement.setString(5, nvl(applicant.getResumePath(), "N/A"));
            statement.setString(6, nvl(applicant.getPreferredLocation(), "Not specified"));
            statement.setString(7, nvl(applicant.getVerificationStatus(), "PENDING"));
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Full applicant = base user row + extension row (JOIN).
    public Applicant findByUserId(int userId) {
        String sql = "SELECT u.user_id, u.name, u.email, u.phone, u.password, a.education, a.experience, a.skills, " +
                "a.resume_path, a.preferred_location, a.verification_status " +
                "FROM users u LEFT JOIN applicants a ON u.user_id = a.user_id WHERE u.user_id = ?";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet set = statement.executeQuery()) {
                if (set.next()) {
                    return mapRow(set);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private Applicant mapRow(ResultSet set) throws SQLException {
        Applicant applicant = new Applicant();
        applicant.setUserId(set.getInt("user_id"));
        applicant.setName(set.getString("name"));
        applicant.setEmail(set.getString("email"));
        applicant.setPhone(set.getString("phone"));
        applicant.setPassword(set.getString("password"));
        applicant.setEducation(set.getString("education"));
        applicant.setExperience(set.getString("experience"));
        applicant.setSkills(set.getString("skills"));
        applicant.setResumePath(set.getString("resume_path"));
        applicant.setPreferredLocation(set.getString("preferred_location"));
        String status = set.getString("verification_status");
        applicant.setVerificationStatus(status == null ? "PENDING" : status);
        return applicant;
    }

    private String nvl(String value, String fallback) {
        return value == null ? fallback : value;
    }
}

