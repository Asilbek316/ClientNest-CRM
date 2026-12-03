package com.clientnest.crm.dao;

import com.clientnest.crm.model.UserAccount;

public interface AccountDao {
    UserAccount findByUsername(String username);
    boolean updatePassword(String username, String passwordHash);
}
