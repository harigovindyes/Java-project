package com.jobverify.service;

import com.jobverify.dao.HRDAO;
import com.jobverify.dao.UserDAO;
import com.jobverify.exception.ValidationException;
import com.jobverify.model.HR;
import com.jobverify.util.ValidationUtil;

/** HR company-profile use cases. */
public class HrService {
    private final HRDAO hrDAO;
    private final UserDAO userDAO;

    public HrService() {
        this.hrDAO = new HRDAO();
        this.userDAO = new UserDAO();
    }

    public HR getProfile(int userId) {
        return hrDAO.findByUserId(userId);
    }

    public boolean saveProfile(HR hr) throws ValidationException {
        hr.validateProfile();
        ValidationUtil.validateRequired(hr.getCompanyName(), "Company name");
        if (!userDAO.updateUser(hr)) {
            return false;
        }
        return hrDAO.saveProfile(hr);
    }
}
