package com.jobverify.util;

import com.jobverify.exception.ValidationException;

public final class ValidationUtil {
    private ValidationUtil() {
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static void validateRequired(String value, String fieldName) throws ValidationException {
        if (isBlank(value)) {
            throw new ValidationException(fieldName + " is required.");
        }
    }

    public static boolean isValidEmail(String email) {
        return isValidEmail(email, false);
    }

    public static boolean isValidEmail(String email, boolean strict) {
        if (isBlank(email)) {
            return false;
        }
        String lower = email.trim();
        int at = lower.indexOf('@');
        int dot = lower.lastIndexOf('.');
        if (strict) {
            return at > 0 && dot > at + 1 && dot < lower.length() - 1;
        }
        return at > 0 && dot > at;
    }

    public static boolean isValidPhone(String phone) {
        if (isBlank(phone)) {
            return false;
        }
        String digits = phone.replaceAll("\\D", "");
        return digits.length() >= 10 && digits.length() <= 15;
    }

    public static boolean isValidPassword(String password) {
        return !isBlank(password) && password.length() >= 6;
    }

    public static String sanitize(String value) {
        return value == null ? "" : value.trim();
    }
}
