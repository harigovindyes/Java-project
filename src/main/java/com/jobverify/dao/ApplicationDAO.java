package com.jobverify.dao;

import com.jobverify.model.Application;
import com.jobverify.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ApplicationDAO {
    public boolean submitApplication(Application application) {
        String sql = "INSERT INTO applications (job_id, applicant_id, cover_letter, status) VALUES (?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, application.getJobId());
            statement.setInt(2, application.getApplicantId());
            statement.setString(3, application.getCoverLetter());
            statement.setString(4, application.getStatus() == null ? "PENDING" : application.getStatus());
            if (statement.executeUpdate() <= 0) {
                return false;
            }
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    application.setApplicationId(keys.getInt(1));
                }
            }
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean existsApplication(int jobId, int applicantId) {
        String sql = "SELECT 1 FROM applications WHERE job_id = ? AND applicant_id = ? LIMIT 1";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, jobId);
            statement.setInt(2, applicantId);
            try (ResultSet set = statement.executeQuery()) {
                return set.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Application> findByApplicantId(int applicantId) {
        List<Application> applications = new ArrayList<>();
        String sql = "SELECT * FROM applications WHERE applicant_id = ? ORDER BY application_id DESC";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, applicantId);
            try (ResultSet set = statement.executeQuery()) {
                while (set.next()) {
                    applications.add(mapRow(set));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return applications;
    }

    public List<Application> findByJobId(int jobId) {
        List<Application> applications = new ArrayList<>();
        String sql = "SELECT * FROM applications WHERE job_id = ? ORDER BY application_id DESC";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, jobId);
            try (ResultSet set = statement.executeQuery()) {
                while (set.next()) {
                    applications.add(mapRow(set));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return applications;
    }

    public boolean updateStatus(int applicationId, String status, String remark) {
        String sql = "UPDATE applications SET status = ?, decision_remark = ? WHERE application_id = ?";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            statement.setString(2, remark);
            statement.setInt(3, applicationId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Single application by id (used before approve/reject).
    public Application findById(int applicationId) {
        String sql = "SELECT * FROM applications WHERE application_id = ?";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, applicationId);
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

    // All applications for jobs posted by one HR user (HR inbox), with job title.
    public List<Application> findByHrUserId(int hrUserId) {
        List<Application> applications = new ArrayList<>();
        String sql = "SELECT a.* FROM applications a JOIN jobs j ON a.job_id = j.job_id " +
                "WHERE j.posted_by_user_id = ? ORDER BY a.application_id DESC";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, hrUserId);
            try (ResultSet set = statement.executeQuery()) {
                while (set.next()) {
                    applications.add(mapRow(set));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return applications;
    }

    private Application mapRow(ResultSet set) throws SQLException {
        Application application = new Application();
        application.setApplicationId(set.getInt("application_id"));
        application.setJobId(set.getInt("job_id"));
        application.setApplicantId(set.getInt("applicant_id"));
        application.setCoverLetter(set.getString("cover_letter"));
        application.setStatus(set.getString("status"));
        Object ts = set.getObject("submitted_at");
        application.setSubmittedAt(ts == null ? "" : ts.toString());
        application.setDecisionRemark(set.getString("decision_remark"));
        return application;
    }
}
