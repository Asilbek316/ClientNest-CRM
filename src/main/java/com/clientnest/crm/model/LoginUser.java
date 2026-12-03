package com.clientnest.crm.model;

/** The person who logged in: role, ID (employee or customer ID; 0 for the administrator) and name. */
public class LoginUser {
    private final Role role;
    private final int id;
    private final String name;

    public LoginUser(Role role, int id, String name) {
        this.role = role;
        this.id = id;
        this.name = name;
    }

    public Role getRole() { return role; }
    public int getId() { return id; }
    public String getName() { return name; }
}
