package com.clientnest.crm.service;

import com.clientnest.crm.dao.AccountDao;
import com.clientnest.crm.model.Role;
import com.clientnest.crm.model.UserAccount;
import com.clientnest.crm.util.PasswordHasher;

/** Login, lock / unlock and password change. */
public class AuthService {
    private final AccountDao accountDao;

    public AuthService(AccountDao accountDao) { this.accountDao = accountDao; }

    public Session login(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty())
            throw new ValidationException("Enter username and password.");
        UserAccount account = accountDao.findByUsername(username.trim());
        // same message for unknown user and wrong password
        if (account == null || !PasswordHasher.verify(password, account.getPasswordHash()))
            throw new ValidationException("Wrong username or password.");
        return new Session(account);
    }

    /** Administrator: lock the screen. */
    public void lock(Session session) {
        session.require(Role.ADMIN);
        session.setLocked(true);
    }

    /** Unlocks with the same administrator's password; returns false if the password is wrong. */
    public boolean unlock(Session session, String password) {
        UserAccount fresh = accountDao.findByUsername(session.getUsername());
        if (fresh != null && PasswordHasher.verify(password, fresh.getPasswordHash())) {
            session.setLocked(false);
            return true;
        }
        return false;
    }

    /** Customer: change own password. */
    public void changePassword(Session session, String oldPassword, String newPassword, String confirm) {
        session.require(Role.CUSTOMER);
        UserAccount fresh = accountDao.findByUsername(session.getUsername());
        if (fresh == null || !PasswordHasher.verify(oldPassword, fresh.getPasswordHash()))
            throw new ValidationException("Current password is wrong.");
        Validator.password(newPassword);
        if (!newPassword.equals(confirm)) throw new ValidationException("The two new passwords do not match.");
        if (newPassword.equals(oldPassword)) throw new ValidationException("New password must differ from the current one.");
        String hash = PasswordHasher.hash(newPassword);
        accountDao.updatePassword(fresh.getUsername(), hash);
        session.getAccount().setPasswordHash(hash);
    }
}
