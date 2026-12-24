package com.jobverify.ui;

import com.jobverify.controller.MainController;
import com.jobverify.exception.DuplicateApplicationException;
import com.jobverify.exception.ValidationException;
import com.jobverify.model.Applicant;
import com.jobverify.model.Application;
import com.jobverify.model.Job;
import com.jobverify.model.Verification;
import com.jobverify.util.SessionManager;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Applicant workflow: profile -> browse/search jobs -> apply ->
 * submit credentials -> track status. Every button hits the controller.
 */
public class ApplicantDashboard extends JFrame {
    private final MainController controller = new MainController();
    private Applicant applicant;

    private final DefaultListModel<Job> jobListModel = new DefaultListModel<>();
    private final JList<Job> jobList = new JList<>(jobListModel);
    private final JTextField searchField = new JTextField(18);
    private final JTextArea jobDetailArea = new JTextArea(8, 30);

    private final DefaultListModel<String> applicationListModel = new DefaultListModel<>();
    private final JList<String> applicationList = new JList<>(applicationListModel);
    private List<Application> myApplications = new ArrayList<>();

    private final JTextField nameField = new JTextField(18);
    private final JTextField phoneField = new JTextField(18);
    private final JTextField educationField = new JTextField(18);
    private final JTextField experienceField = new JTextField(18);
    private final JTextField skillsField = new JTextField(18);
    private final JTextField locationField = new JTextField(18);

    public ApplicantDashboard(Applicant applicant) {
        super("JobVerify - Applicant Dashboard");
        this.applicant = applicant;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 620);
        setLocationRelativeTo(null);

        JLabel title = new JLabel("Welcome, " + applicant.getName() + " (Applicant)", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        add(title, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Browse Jobs", buildJobsPanel());
        tabs.addTab("My Applications", buildApplicationsPanel());
        tabs.addTab("My Profile", buildProfilePanel());
        add(tabs, BorderLayout.CENTER);

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> {
            controller.logout();
            SessionManager.getInstance().clearSession();
            dispose();
            new LoginFrame().setVisible(true);
        });
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(logoutButton);
        add(south, BorderLayout.SOUTH);

        refreshJobs("");
        refreshApplications();
        loadProfileFields();
    }

