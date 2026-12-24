package com.jobverify.model;

public class Application {
    private int applicationId;
    private int jobId;
    private int applicantId;
    private String coverLetter;
    private String status = "PENDING";
    private String submittedAt;
    private String decisionRemark;

    public Application() {
    }

    public Application(int applicationId, int jobId, int applicantId, String coverLetter,
                      String status, String submittedAt, String decisionRemark) {
        this.applicationId = applicationId;
        this.jobId = jobId;
        this.applicantId = applicantId;
        this.coverLetter = coverLetter;
        this.status = status;
        this.submittedAt = submittedAt;
        this.decisionRemark = decisionRemark;
    }

    public int getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(int applicationId) {
        this.applicationId = applicationId;
    }

    public int getJobId() {
        return jobId;
    }

    public void setJobId(int jobId) {
        this.jobId = jobId;
    }

    public int getApplicantId() {
        return applicantId;
    }

    public void setApplicantId(int applicantId) {
        this.applicantId = applicantId;
    }

    public String getCoverLetter() {
        return coverLetter;
    }

    public void setCoverLetter(String coverLetter) {
        this.coverLetter = coverLetter;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(String submittedAt) {
        this.submittedAt = submittedAt;
    }

    public String getDecisionRemark() {
        return decisionRemark;
    }

    public void setDecisionRemark(String decisionRemark) {
        this.decisionRemark = decisionRemark;
    }
}
