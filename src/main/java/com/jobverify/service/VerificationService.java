package com.jobverify.service;

import com.jobverify.dao.VerificationDAO;
import com.jobverify.exception.InvalidOperationException;
import com.jobverify.exception.ValidationException;
import com.jobverify.model.Verification;
import com.jobverify.util.ValidationUtil;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Credential verification rules: applicant submits items,
 * HR marks each PENDING / VERIFIED / FLAGGED / REJECTED.
 */
public class VerificationService {
    // Default credential items every application starts with.
    public static final List<String> DEFAULT_ITEMS =
            Arrays.asList("Education", "Experience", "Resume");

    private static final Set<String> ALLOWED = new HashSet<>(
            Arrays.asList("PENDING", "VERIFIED", "FLAGGED", "REJECTED"));

    private final VerificationDAO verificationDAO;

    public VerificationService() {
        this.verificationDAO = new VerificationDAO();
    }

    // Applicant submits one credential item (creates or re-opens as PENDING).
    public boolean submitCredential(int applicationId, String itemName, String details) throws ValidationException {
        ValidationUtil.validateRequired(itemName, "Credential type");
        ValidationUtil.validateRequired(details, "Credential details");
        if (applicationId <= 0) {
            throw new ValidationException("Invalid application selected.");
        }
        return verificationDAO.upsertApplicantItem(applicationId, itemName.trim(), details.trim());
    }

    // Seed the default three items for a fresh application (called after apply).
    public void seedDefaultItems(int applicationId) {
        List<Verification> existing = verificationDAO.findByApplicationId(applicationId);
        if (!existing.isEmpty()) {
            return;
        }
        for (String item : DEFAULT_ITEMS) {
            Verification v = new Verification();
            v.setApplicationId(applicationId);
            v.setItemName(item);
            v.setStatus("PENDING");
            v.setRemarks("Awaiting applicant submission");
            verificationDAO.insertVerification(v);
        }
    }

    // HR review of a single item.
    public boolean reviewItem(int verificationId, String status, String remarks, int hrUserId)
            throws ValidationException, InvalidOperationException {
        ValidationUtil.validateRequired(status, "Verification status");
        String s = status.trim().toUpperCase();
        if (!ALLOWED.contains(s)) {
            throw new ValidationException("Status must be PENDING, VERIFIED, FLAGGED or REJECTED.");
        }
        if (hrUserId <= 0) {
            throw new InvalidOperationException("HR session is missing. Please log in again.");
        }
        return verificationDAO.updateStatus(verificationId, s, remarks, hrUserId);
    }

    public boolean addVerification(Verification verification) {
        return verificationDAO.insertVerification(verification);
    }

    public List<Verification> getVerificationsForApplication(int applicationId) {
        return verificationDAO.findByApplicationId(applicationId);
    }
}

