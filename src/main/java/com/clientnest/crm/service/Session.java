package com.clientnest.crm.service;

import com.clientnest.crm.model.Role;
import com.clientnest.crm.model.UserAccount;

/** The logged-in user. Every service call receives the session and checks the role. */
public class Session {
    private final UserAccount account;
    private boolean locked;

    public Session(UserAccount account) { this.account = account; }

    public UserAccount getAccount() { return account; }
    public String getUsername() { return account.getUsername(); }
    public Role getRole() { return account.getRole(); }
    public boolean isLocked() { return locked; }
    void setLocked(boolean locked) { this.locked = locked; }

    /** Permission boundary: allows the call only for the given roles and only while unlocked. */
    public void require(Role... roles) {
        if (locked) throw new AccessDeniedException("The system is locked. Unlock it first.");
        for (Role r : roles) if (r == account.getRole()) return;
        throw new AccessDeniedException("This function is not available for role " + account.getRole() + ".");
    }

    public int employeeId() {
        require(Role.EMPLOYEE);
        return account.getEmployeeId();
    }

    public int customerId() {
        require(Role.CUSTOMER);
        return account.getCustomerId();
    }
}
