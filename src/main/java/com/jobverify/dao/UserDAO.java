package com.jobverify.dao;

import com.jobverify.model.Applicant;
import com.jobverify.model.HR;
import com.jobverify.model.User;
import com.jobverify.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Data access for the shared users table.
 * Uses PreparedStatement + try-with-resources everywhere.
 */
public class UserDAO {

    // Find any user by email; returns the correct subclass (Applicant or HR).
    public User findByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email = ?";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Find any user by id (used to refresh the logged-in user).
    public User findById(int userId) {
        String sql = "SELECT * FROM users WHERE user_id = ?";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Insert a user row; generated id is set back onto the object.
    // Returns false on duplicate email (unique constraint) or other failure.
    public boolean insertUser(User user) {
        String sql = "INSERT INTO users (name, email, phone, password, user_type) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, user.getName());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPhone());
            statement.setString(4, user.getPassword());
            statement.setString(5, user.getUserType());
            if (statement.executeUpdate() <= 0) {
                return false;
            }
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    user.setUserId(keys.getInt(1));
                }
            }
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Update base fields (used by profile editing).
    public boolean updateUser(User user) {
        String sql = "UPDATE users SET name = ?, phone = ?, password = ? WHERE user_id = ?";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getName());
            statement.setString(2, user.getPhone());
            statement.setString(3, user.getPassword());
            statement.setInt(4, user.getUserId());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Polymorphism: build Applicant or HR from the user_type column.
    private User mapRow(ResultSet rs) throws SQLException {
        String userType = rs.getString("user_type");
        if (User.ROLE_APPLICANT.equalsIgnoreCase(userType)) {
            Applicant applicant = new Applicant();
            fillBase(applicant, rs);
            return applicant;
        }
        HR hr = new HR();
        fillBase(hr, rs);
        return hr;
    }

    private void fillBase(User user, ResultSet rs) throws SQLException {
        user.setUserId(rs.getInt("user_id"));
        user.setName(rs.getString("name"));
        user.setEmail(rs.getString("email"));
        user.setPhone(rs.getString("phone"));
        user.setPassword(rs.getString("password"));
    }
}

