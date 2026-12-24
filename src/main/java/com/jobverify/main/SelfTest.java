package com.jobverify.main;

import com.jobverify.model.Applicant;
import com.jobverify.model.HR;
import com.jobverify.model.User;
import com.jobverify.model.Verification;
import com.jobverify.service.VerificationService;
import com.jobverify.util.SessionManager;
import com.jobverify.util.ValidationUtil;

/**
 * Offline self-test: exercises pure OOP/validation logic without MySQL.
 * Run: mvn compile exec:java -Dexec.mainClass=com.jobverify.main.SelfTest
 */
public class SelfTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        check("email valid", ValidationUtil.isValidEmail("a@b.com"));
        check("email invalid", !ValidationUtil.isValidEmail("bad"));
        check("phone valid", ValidationUtil.isValidPhone("9876543210"));
        check("phone invalid", !ValidationUtil.isValidPhone("123"));
        check("password valid", ValidationUtil.isValidPassword("pass123"));
        check("password short", !ValidationUtil.isValidPassword("123"));

        // Inheritance + polymorphism: Applicant and HR are both Users.
        User applicant = new Applicant(1, "Asha", "a@x.com", "9999999999", "pass123",
                "BCA", "1yr", "Java", "N/A", "Kochi");
        User hr = new HR(2, "HR", "hr@x.com", "8888888888", "admin123", "Acme", "Hiring");
        check("applicant type", User.ROLE_APPLICANT.equals(applicant.getUserType()));
        check("hr type", User.ROLE_HR.equals(hr.getUserType()));
        check("authenticate ok", applicant.authenticate("pass123"));
        check("authenticate fail", !applicant.authenticate("wrong"));

        // Interface: Applicant implements Verifiable.
        Applicant a = (Applicant) applicant;
        check("verifiable pending", !a.isVerified());
        a.setVerificationStatus("VERIFIED");
        check("verifiable verified", a.isVerified());

        // Method overriding: toString differs per subclass.
        check("toString override", applicant.toString().contains("APPLICANT") && hr.toString().contains("Acme"));

        // Singleton: SessionManager returns same instance.
        check("singleton", SessionManager.getInstance() == SessionManager.getInstance());

        // Default verification items constant exists.
        check("default items", VerificationService.DEFAULT_ITEMS.size() == 3);

        // Verification model defaults.
        Verification v = new Verification();
        check("verification default", "PENDING".equals(v.getStatus()));

        // Custom exceptions carry messages.
        try {
            throw new com.jobverify.exception.DuplicateApplicationException("dup");
        } catch (com.jobverify.exception.DuplicateApplicationException e) {
            check("custom exception", "dup".equals(e.getMessage()));
        }

        System.out.println("SelfTest: " + passed + " passed, " + failed + " failed.");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS: " + name);
        } else {
            failed++;
            System.out.println("FAIL: " + name);
        }
    }
}
