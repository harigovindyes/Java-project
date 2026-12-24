package com.jobverify.ui;

import com.jobverify.controller.MainController;
import com.jobverify.exception.InvalidOperationException;
import com.jobverify.exception.ValidationException;
import com.jobverify.model.Applicant;
import com.jobverify.model.Application;
import com.jobverify.model.HR;
import com.jobverify.model.Job;
import com.jobverify.model.Verification;
import com.jobverify.util.SessionManager;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * HR workflow: company profile -> post/edit/close jobs ->
 * review applications -> verify credentials -> approve/reject.
 */
public class HRDashboard extends JFrame {
    private final MainController controller = new MainController();
    private HR hr;

    private final DefaultListModel<Job> jobListModel = new DefaultListModel<>();
    private final JList<Job> jobList = new JList<>(jobListModel);
    private List<Job> myJobs = new ArrayList<>();
    private final JTextArea jobDetailArea = new JTextArea(8, 30);

    private final DefaultListModel<String> appListModel = new DefaultListModel<>();
    private final JList<String> appList = new JList<>(appListModel);
    private List<Application> inbox = new ArrayList<>();

    private final JTextField companyField = new JTextField(18);
    private final JTextField deptField = new JTextField(18);
    private final JTextField hrNameField = new JTextField(18);
    private final JTextField hrPhoneField = new JTextField(18);

    public HRDashboard(HR hr) {
        super("JobVerify - HR Dashboard");
        this.hr = hr;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 620);
        setLocationRelativeTo(null);

        JLabel title = new JLabel("Welcome, " + hr.getName() + " (HR)", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        add(title, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("My Job Postings", buildJobsPanel());
        tabs.addTab("Applications Inbox", buildInboxPanel());
        tabs.addTab("Company Profile", buildProfilePanel());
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

        refreshJobs();
        refreshInbox();
        loadProfileFields();
    }

    // ---- Jobs tab ----
    private JPanel buildJobsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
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
        JButton newButton = new JButton("Post New Job");
        newButton.addActionListener(e -> postJobDialog());
        JButton editButton = new JButton("Edit Selected");
        editButton.addActionListener(e -> editJobDialog());
        JButton closeButton = new JButton("Close Selected");
        closeButton.addActionListener(e -> closeSelectedJob());
        JButton deleteButton = new JButton("Delete Selected");
        deleteButton.setToolTipText("Permanently delete this posting and its applications");
        deleteButton.addActionListener(e -> deleteSelectedJob());
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshJobs());
        actions.add(newButton);
        actions.add(editButton);
        actions.add(closeButton);
        actions.add(deleteButton);
        actions.add(refreshButton);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshJobs() {
        jobListModel.clear();
        myJobs = controller.getJobsByHr(hr.getUserId());
        for (Job j : myJobs) {
            jobListModel.addElement(j);
        }
        if (!myJobs.isEmpty() && jobList.getSelectedIndex() < 0) {
            jobList.setSelectedIndex(0);
        }
        showSelectedJob();
    }

    private Job selectedJob() {
        int i = jobList.getSelectedIndex();
        if (i < 0 || i >= myJobs.size()) {
            JOptionPane.showMessageDialog(this, "Please select a job first.");
            return null;
        }
        return myJobs.get(i);
    }

    private void showSelectedJob() {
        int i = jobList.getSelectedIndex();
        if (i < 0 || i >= myJobs.size()) {
            jobDetailArea.setText("No job selected.");
            return;
        }
        Job j = myJobs.get(i);
        jobDetailArea.setText("Job ID: " + j.getJobId() + "\nTitle: " + j.getTitle()
                + "\nCompany: " + j.getCompanyName() + "\nLocation: " + j.getLocation()
                + "\nActive: " + j.isActive() + "\n\nDescription:\n" + j.getDescription()
                + "\n\nRequirements:\n" + j.getRequirements());
    }

