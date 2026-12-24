package com.jobverify.model;

public class Verification {
    private int verificationId;
    private int applicationId;
    private String itemName;
    private String status = "PENDING";
    private String remarks;
    private int verifiedByUserId;

    public Verification() {
    }

    public Verification(int verificationId, int applicationId, String itemName,
                        String status, String remarks, int verifiedByUserId) {
        this.verificationId = verificationId;
        this.applicationId = applicationId;
        this.itemName = itemName;
        this.status = status;
        this.remarks = remarks;
        this.verifiedByUserId = verifiedByUserId;
    }

    public int getVerificationId() {
        return verificationId;
    }

    public void setVerificationId(int verificationId) {
        this.verificationId = verificationId;
    }

    public int getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(int applicationId) {
        this.applicationId = applicationId;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public int getVerifiedByUserId() {
        return verifiedByUserId;
    }

    public void setVerifiedByUserId(int verifiedByUserId) {
        this.verifiedByUserId = verifiedByUserId;
    }
}