    // ---- Jobs tab: search + details + apply ----
    private JPanel buildJobsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Search:"));
        top.add(searchField);
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> refreshJobs(searchField.getText()));
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> { searchField.setText(""); refreshJobs(""); });
        top.add(searchButton);
        top.add(refreshButton);
        panel.add(top, BorderLayout.NORTH);

        jobList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        jobList.addListSelectionListener(e -> showSelectedJob());
        JScrollPane listScroll = new JScrollPane(jobList);
        listScroll.setPreferredSize(new Dimension(320, 0));
        panel.add(listScroll, BorderLayout.WEST);

        jobDetailArea.setEditable(false);
        jobDetailArea.setLineWrap(true);
        jobDetailArea.setWrapStyleWord(true);
        panel.add(new JScrollPane(jobDetailArea), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton detailsButton = new JButton("View Details");
        detailsButton.addActionListener(e -> showSelectedJob());
        JButton applyButton = new JButton("Apply for Selected Job");
        applyButton.addActionListener(e -> applyForSelectedJob());
        actions.add(detailsButton);
        actions.add(applyButton);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshJobs(String keyword) {
        jobListModel.clear();
        List<Job> jobs = controller.searchJobs(keyword);
        if (jobs.isEmpty()) {
            jobDetailArea.setText("No jobs found. Please check back later.");
            return;
        }
        for (Job job : jobs) {
            jobListModel.addElement(job);
        }
    }

    private void showSelectedJob() {
        Job job = jobList.getSelectedValue();
        if (job == null) {
            return;
        }
        Job full = controller.getJobById(job.getJobId());
        if (full == null) {
            full = job;
        }
        jobDetailArea.setText("Job ID: " + full.getJobId() + "\n"
                + "Title: " + full.getTitle() + "\n"
                + "Company: " + full.getCompanyName() + "\n"
                + "Location: " + full.getLocation() + "\n\n"
                + "Description:\n" + full.getDescription() + "\n\n"
                + "Requirements:\n" + full.getRequirements());
    }

    private void applyForSelectedJob() {
        Job job = jobList.getSelectedValue();
        if (job == null) {
            JOptionPane.showMessageDialog(this, "Please select a job first.");
            return;
        }
        String coverLetter = promptCoverLetter(job);
        if (coverLetter == null) {
            return;
        }
        try {
            boolean ok = controller.applyForJob(job.getJobId(), applicant.getUserId(), coverLetter.trim());
            if (ok) {
                JOptionPane.showMessageDialog(this, "Application submitted. Verification items created as PENDING.");
                refreshApplications();
            } else {
                JOptionPane.showMessageDialog(this, "Application could not be submitted.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (DuplicateApplicationException | ValidationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot apply", JOptionPane.WARNING_MESSAGE);
        }
    }

    private String promptCoverLetter(Job job) {
        JTextArea area = new JTextArea(12, 45);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font("SansSerif", Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(520, 320));

        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.add(new JLabel("Cover letter for '" + job.getTitle() + "':"), BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        JOptionPane pane = new JOptionPane(panel, JOptionPane.PLAIN_MESSAGE, JOptionPane.OK_CANCEL_OPTION);
        JDialog dialog = pane.createDialog(this, "Apply for " + job.getTitle());
        dialog.setVisible(true);

        Object value = pane.getValue();
        if (value == null) {
            return null;
        }
        if (value instanceof Integer && ((Integer) value).intValue() == JOptionPane.OK_OPTION) {
            return area.getText();
        }
        return null;
    }

    // ---- Applications tab: track status + submit credentials ----
    private JPanel buildApplicationsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        applicationList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(applicationList), BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshApplications());
        JButton credentialButton = new JButton("Submit Credential");
        credentialButton.addActionListener(e -> submitCredential());
        JButton statusButton = new JButton("View Verification Status");
        statusButton.addActionListener(e -> viewVerificationStatus());
        actions.add(refreshButton);
        actions.add(credentialButton);
        actions.add(statusButton);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshApplications() {
        applicationListModel.clear();
        myApplications = controller.getMyApplications(applicant.getUserId());
        for (Application a : myApplications) {
            Job job = controller.getJobById(a.getJobId());
            String jobTitle = job == null ? ("Job #" + a.getJobId()) : job.getTitle();
            applicationListModel.addElement("App #" + a.getApplicationId() + " | " + jobTitle + " | " + a.getStatus());
        }
    }

    private Application selectedApplication() {
        int index = applicationList.getSelectedIndex();
        if (index < 0 || index >= myApplications.size()) {
            JOptionPane.showMessageDialog(this, "Please select an application first.");
            return null;
        }
        return myApplications.get(index);
    }

    private void submitCredential() {
        Application app = selectedApplication();
        if (app == null) {
            return;
        }
        String[] items = {"Education", "Experience", "Resume", "ID Proof", "Certificates"};
        String item = (String) JOptionPane.showInputDialog(this, "Credential type:", "Submit Credential",
                JOptionPane.PLAIN_MESSAGE, null, items, items[0]);
        if (item == null) {
            return;
        }
        String details = JOptionPane.showInputDialog(this, "Details for '" + item + "':");
        if (details == null) {
            return;
        }
        try {
            boolean ok = controller.submitCredential(app.getApplicationId(), item, details.trim());
            String msg = ok ? "Credential submitted for HR review (PENDING)." : "Could not submit credential.";
            JOptionPane.showMessageDialog(this, msg, ok ? "Done" : "Error",
                    ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
        } catch (ValidationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid input", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void viewVerificationStatus() {
        Application app = selectedApplication();
        if (app == null) {
            return;
        }
        List<Verification> items = controller.getVerifications(app.getApplicationId());
        StringBuilder sb = new StringBuilder("Application #" + app.getApplicationId() + " - " + app.getStatus() + "\n");
        if (app.getDecisionRemark() != null && !app.getDecisionRemark().isBlank()) {
            sb.append("HR remark: ").append(app.getDecisionRemark()).append("\n");
        }
        if (items.isEmpty()) {
            sb.append("\nNo verification items yet.");
        } else {
            sb.append("\nVerification items:\n");
            for (Verification v : items) {
                sb.append("- ").append(v.getItemName()).append(": ").append(v.getStatus());
                if (v.getRemarks() != null && !v.getRemarks().isBlank()) {
                    sb.append(" (").append(v.getRemarks()).append(")");
                }
                sb.append("\n");
            }
        }
        JOptionPane.showMessageDialog(this, sb.toString(), "Verification Status", JOptionPane.INFORMATION_MESSAGE);
    }

    // ---- Profile tab ----
    private JPanel buildProfilePanel() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Phone:"));
        panel.add(phoneField);
        panel.add(new JLabel("Education:"));
        panel.add(educationField);
        panel.add(new JLabel("Experience:"));
        panel.add(experienceField);
        panel.add(new JLabel("Skills:"));
        panel.add(skillsField);
        panel.add(new JLabel("Preferred location:"));
        panel.add(locationField);
        JButton saveButton = new JButton("Save Profile");
        saveButton.addActionListener(e -> saveProfile());
        JButton reloadButton = new JButton("Reload");
        reloadButton.addActionListener(e -> loadProfileFields());
        panel.add(saveButton);
        panel.add(reloadButton);
        return panel;
    }

    private void loadProfileFields() {
        Applicant fresh = controller.getApplicantProfile(applicant.getUserId());
        if (fresh != null) {
            applicant = fresh;
        }
        nameField.setText(applicant.getName());
        phoneField.setText(applicant.getPhone());
        educationField.setText(applicant.getEducation());
        experienceField.setText(applicant.getExperience());
        skillsField.setText(applicant.getSkills());
        locationField.setText(applicant.getPreferredLocation());
    }

    private void saveProfile() {
        applicant.setName(nameField.getText().trim());
        applicant.setPhone(phoneField.getText().trim());
        applicant.setEducation(educationField.getText().trim());
        applicant.setExperience(experienceField.getText().trim());
        applicant.setSkills(skillsField.getText().trim());
        applicant.setPreferredLocation(locationField.getText().trim());
        try {
            boolean ok = controller.saveApplicantProfile(applicant);
            JOptionPane.showMessageDialog(this, ok ? "Profile saved." : "Profile could not be saved.",
                    ok ? "Done" : "Error",
                    ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
        } catch (ValidationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid input", JOptionPane.WARNING_MESSAGE);
        }
    }
}

