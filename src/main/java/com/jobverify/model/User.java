package com.jobverify.model;

import com.jobverify.exception.ValidationException;
import com.jobverify.util.ValidationUtil;

public abstract class User {
    public static final String ROLE_APPLICANT = "APPLICANT";
    public static final String ROLE_HR = "HR";

    private int userId;
    private String name;
    private String email;
    private String phone;
    private String password;

    public User() {
        this(0, "", "", "", "");
    }

    public User(int userId, String name, String email, String phone, String password) {
        this.userId = userId;
        setName(name);
        setEmail(email);
        setPhone(phone);
        setPassword(password);
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = ValidationUtil.sanitize(name);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = ValidationUtil.sanitize(email);
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = ValidationUtil.sanitize(phone);
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password == null ? "" : password;
    }

    public final String getDisplayName() {
        return this.name;
    }

    public boolean authenticate(String inputPassword) {
        return this.password != null && this.password.equals(inputPassword);
    }

    public abstract String getUserType();

    public void validateProfile() throws ValidationException {
        ValidationUtil.validateRequired(this.name, "Name");
        ValidationUtil.validateRequired(this.email, "Email");
        if (!ValidationUtil.isValidEmail(this.email)) {
            throw new ValidationException("Please enter a valid email address.");
        }
        ValidationUtil.validateRequired(this.phone, "Phone");
        if (!ValidationUtil.isValidPhone(this.phone)) {
            throw new ValidationException("Please enter a valid phone number.");
        }
        ValidationUtil.validateRequired(this.password, "Password");
        if (!ValidationUtil.isValidPassword(this.password)) {
            throw new ValidationException("Password must be at least 6 characters long.");
        }
    }

    @Override
    public String toString() {
        return this.name + " [" + this.getUserType() + "]";
    }
}
