package com.jobverify.ui;

import com.jobverify.controller.MainController;
import com.jobverify.exception.DuplicateUserException;
import com.jobverify.exception.ValidationException;
import com.jobverify.model.Applicant;
import com.jobverify.model.HR;
import com.jobverify.model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ItemEvent;

public class RegistrationFrame extends JFrame {
    private final MainController controller;
    private final JTextField nameField = new JTextField();
    private final JTextField emailField = new JTextField();
    private final JTextField phoneField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JComboBox<String> roleComboBox = new JComboBox<>(new String[]{User.ROLE_APPLICANT, User.ROLE_HR});
    private final JTextField companyField = new JTextField();
    private final JTextField departmentField = new JTextField();

    private final JPanel contentPanel = new JPanel();
    private final JPanel hrPanel = new JPanel();

    public RegistrationFrame() {
        super("JobVerify - Register");
        this.controller = new MainController();

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(500, 460);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        contentPanel.add(makeRow("Full name:", nameField));
        contentPanel.add(makeRow("Email:", emailField));
        contentPanel.add(makeRow("Phone:", phoneField));
        contentPanel.add(makeRow("Password:", passwordField));
        contentPanel.add(makeRow("Role:", roleComboBox));

        hrPanel.setLayout(new BoxLayout(hrPanel, BoxLayout.Y_AXIS));
        hrPanel.add(makeRow("Company:", companyField));
        hrPanel.add(makeRow("Department:", departmentField));
        hrPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Only show company/department fields for HR registrations
        if (User.ROLE_HR.equals(roleComboBox.getSelectedItem())) {
            contentPanel.add(hrPanel);
        }

        roleComboBox.addItemListener(e -> {
            if (e.getStateChange() != ItemEvent.SELECTED) {
                return;
            }
            String role = (String) roleComboBox.getSelectedItem();
            if (User.ROLE_APPLICANT.equals(role)) {
                contentPanel.remove(hrPanel);
            } else if (hrPanel.getParent() != contentPanel) {
                contentPanel.add(hrPanel);
            }
            contentPanel.revalidate();
            contentPanel.repaint();
        });

        JButton registerButton = new JButton("Create account");
        JButton backButton = new JButton("Back to login");

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(backButton);
        buttonPanel.add(registerButton);

        add(contentPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        registerButton.addActionListener(e -> registerUser());
        backButton.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
    }

    private JPanel makeRow(String labelText, JComponent component) {
        JPanel row = new JPanel(new GridLayout(1, 2, 10, 0));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        row.add(new JLabel(labelText));
        row.add(component);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        return row;
    }

    private void registerUser() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String password = new String(passwordField.getPassword());
        String role = (String) roleComboBox.getSelectedItem();

        try {
            if (User.ROLE_APPLICANT.equals(role)) {
                Applicant applicant = new Applicant();
                applicant.setName(name);
                applicant.setEmail(email);
                applicant.setPhone(phone);
                applicant.setPassword(password);
                applicant.setPreferredLocation("Not specified");
                applicant.setEducation("Not specified");
                applicant.setExperience("Not specified");
                applicant.setSkills("Not specified");
                applicant.setResumePath("N/A");
                applicant.setVerificationStatus("PENDING");
                User created = controller.registerApplicant(applicant);
                JOptionPane.showMessageDialog(this, "Applicant account created for " + created.getName());
                dispose();
                Applicant full = controller.getApplicantProfile(created.getUserId());
                new ApplicantDashboard(full == null ? applicant : full).setVisible(true);
            } else {
                HR hr = new HR();
                hr.setName(name);
                hr.setEmail(email);
                hr.setPhone(phone);
                hr.setPassword(password);
                hr.setCompanyName(companyField.getText().trim());
                hr.setDepartment(departmentField.getText().trim());
                User created = controller.registerHR(hr);
                JOptionPane.showMessageDialog(this, "HR account created for " + created.getName());
                dispose();
                HR full = controller.getHrProfile(created.getUserId());
                new HRDashboard(full == null ? hr : full).setVisible(true);
            }
        } catch (ValidationException | DuplicateUserException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Registration failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}
