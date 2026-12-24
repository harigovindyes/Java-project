package com.jobverify.service;

import com.jobverify.dao.ApplicantDAO;
import com.jobverify.dao.ApplicationDAO;
import com.jobverify.dao.UserDAO;
import com.jobverify.exception.DuplicateApplicationException;
import com.jobverify.exception.ValidationException;
import com.jobverify.model.Applicant;
import com.jobverify.model.Application;
import com.jobverify.util.ValidationUtil;

import java.util.List;

/**
 * Applicant profile + "apply for job" use cases.
 * Demonstrates method overloading (saveProfile x2, submitApplication x2).
 */
public class ApplicantService {
    private final ApplicantDAO applicantDAO;
    private final UserDAO userDAO;
    private final ApplicationDAO applicationDAO;
    private final ApplicationService applicationService;
    private final VerificationService verificationService;

    public ApplicantService() {
        this.applicantDAO = new ApplicantDAO();
        this.userDAO = new UserDAO();
        this.applicationDAO = new ApplicationDAO();
        this.applicationService = new ApplicationService();
        this.verificationService = new VerificationService();
    }

    // Overload 1: save a full Applicant object.
    public boolean saveProfile(Applicant applicant) throws ValidationException {
        applicant.validateProfile();
        if (!userDAO.updateUser(applicant)) {
            return false;
        }
        return applicantDAO.saveProfile(applicant);
    }

    // Overload 2: save from individual fields (viva overloading example).
    public boolean saveProfile(int userId, String name, String phone,
                               String education, String experience, String skills,
                               String preferredLocation) throws ValidationException {
        ValidationUtil.validateRequired(name, "Name");
        if (!ValidationUtil.isValidPhone(phone)) {
            throw new ValidationException("Please enter a valid phone number.");
        }
        Applicant existing = applicantDAO.findByUserId(userId);
        if (existing == null) {
            throw new ValidationException("Applicant profile not found.");
        }
        existing.setName(name.trim());
        existing.setPhone(phone.trim());
        existing.setEducation(education);
        existing.setExperience(experience);
        existing.setSkills(skills);
        existing.setPreferredLocation(preferredLocation);
        return saveProfile(existing);
    }

    public Applicant getProfile(int userId) {
        return applicantDAO.findByUserId(userId);
    }

    // Apply + seed default verification items in one step.
    public boolean submitApplication(int jobId, int applicantId, String coverLetter)
            throws DuplicateApplicationException, ValidationException {
        boolean ok = applicationService.submitApplication(jobId, applicantId, coverLetter);
        if (ok) {
            // Find the new application id so we can seed verification rows.
            List<Application> mine = applicationDAO.findByApplicantId(applicantId);
            for (Application a : mine) {
                if (a.getJobId() == jobId) {
                    verificationService.seedDefaultItems(a.getApplicationId());
                    break;
                }
            }
        }
        return ok;
    }

    // Overload: apply with an Application object.
    public boolean submitApplication(Application application)
            throws DuplicateApplicationException, ValidationException {
        return submitApplication(application.getJobId(), application.getApplicantId(), application.getCoverLetter());
    }

    public List<Application> getApplicationsByApplicant(int applicantId) {
        return applicationDAO.findByApplicantId(applicantId);
    }
}

