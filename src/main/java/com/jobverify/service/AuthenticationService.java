package com.jobverify.service;

import com.jobverify.dao.ApplicantDAO;
import com.jobverify.dao.HRDAO;
import com.jobverify.dao.UserDAO;
import com.jobverify.exception.AuthenticationException;
import com.jobverify.exception.DuplicateUserException;
import com.jobverify.exception.ValidationException;
import com.jobverify.model.Applicant;
import com.jobverify.model.HR;
import com.jobverify.model.User;
import com.jobverify.util.ValidationUtil;

/**
 * Registration + login rules. Also persists the role extension rows
 * (applicants / hr_profiles) so dashboards always have profile data.
 */
public class AuthenticationService {
    private final UserDAO userDAO;
    private final ApplicantDAO applicantDAO;
    private final HRDAO hrDAO;

    public AuthenticationService() {
        this.userDAO = new UserDAO();
        this.applicantDAO = new ApplicantDAO();
        this.hrDAO = new HRDAO();
    }

    // Register applicant: validate -> duplicate check -> users row -> applicants row.
    public User registerApplicant(Applicant applicant) throws ValidationException, DuplicateUserException {
        applicant.validateProfile();
        if (userDAO.findByEmail(applicant.getEmail()) != null) {
            throw new DuplicateUserException("An account with this email already exists.");
        }
        if (!userDAO.insertUser(applicant)) {
            throw new ValidationException("Applicant registration failed. Please try again.");
        }
        if (!applicantDAO.saveProfile(applicant)) {
            throw new ValidationException("Account created but applicant profile could not be saved.");
        }
        return applicant;
    }

    // Register HR: same flow + company name required + hr_profiles row.
    public User registerHR(HR hr) throws ValidationException, DuplicateUserException {
        hr.validateProfile();
        ValidationUtil.validateRequired(hr.getCompanyName(), "Company name");
        if (userDAO.findByEmail(hr.getEmail()) != null) {
            throw new DuplicateUserException("An account with this email already exists.");
        }
        if (!userDAO.insertUser(hr)) {
            throw new ValidationException("HR registration failed. Please try again.");
        }
        if (!hrDAO.saveProfile(hr)) {
            throw new ValidationException("Account created but HR profile could not be saved.");
        }
        return hr;
    }

    // Login: validate input -> find by email -> check password -> load full profile.
    public User login(String email, String password) throws AuthenticationException, ValidationException {
        if (ValidationUtil.isBlank(email) || ValidationUtil.isBlank(password)) {
            throw new ValidationException("Email and password are required.");
        }
        User user = userDAO.findByEmail(email.trim());
        if (user == null || !user.authenticate(password)) {
            throw new AuthenticationException("Invalid email or password.");
        }
        // Return the full profile so dashboards show company/education etc.
        if (user instanceof Applicant) {
            Applicant full = applicantDAO.findByUserId(user.getUserId());
            return full == null ? user : full;
        }
        if (user instanceof HR) {
            HR full = hrDAO.findByUserId(user.getUserId());
            if (full != null) {
                return full;
            }
        }
        return user;
    }
}

