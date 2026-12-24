package com.jobverify.service;

import com.jobverify.dao.ApplicationDAO;
import com.jobverify.exception.DuplicateApplicationException;
import com.jobverify.exception.InvalidOperationException;
import com.jobverify.exception.ValidationException;
import com.jobverify.model.Application;
import com.jobverify.util.ValidationUtil;

import java.util.List;

/**
 * Application workflow rules:
 * apply (with duplicate check) -> HR approve / reject with remarks.
 */
public class ApplicationService {
    private final ApplicationDAO applicationDAO;

    public ApplicationService() {
        this.applicationDAO = new ApplicationDAO();
    }

    // Applicant applies: rejects duplicates, validates job id.
    public boolean submitApplication(Application application) throws DuplicateApplicationException, ValidationException {
        if (application.getJobId() <= 0) {
            throw new ValidationException("Please select a valid job to apply for.");
        }
        if (application.getApplicantId() <= 0) {
            throw new ValidationException("Applicant session is missing. Please log in again.");
        }
        if (applicationDAO.existsApplication(application.getJobId(), application.getApplicantId())) {
            throw new DuplicateApplicationException("You have already applied for this job.");
        }
        application.setStatus("PENDING");
        return applicationDAO.submitApplication(application);
    }

    // Overloaded: apply with raw ids + cover letter.
    public boolean submitApplication(int jobId, int applicantId, String coverLetter)
            throws DuplicateApplicationException, ValidationException {
        Application application = new Application();
        application.setJobId(jobId);
        application.setApplicantId(applicantId);
        application.setCoverLetter(coverLetter);
        return submitApplication(application);
    }

    public List<Application> getApplicationsByApplicant(int applicantId) {
        return applicationDAO.findByApplicantId(applicantId);
    }

    public List<Application> getApplicationsByJob(int jobId) {
        return applicationDAO.findByJobId(jobId);
    }

    public List<Application> getApplicationsForHr(int hrUserId) {
        return applicationDAO.findByHrUserId(hrUserId);
    }

    // HR decision: only PENDING / UNDER_REVIEW applications can be decided.
    public boolean decideApplication(int applicationId, String decision, String remark)
            throws InvalidOperationException, ValidationException {
        ValidationUtil.validateRequired(decision, "Decision");
        String d = decision.trim().toUpperCase();
        if (!d.equals("APPROVED") && !d.equals("REJECTED")) {
            throw new ValidationException("Decision must be APPROVED or REJECTED.");
        }
        Application existing = applicationDAO.findById(applicationId);
        if (existing == null) {
            throw new InvalidOperationException("Application not found.");
        }
        if ("APPROVED".equalsIgnoreCase(existing.getStatus()) || "REJECTED".equalsIgnoreCase(existing.getStatus())) {
            throw new InvalidOperationException("This application has already been decided.");
        }
        return applicationDAO.updateStatus(applicationId, d, remark);
    }

    public boolean updateApplicationStatus(int applicationId, String status, String remark) {
        return applicationDAO.updateStatus(applicationId, status, remark);
    }

    public boolean hasApplied(int jobId, int applicantId) {
        return applicationDAO.existsApplication(jobId, applicantId);
    }
}

