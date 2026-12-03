package com.clientnest.crm.service;

import com.clientnest.crm.dao.CustomerDao;
import com.clientnest.crm.dao.EmployeeDao;
import com.clientnest.crm.model.Customer;
import com.clientnest.crm.model.Employee;
import com.clientnest.crm.model.LoginUser;
import com.clientnest.crm.model.Role;
import com.clientnest.crm.util.PasswordHasher;

/**
 * Login, lock / unlock and password change.
 * Employees and customers log in with their ID and the password whose hash is stored in their own record
 * (passwordHash); the administrator's login is kept in db.properties.
 */
public class AuthService {
    private static final String WRONG = "Wrong ID or password.";

    private final EmployeeDao employeeDao;
    private final CustomerDao customerDao;
    private final String adminUsername;
    private final String adminPasswordHash;

    public AuthService(EmployeeDao employeeDao, CustomerDao customerDao, String adminUsername, String adminPasswordHash) {
        this.employeeDao = employeeDao;
        this.customerDao = customerDao;
        this.adminUsername = adminUsername;
        this.adminPasswordHash = adminPasswordHash;
    }

    /** login: administrator by username, employee and customer by their numeric ID. */
    public Session login(Role role, String loginId, String password) {
        if (role == null || loginId == null || loginId.trim().isEmpty() || password == null || password.isEmpty())
            throw new ValidationException("Enter ID and password.");
        String id = loginId.trim();
        switch (role) {
            case ADMIN:
                if (!id.equals(adminUsername) || !PasswordHasher.verify(password, adminPasswordHash)) throw new ValidationException(WRONG);
                return new Session(new LoginUser(Role.ADMIN, 0, adminUsername));
            case EMPLOYEE: {
                Employee e = employeeDao.findById(parseId(id));
                if (e == null || !PasswordHasher.verify(password, e.getPasswordHash())) throw new ValidationException(WRONG);
                return new Session(new LoginUser(Role.EMPLOYEE, e.getEmployeeId(), e.getName()));
            }
            default: {
                Customer c = customerDao.findById(parseId(id));
                if (c == null || !PasswordHasher.verify(password, c.getPasswordHash())) throw new ValidationException(WRONG);
                return new Session(new LoginUser(Role.CUSTOMER, c.getCustomerId(), c.getName()));
            }
        }
    }

    private static int parseId(String id) {
        try {
            return Integer.parseInt(id);
        } catch (NumberFormatException e) {
            throw new ValidationException(WRONG);
        }
    }

    /** Administrator: lock the screen. */
    public void lock(Session session) {
        session.require(Role.ADMIN);
        session.setLocked(true);
    }

    /** Unlocks with the administrator's password; returns false if the password is wrong. */
    public boolean unlock(Session session, String password) {
        if (session.getRole() == Role.ADMIN && PasswordHasher.verify(password, adminPasswordHash)) {
            session.setLocked(false);
            return true;
        }
        return false;
    }

    /** Customer: change own password. */
    public void changePassword(Session session, String oldPassword, String newPassword, String confirm) {
        int id = session.customerId();
        Customer me = customerDao.findById(id);
        if (me == null || !PasswordHasher.verify(oldPassword, me.getPasswordHash()))
            throw new ValidationException("Current password is wrong.");
        Validator.password(newPassword);
        if (!newPassword.equals(confirm)) throw new ValidationException("The two new passwords do not match.");
        if (newPassword.equals(oldPassword)) throw new ValidationException("New password must differ from the current one.");
        customerDao.updatePassword(id, PasswordHasher.hash(newPassword));
    }
}
