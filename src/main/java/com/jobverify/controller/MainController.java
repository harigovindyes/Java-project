package com.jobverify.controller;

import com.jobverify.exception.AuthenticationException;
import com.jobverify.exception.DuplicateApplicationException;
import com.jobverify.exception.DuplicateUserException;
import com.jobverify.exception.InvalidOperationException;
import com.jobverify.exception.ValidationException;
import com.jobverify.model.Applicant;
import com.jobverify.model.Application;
import com.jobverify.model.HR;
import com.jobverify.model.Job;
import com.jobverify.model.User;
import com.jobverify.model.Verification;
import com.jobverify.service.ApplicantService;
import com.jobverify.service.ApplicationService;
import com.jobverify.service.AuthenticationService;
import com.jobverify.service.HrService;
import com.jobverify.service.JobService;
import com.jobverify.service.VerificationService;
import com.jobverify.util.SessionManager;

import java.util.List;

/**
 * Single entry point for all Swing screens.
 * Flow: Swing UI -> MainController -> Service -> DAO -> JDBC -> MySQL.
 * No SQL lives in the UI layer.
 */
public class MainController {
    private final AuthenticationService authenticationService;
    private final ApplicantService applicantService;
    private final HrService hrService;
    private final JobService jobService;
    private final ApplicationService applicationService;
    private final VerificationService verificationService;

    public MainController() {
        this.authenticationService = new AuthenticationService();
        this.applicantService = new ApplicantService();
        this.hrService = new HrService();
        this.jobService = new JobService();
        this.applicationService = new ApplicationService();
        this.verificationService = new VerificationService();
    }

    // ---- Auth ----
    public User login(String email, String password) throws AuthenticationException, ValidationException {
        User user = authenticationService.login(email, password);
        SessionManager.getInstance().setCurrentUser(user);
        return user;
    }

    public void logout() {
        SessionManager.getInstance().clearSession();
    }

    public User registerApplicant(Applicant applicant) throws ValidationException, DuplicateUserException {
        User user = authenticationService.registerApplicant(applicant);
        SessionManager.getInstance().setCurrentUser(user);
        return user;
    }

    public User registerHR(HR hr) throws ValidationException, DuplicateUserException {
        User user = authenticationService.registerHR(hr);
        SessionManager.getInstance().setCurrentUser(user);
        return user;
    }

    // ---- Applicant ----
    public Applicant getApplicantProfile(int userId) {
        return applicantService.getProfile(userId);
    }

    public boolean saveApplicantProfile(Applicant applicant) throws ValidationException {
        return applicantService.saveProfile(applicant);
    }

    public boolean applyForJob(int jobId, int applicantId, String coverLetter)
            throws DuplicateApplicationException, ValidationException {
        return applicantService.submitApplication(jobId, applicantId, coverLetter);
    }

    public List<Application> getMyApplications(int applicantId) {
        return applicantService.getApplicationsByApplicant(applicantId);
    }

    public boolean submitCredential(int applicationId, String itemName, String details) throws ValidationException {
        return verificationService.submitCredential(applicationId, itemName, details);
    }

    // ---- Jobs ----
    public List<Job> getJobs() {
        return jobService.getJobs();
    }

    public List<Job> searchJobs(String keyword) {
        return jobService.searchJobs(keyword);
    }

    public Job getJobById(int jobId) {
        return jobService.getJobById(jobId);
    }

    public List<Job> getJobsByHr(int hrUserId) {
        return jobService.getJobsByHr(hrUserId);
    }

    public boolean createJob(Job job) throws ValidationException {
        return jobService.createJob(job);
    }

    public boolean updateJob(Job job) throws ValidationException {
        return jobService.updateJob(job);
    }

    public boolean closeJob(int jobId) {
        return jobService.closeJob(jobId);
    }

    public boolean closeJob(int jobId, int hrUserId) throws ValidationException {
        return jobService.closeJob(jobId, hrUserId);
    }

    public boolean deleteJob(int jobId) {
        return jobService.deleteJob(jobId);
    }

    public boolean deleteJob(int jobId, int hrUserId) throws ValidationException {
        return jobService.deleteJob(jobId, hrUserId);
    }

    // ---- HR ----
    public HR getHrProfile(int userId) {
        return hrService.getProfile(userId);
    }

    public boolean saveHrProfile(HR hr) throws ValidationException {
        return hrService.saveProfile(hr);
    }

    public List<Application> getApplicationsForHr(int hrUserId) {
        return applicationService.getApplicationsForHr(hrUserId);
    }

    public List<Application> getApplicationsByJob(int jobId) {
        return applicationService.getApplicationsByJob(jobId);
    }

    public List<Verification> getVerifications(int applicationId) {
        return verificationService.getVerificationsForApplication(applicationId);
    }

    public boolean reviewVerification(int verificationId, String status, String remarks, int hrUserId)
            throws ValidationException, InvalidOperationException {
        return verificationService.reviewItem(verificationId, status, remarks, hrUserId);
    }

    public boolean decideApplication(int applicationId, String decision, String remark)
            throws InvalidOperationException, ValidationException {
        return applicationService.decideApplication(applicationId, decision, remark);
    }

    // Backwards-compatible helper used by earlier scaffold code.
    public boolean submitApplication(Application application)
            throws DuplicateApplicationException, ValidationException {
        return applicantService.submitApplication(application);
    }
}

