package com.jobverify.model;

public class Applicant extends User implements Verifiable {
    private String education;
    private String experience;
    private String skills;
    private String resumePath;
    private String preferredLocation;
    private String verificationStatus = "PENDING";

    public Applicant() {
        super();
    }

    public Applicant(int userId, String name, String email, String phone, String password,
                    String education, String experience, String skills, String resumePath,
                    String preferredLocation) {
        super(userId, name, email, phone, password);
        this.education = education;
        this.experience = experience;
        this.skills = skills;
        this.resumePath = resumePath;
        this.preferredLocation = preferredLocation;
    }

    public String getEducation() {
        return education;
    }

    public void setEducation(String education) {
        this.education = education;
    }

    public String getExperience() {
        return experience;
    }

    public void setExperience(String experience) {
        this.experience = experience;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public String getResumePath() {
        return resumePath;
    }

    public void setResumePath(String resumePath) {
        this.resumePath = resumePath;
    }

    public String getPreferredLocation() {
        return preferredLocation;
    }

    public void setPreferredLocation(String preferredLocation) {
        this.preferredLocation = preferredLocation;
    }

    @Override
    public String getUserType() {
        return ROLE_APPLICANT;
    }

    @Override
    public String getVerificationStatus() {
        return verificationStatus;
    }

    @Override
    public void setVerificationStatus(String status) {
        this.verificationStatus = status;
    }

    @Override
    public boolean isVerified() {
        return "VERIFIED".equalsIgnoreCase(verificationStatus);
    }

    @Override
    public String toString() {
        return super.toString() + " - " + preferredLocation;
    }
}
