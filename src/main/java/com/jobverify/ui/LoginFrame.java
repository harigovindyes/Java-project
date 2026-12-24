package com.jobverify.ui;

import com.jobverify.controller.MainController;
import com.jobverify.exception.AuthenticationException;
import com.jobverify.exception.ValidationException;
import com.jobverify.model.Applicant;
import com.jobverify.model.HR;
import com.jobverify.model.User;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final MainController controller;
    private final JTextField emailField;
    private final JPasswordField passwordField;

    public LoginFrame() {
        super("JobVerify - Login");
        this.controller = new MainController();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 300);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(15, 15));

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("JobVerify", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));

        JLabel emailLabel = new JLabel("Email:");
        emailField = new JTextField(20);
        JLabel passwordLabel = new JLabel("Password:");
        passwordField = new JPasswordField(20);

        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("Register");

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(emailLabel, gbc);
        gbc.gridx = 1; formPanel.add(emailField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(passwordLabel, gbc);
        gbc.gridx = 1; formPanel.add(passwordField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; formPanel.add(loginButton, gbc);
        gbc.gridy = 3; formPanel.add(registerButton, gbc);

        add(titleLabel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);

        loginButton.addActionListener(e -> attemptLogin());
        registerButton.addActionListener(e -> {
            dispose();
            new RegistrationFrame().setVisible(true);
        });
    }

    private void attemptLogin() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        try {
            User user = controller.login(email, password);
            dispose();
            if (user instanceof Applicant) {
                new ApplicantDashboard((Applicant) user).setVisible(true);
            } else if (user instanceof HR) {
                new HRDashboard((HR) user).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Unknown user type.");
            }
        } catch (AuthenticationException | ValidationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Login failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}
