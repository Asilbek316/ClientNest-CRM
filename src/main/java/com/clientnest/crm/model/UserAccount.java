package com.clientnest.crm.model;

/** A login account. Exactly one of employeeId / customerId is set for EMPLOYEE / CUSTOMER roles. */
public class UserAccount {
    private String username;
    private String passwordHash;
    private Role role;
    private Integer employeeId;
    private Integer customerId;

    public UserAccount() { }

    public UserAccount(String username, String passwordHash, Role role, Integer employeeId, Integer customerId) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.employeeId = employeeId;
        this.customerId = customerId;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public Integer getEmployeeId() { return employeeId; }
    public void setEmployeeId(Integer employeeId) { this.employeeId = employeeId; }
    public Integer getCustomerId() { return customerId; }
    public void setCustomerId(Integer customerId) { this.customerId = customerId; }
}
