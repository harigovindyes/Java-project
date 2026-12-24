package com.jobverify.dao;

import com.jobverify.model.Job;
import com.jobverify.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Full CRUD for jobs: create, read, update, close (soft) + hard delete. */
public class JobDAO {

    // CREATE — generated job_id is set back onto the object.
    public boolean insertJob(Job job) {
        String sql = "INSERT INTO jobs (title, company_name, location, description, requirements, posted_by_user_id, active) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, job.getTitle());
            statement.setString(2, job.getCompanyName());
            statement.setString(3, job.getLocation());
            statement.setString(4, job.getDescription());
            statement.setString(5, job.getRequirements());
            statement.setInt(6, job.getPostedByUserId());
            statement.setBoolean(7, job.isActive());
            if (statement.executeUpdate() <= 0) {
                return false;
            }
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    job.setJobId(keys.getInt(1));
                }
            }
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // UPDATE — HR edits their own posting.
    public boolean updateJob(Job job) {
        String sql = "UPDATE jobs SET title = ?, company_name = ?, location = ?, description = ?, requirements = ?, active = ? WHERE job_id = ?";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, job.getTitle());
            statement.setString(2, job.getCompanyName());
            statement.setString(3, job.getLocation());
            statement.setString(4, job.getDescription());
            statement.setString(5, job.getRequirements());
            statement.setBoolean(6, job.isActive());
            statement.setInt(7, job.getJobId());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Job> findAllJobs() {
        List<Job> jobs = new ArrayList<>();
        String sql = "SELECT * FROM jobs WHERE active = true ORDER BY job_id DESC";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet set = statement.executeQuery()) {
            while (set.next()) {
                jobs.add(mapRow(set));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return jobs;
    }

    public Job findById(int jobId) {
        String sql = "SELECT * FROM jobs WHERE job_id = ?";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, jobId);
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

    // Jobs posted by one HR user (HR dashboard "My postings").
    public List<Job> findByPostedBy(int userId) {
        List<Job> jobs = new ArrayList<>();
        String sql = "SELECT * FROM jobs WHERE posted_by_user_id = ? ORDER BY job_id DESC";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet set = statement.executeQuery()) {
                while (set.next()) {
                    jobs.add(mapRow(set));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return jobs;
    }

    // Keyword search over title / company / location / requirements.
    public List<Job> searchJobs(String keyword) {
        List<Job> jobs = new ArrayList<>();
        String sql = "SELECT * FROM jobs WHERE active = TRUE AND (title LIKE ? OR company_name LIKE ? OR location LIKE ? OR requirements LIKE ?) ORDER BY job_id DESC";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";
            statement.setString(1, like);
            statement.setString(2, like);
            statement.setString(3, like);
            statement.setString(4, like);
            try (ResultSet set = statement.executeQuery()) {
                while (set.next()) {
                    jobs.add(mapRow(set));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return jobs;
    }

    public boolean closeById(int jobId) {
        String sql = "UPDATE jobs SET active = false WHERE job_id = ?";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, jobId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Backwards-compatible name: soft-close (kept because older service code calls it).
    public boolean deleteById(int jobId) {
        return closeById(jobId);
    }

    // Hard delete: permanently removes the row. Applications + verifications
    // cascade-delete via FKs (applications.job_id ON DELETE CASCADE,
    // verifications.application_id ON DELETE CASCADE).
    public boolean hardDeleteById(int jobId) {
        String sql = "DELETE FROM jobs WHERE job_id = ?";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, jobId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private Job mapRow(ResultSet set) throws SQLException {
        Job job = new Job();
        job.setJobId(set.getInt("job_id"));
        job.setTitle(set.getString("title"));
        job.setCompanyName(set.getString("company_name"));
        job.setLocation(set.getString("location"));
        job.setDescription(set.getString("description"));
        job.setRequirements(set.getString("requirements"));
        job.setPostedByUserId(set.getInt("posted_by_user_id"));
        job.setActive(set.getBoolean("active"));
        return job;
    }
}