    private void postJobDialog() {
        JTextField titleF = new JTextField(20);
        JTextField companyF = new JTextField(hr.getCompanyName() == null ? "" : hr.getCompanyName(), 20);
        JTextField locationF = new JTextField(20);
        JTextArea descA = new JTextArea(4, 20);
        JTextArea reqA = new JTextArea(4, 20);
        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        p.add(new JLabel("Title:"));
        p.add(titleF);
        p.add(new JLabel("Company:"));
        p.add(companyF);
        p.add(new JLabel("Location:"));
        p.add(locationF);
        p.add(new JLabel("Description:"));
        p.add(new JScrollPane(descA));
        p.add(new JLabel("Requirements:"));
        p.add(new JScrollPane(reqA));
        int ok = JOptionPane.showConfirmDialog(this, p, "Post New Job", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) {
            return;
        }
        Job job = new Job();
        job.setTitle(titleF.getText().trim());
        job.setCompanyName(companyF.getText().trim());
        job.setLocation(locationF.getText().trim());
        job.setDescription(descA.getText().trim());
        job.setRequirements(reqA.getText().trim());
        job.setPostedByUserId(hr.getUserId());
        try {
            boolean created = controller.createJob(job);
            JOptionPane.showMessageDialog(this, created ? "Job posted." : "Job could not be posted.");
            refreshJobs();
        } catch (ValidationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid input", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void editJobDialog() {
        Job j = selectedJob();
        if (j == null) {
            return;
        }
        JTextField titleF = new JTextField(j.getTitle(), 20);
        JTextField companyF = new JTextField(j.getCompanyName(), 20);
        JTextField locationF = new JTextField(j.getLocation(), 20);
        JTextArea descA = new JTextArea(j.getDescription(), 4, 20);
        JTextArea reqA = new JTextArea(j.getRequirements(), 4, 20);
        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        p.add(new JLabel("Title:"));
        p.add(titleF);
        p.add(new JLabel("Company:"));
        p.add(companyF);
        p.add(new JLabel("Location:"));
        p.add(locationF);
        p.add(new JLabel("Description:"));
        p.add(new JScrollPane(descA));
        p.add(new JLabel("Requirements:"));
        p.add(new JScrollPane(reqA));
        int ok = JOptionPane.showConfirmDialog(this, p, "Edit Job #" + j.getJobId(), JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) {
            return;
        }
        j.setTitle(titleF.getText().trim());
        j.setCompanyName(companyF.getText().trim());
        j.setLocation(locationF.getText().trim());
        j.setDescription(descA.getText().trim());
        j.setRequirements(reqA.getText().trim());
        try {
            boolean updated = controller.updateJob(j);
            JOptionPane.showMessageDialog(this, updated ? "Job updated." : "Job could not be updated.");
            refreshJobs();
        } catch (ValidationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid input", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void closeSelectedJob() {
        Job j = selectedJob();
        if (j == null) {
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this, "Close '" + j.getTitle() + "'? It will disappear for applicants.",
                "Close Job", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            boolean closed = controller.closeJob(j.getJobId(), hr.getUserId());
            JOptionPane.showMessageDialog(this, closed ? "Job closed." : "Job could not be closed.");
        } catch (ValidationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot close job", JOptionPane.WARNING_MESSAGE);
        }
        refreshJobs();
    }

    private void deleteSelectedJob() {
        Job j = selectedJob();
        if (j == null) {
            return;
        }
        int appCount = controller.getApplicationsByJob(j.getJobId()).size();
        String message = "Permanently DELETE '" + j.getTitle() + "' (Job #" + j.getJobId() + ")?\n"
                + "This cannot be undone."
                + (appCount > 0 ? "\nIt has " + appCount + " application(s) which will also be deleted."
                                : "\nIt has no applications.");
        int ok = JOptionPane.showConfirmDialog(this, message,
                "Delete Job Permanently", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.YES_OPTION) {
            return;
        }
        // Second confirmation to guard against misclicks (delete is irreversible).
        int again = JOptionPane.showConfirmDialog(this,
                "Are you really sure? Type YES means the job and its applications are gone forever.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (again != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            boolean deleted = controller.deleteJob(j.getJobId(), hr.getUserId());
            JOptionPane.showMessageDialog(this, deleted ? "Job deleted permanently." : "Job could not be deleted.");
        } catch (ValidationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot delete job", JOptionPane.WARNING_MESSAGE);
        }
        refreshJobs();
        refreshInbox();
    }

    // ---- Inbox tab ----
    private JPanel buildInboxPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        appList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(appList), BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refreshB = new JButton("Refresh");
        refreshB.addActionListener(e -> refreshInbox());
        JButton detailB = new JButton("View Applicant");
        detailB.addActionListener(e -> viewApplicantDetail());
        JButton verifyB = new JButton("Review Verifications");
        verifyB.addActionListener(e -> reviewVerifications());
        JButton approveB = new JButton("Approve");
        approveB.addActionListener(e -> decideSelected("APPROVED"));
        JButton rejectB = new JButton("Reject");
        rejectB.addActionListener(e -> decideSelected("REJECTED"));
        actions.add(refreshB);
        actions.add(detailB);
        actions.add(verifyB);
        actions.add(approveB);
        actions.add(rejectB);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshInbox() {
        appListModel.clear();
        inbox = controller.getApplicationsForHr(hr.getUserId());
        for (Application a : inbox) {
            Job job = controller.getJobById(a.getJobId());
            String jt = job == null ? ("Job #" + a.getJobId()) : job.getTitle();
            appListModel.addElement("App #" + a.getApplicationId() + " | " + jt + " | " + a.getStatus());
        }
    }

    private Application selectedApplication() {
        int i = appList.getSelectedIndex();
        if (i < 0 || i >= inbox.size()) {
            JOptionPane.showMessageDialog(this, "Please select an application first.");
            return null;
        }
        return inbox.get(i);
    }

    private void viewApplicantDetail() {
        Application a = selectedApplication();
        if (a == null) {
            return;
        }
        Applicant applicant = controller.getApplicantProfile(a.getApplicantId());
        Job job = controller.getJobById(a.getJobId());
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        addDetailRow(panel, gbc, row++, "Application #", String.valueOf(a.getApplicationId()));
        addDetailRow(panel, gbc, row++, "Status", a.getStatus());
        addDetailRow(panel, gbc, row++, "Job", job == null ? String.valueOf(a.getJobId()) : job.getTitle());
        addDetailRow(panel, gbc, row++, "Company", job == null ? "-" : job.getCompanyName());

        if (applicant == null) {
            addDetailRow(panel, gbc, row++, "Applicant", "Applicant profile not found.");
        } else {
            addDetailRow(panel, gbc, row++, "Applicant", applicant.getName());
            addDetailRow(panel, gbc, row++, "Email", applicant.getEmail());
            addDetailRow(panel, gbc, row++, "Phone", applicant.getPhone());
            addDetailRow(panel, gbc, row++, "Education", applicant.getEducation());
            addDetailRow(panel, gbc, row++, "Experience", applicant.getExperience());
            addDetailRow(panel, gbc, row++, "Skills", applicant.getSkills());
            addDetailRow(panel, gbc, row++, "Location", applicant.getPreferredLocation());
        }

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        JLabel coverLabel = new JLabel("Cover letter:");
        coverLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        panel.add(coverLabel, gbc);

        JTextArea coverArea = new JTextArea(a.getCoverLetter() == null ? "-" : a.getCoverLetter(), 6, 40);
        coverArea.setLineWrap(true);
        coverArea.setWrapStyleWord(true);
        coverArea.setEditable(false);
        coverArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
        JScrollPane coverScroll = new JScrollPane(coverArea);
        coverScroll.setPreferredSize(new Dimension(460, 140));

        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        panel.add(coverScroll, gbc);

        JOptionPane.showMessageDialog(this, panel, "Applicant Detail", JOptionPane.INFORMATION_MESSAGE);
    }

    private void addDetailRow(JPanel panel, GridBagConstraints gbc, int row, String label, String value) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        JLabel l = new JLabel(label + ":");
        l.setFont(new Font("SansSerif", Font.BOLD, 12));
        panel.add(l, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        JTextField f = new JTextField(value == null ? "" : value);
        f.setEditable(false);
        f.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
        panel.add(f, gbc);
    }

    private void reviewVerifications() {
        Application a = selectedApplication();
        if (a == null) {
            return;
        }
        List<Verification> items = controller.getVerifications(a.getApplicationId());
        if (items.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No verification items for application #" + a.getApplicationId());
            return;
        }
        String[] options = new String[items.size()];
        for (int i = 0; i < items.size(); i++) {
            Verification v = items.get(i);
            options[i] = v.getItemName() + " [" + v.getStatus() + "]";
        }
        String picked = (String) JOptionPane.showInputDialog(this, "Select item to review:", "Review Verifications",
                JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
        if (picked == null) {
            return;
        }
        Verification target = items.get(java.util.Arrays.asList(options).indexOf(picked));
        String[] statuses = {"PENDING", "VERIFIED", "FLAGGED", "REJECTED"};
        String status = (String) JOptionPane.showInputDialog(this, "New status for '" + target.getItemName() + "':",
                "Review", JOptionPane.PLAIN_MESSAGE, null, statuses, target.getStatus());
        if (status == null) {
            return;
        }
        String remarks = JOptionPane.showInputDialog(this, "Remarks:");
        if (remarks == null) {
            return;
        }
        try {
            boolean ok = controller.reviewVerification(target.getVerificationId(), status, remarks.trim(), hr.getUserId());
            JOptionPane.showMessageDialog(this, ok ? "Verification updated." : "Update failed.");
        } catch (ValidationException | InvalidOperationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Review failed", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void decideSelected(String decision) {
        Application a = selectedApplication();
        if (a == null) {
            return;
        }
        String remark = promptRemark(decision);
        if (remark == null) {
            return;
        }
        try {
            boolean ok = controller.decideApplication(a.getApplicationId(), decision, remark.trim());
            JOptionPane.showMessageDialog(this, ok ? "Application " + decision.toLowerCase() + "." : "Decision failed.");
            refreshInbox();
        } catch (InvalidOperationException | ValidationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot decide", JOptionPane.WARNING_MESSAGE);
        }
    }

    private String promptRemark(String decision) {
        JTextArea area = new JTextArea(8, 40);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font("SansSerif", Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(460, 200));

        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.add(new JLabel("Remark for " + decision.toLowerCase() + ":"), BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        JOptionPane pane = new JOptionPane(panel, JOptionPane.PLAIN_MESSAGE, JOptionPane.OK_CANCEL_OPTION);
        JDialog dialog = pane.createDialog(this, decision + " Application");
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

    // ---- Company profile tab ----
    private JPanel buildProfilePanel() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.add(new JLabel("Name:"));
        panel.add(hrNameField);
        panel.add(new JLabel("Phone:"));
        panel.add(hrPhoneField);
        panel.add(new JLabel("Company:"));
        panel.add(companyField);
        panel.add(new JLabel("Department:"));
        panel.add(deptField);
        JButton saveButton = new JButton("Save Profile");
        saveButton.addActionListener(e -> saveProfile());
        JButton reloadButton = new JButton("Reload");
        reloadButton.addActionListener(e -> loadProfileFields());
        panel.add(saveButton);
        panel.add(reloadButton);
        return panel;
    }

    private void loadProfileFields() {
        HR fresh = controller.getHrProfile(hr.getUserId());
        if (fresh != null) {
            hr = fresh;
        }
        hrNameField.setText(hr.getName());
        hrPhoneField.setText(hr.getPhone());
        companyField.setText(hr.getCompanyName());
        deptField.setText(hr.getDepartment());
    }

    private void saveProfile() {
        hr.setName(hrNameField.getText().trim());
        hr.setPhone(hrPhoneField.getText().trim());
        hr.setCompanyName(companyField.getText().trim());
        hr.setDepartment(deptField.getText().trim());
        try {
            boolean ok = controller.saveHrProfile(hr);
            JOptionPane.showMessageDialog(this, ok ? "Company profile saved." : "Save failed.");
        } catch (ValidationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid input", JOptionPane.WARNING_MESSAGE);
        }
    }
}
