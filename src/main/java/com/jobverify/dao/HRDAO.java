package com.jobverify.dao;

import com.jobverify.model.HR;
import com.jobverify.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** CRUD for the hr_profiles extension table. */
public class HRDAO {

    // Upsert so registration + company-info editing share one method.
    public boolean saveProfile(HR hr) {
        // Row-alias upsert syntax (MySQL 8.0.19+): works on MySQL 8.0 CE and 8.4.
        String sql = "INSERT INTO hr_profiles (user_id, company_name, department) VALUES (?, ?, ?) AS new " +
                "ON DUPLICATE KEY UPDATE company_name = new.company_name, department = new.department";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, hr.getUserId());
            statement.setString(2, hr.getCompanyName() == null ? "" : hr.getCompanyName());
            statement.setString(3, hr.getDepartment() == null ? "" : hr.getDepartment());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Full HR = base user row + extension row (JOIN).
    public HR findByUserId(int userId) {
        String sql = "SELECT u.user_id, u.name, u.email, u.phone, u.password, h.company_name, h.department " +
                "FROM users u LEFT JOIN hr_profiles h ON u.user_id = h.user_id WHERE u.user_id = ?";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet set = statement.executeQuery()) {
                if (set.next()) {
                    HR hr = new HR();
                    hr.setUserId(set.getInt("user_id"));
                    hr.setName(set.getString("name"));
                    hr.setEmail(set.getString("email"));
                    hr.setPhone(set.getString("phone"));
                    hr.setPassword(set.getString("password"));
                    hr.setCompanyName(set.getString("company_name"));
                    hr.setDepartment(set.getString("department"));
                    return hr;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}

