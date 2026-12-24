package com.jobverify.model;

public interface Verifiable {
    String getVerificationStatus();
    void setVerificationStatus(String status);
    boolean isVerified();
}
