package com.clientnest.crm.service;

import com.clientnest.crm.model.LoginUser;
import com.clientnest.crm.model.Role;

/** The logged-in user. Every service call receives the session and checks the role. */
public class Session {
    private final LoginUser user;
    private boolean locked;

    public Session(LoginUser user) { this.user = user; }

    public LoginUser getUser() { return user; }
    public Role getRole() { return user.getRole(); }
    public String getName() { return user.getName(); }
    public boolean isLocked() { return locked; }
    void setLocked(boolean locked) { this.locked = locked; }

    /** Permission boundary: allows the call only for the given roles and only while unlocked. */
    public void require(Role... roles) {
        if (locked) throw new AccessDeniedException("The system is locked. Unlock it first.");
        for (Role r : roles) if (r == user.getRole()) return;
        throw new AccessDeniedException("This function is not available for role " + user.getRole() + ".");
    }

    public int employeeId() {
        require(Role.EMPLOYEE);
        return user.getId();
    }

    public int customerId() {
        require(Role.CUSTOMER);
        return user.getId();
    }
}
