package com.jobverify.model;

public class HR extends User {
    private String companyName;
    private String department;

    public HR() {
        super();
    }

    public HR(int userId, String name, String email, String phone, String password,
              String companyName, String department) {
        super(userId, name, email, phone, password);
        this.companyName = companyName;
        this.department = department;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    @Override
    public String getUserType() {
        return ROLE_HR;
    }

    @Override
    public String toString() {
        return super.toString() + " - " + companyName;
    }
}
