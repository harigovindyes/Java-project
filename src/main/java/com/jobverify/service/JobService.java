package com.jobverify.service;

import com.jobverify.dao.JobDAO;
import com.jobverify.exception.ValidationException;
import com.jobverify.model.Job;
import com.jobverify.util.ValidationUtil;

import java.util.List;

/** Business rules for job postings (validation lives here, SQL stays in DAO). */
public class JobService {
    private final JobDAO jobDAO;

    public JobService() {
        this.jobDAO = new JobDAO();
    }

    public boolean createJob(Job job) throws ValidationException {
        validateJob(job);
        job.setActive(true);
        return jobDAO.insertJob(job);
    }

    // Overloaded: create with individual fields (method-overloading viva point).
    public boolean createJob(String title, String companyName, String location,
                             String description, String requirements, int postedByUserId) throws ValidationException {
        Job job = new Job(0, title, companyName, location, description, requirements, postedByUserId);
        return createJob(job);
    }

    public boolean updateJob(Job job) throws ValidationException {
        validateJob(job);
        if (job.getJobId() <= 0) {
            throw new ValidationException("Invalid job selected.");
        }
        return jobDAO.updateJob(job);
    }

    public List<Job> getJobs() {
        return jobDAO.findAllJobs();
    }

    // Overloaded search: blank keyword returns everything.
    public List<Job> searchJobs(String keyword) {
        if (ValidationUtil.isBlank(keyword)) {
            return getJobs();
        }
        return jobDAO.searchJobs(keyword.trim());
    }

    public Job getJobById(int jobId) {
        return jobDAO.findById(jobId);
    }

    public List<Job> getJobsByHr(int hrUserId) {
        return jobDAO.findByPostedBy(hrUserId);
    }

    public boolean closeJob(int jobId) {
        return jobDAO.closeById(jobId);
    }

    // Ownership-checked close: HR can only close their own posting.
    public boolean closeJob(int jobId, int hrUserId) throws ValidationException {
        Job existing = jobDAO.findById(jobId);
        if (existing == null) {
            throw new ValidationException("Job not found. It may already have been deleted.");
        }
        if (existing.getPostedByUserId() != hrUserId) {
            throw new ValidationException("You can only close jobs posted by you.");
        }
        return jobDAO.closeById(jobId);
    }

    // Permanent delete: removes the job row for good (applications +
    // verifications cascade-delete via FKs). Prefer closeJob when you just
    // want to hide a posting from applicants.
    public boolean deleteJob(int jobId) {
        return jobDAO.hardDeleteById(jobId);
    }

    // Ownership-checked permanent delete.
    public boolean deleteJob(int jobId, int hrUserId) throws ValidationException {
        Job existing = jobDAO.findById(jobId);
        if (existing == null) {
            throw new ValidationException("Job not found. It may already have been deleted.");
        }
        if (existing.getPostedByUserId() != hrUserId) {
            throw new ValidationException("You can only delete jobs posted by you.");
        }
        return jobDAO.hardDeleteById(jobId);
    }

    private void validateJob(Job job) throws ValidationException {
        ValidationUtil.validateRequired(job.getTitle(), "Job title");
        ValidationUtil.validateRequired(job.getCompanyName(), "Company name");
        ValidationUtil.validateRequired(job.getDescription(), "Job description");
        if (job.getPostedByUserId() <= 0) {
            throw new ValidationException("Posting HR user is missing. Please log in again.");
        }
    }
}

