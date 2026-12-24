package com.jobverify.main;

import com.jobverify.ui.LoginFrame;
import com.jobverify.util.DatabaseConnection;

import javax.swing.*;

/**
 * Application entry point. Tries to create jobverify_db + tables on
 * startup; if MySQL is down the login screen still opens with a warning.
 */
public class JobVerifyApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                DatabaseConnection.initializeDatabase();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                        "Could not connect to MySQL.\n"
                                + "Start MySQL 8.x, create database 'jobverify_db',\n"
                                + "or set JOBVERIFY_DB_URL / USERNAME / PASSWORD.\n\n"
                                + "Details: " + e.getMessage(),
                        "Database warning", JOptionPane.WARNING_MESSAGE);
            }
            new LoginFrame().setVisible(true);
        });
    }
}

