package com.jobverify.dao;

import com.jobverify.model.Verification;
import com.jobverify.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class VerificationDAO {
    public boolean insertVerification(Verification verification) {
        String sql = "INSERT INTO verifications (application_id, item_name, status, remarks, verified_by_user_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, verification.getApplicationId());
            statement.setString(2, verification.getItemName());
            statement.setString(3, verification.getStatus() == null ? "PENDING" : verification.getStatus());
            statement.setString(4, verification.getRemarks());
            if (verification.getVerifiedByUserId() <= 0) {
                statement.setNull(5, java.sql.Types.INTEGER);
            } else {
                statement.setInt(5, verification.getVerifiedByUserId());
            }
            if (statement.executeUpdate() <= 0) {
                return false;
            }
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    verification.setVerificationId(keys.getInt(1));
                }
            }
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Upsert: applicant re-submitting a credential updates the existing PENDING row.
    public boolean upsertApplicantItem(int applicationId, String itemName, String remarks) {
        Verification existing = findByApplicationAndItem(applicationId, itemName);
        if (existing == null) {
            Verification v = new Verification();
            v.setApplicationId(applicationId);
            v.setItemName(itemName);
            v.setStatus("PENDING");
            v.setRemarks(remarks);
            return insertVerification(v);
        }
        String sql = "UPDATE verifications SET remarks = ?, status = 'PENDING' WHERE verification_id = ?";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, remarks);
            statement.setInt(2, existing.getVerificationId());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Verification findByApplicationAndItem(int applicationId, String itemName) {
        String sql = "SELECT * FROM verifications WHERE application_id = ? AND item_name = ?";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, applicationId);
            statement.setString(2, itemName);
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

    // HR review: PENDING -> VERIFIED / FLAGGED / REJECTED + remarks.
    public boolean updateStatus(int verificationId, String status, String remarks, int verifiedByUserId) {
        String sql = "UPDATE verifications SET status = ?, remarks = ?, verified_by_user_id = ? WHERE verification_id = ?";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            statement.setString(2, remarks);
            statement.setInt(3, verifiedByUserId);
            statement.setInt(4, verificationId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Verification> findByApplicationId(int applicationId) {
        List<Verification> verifications = new ArrayList<>();
        String sql = "SELECT * FROM verifications WHERE application_id = ? ORDER BY verification_id DESC";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, applicationId);
            try (ResultSet set = statement.executeQuery()) {
                while (set.next()) {
                    verifications.add(mapRow(set));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return verifications;
    }

    private Verification mapRow(ResultSet set) throws SQLException {
        Verification verification = new Verification();
        verification.setVerificationId(set.getInt("verification_id"));
        verification.setApplicationId(set.getInt("application_id"));
        verification.setItemName(set.getString("item_name"));
        verification.setStatus(set.getString("status"));
        verification.setRemarks(set.getString("remarks"));
        verification.setVerifiedByUserId(set.getInt("verified_by_user_id"));
        return verification;
    }
}
