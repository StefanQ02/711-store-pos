package com.team2.pos.data.model;

/** Table: users */
public class User {
    public long userId;
    public String fullName;
    public String username;
    public String passwordHash; // never show this in the UI
    public String role;         // see Role
    public boolean isActive = true;

    public boolean isAdmin() {
        return Role.ADMIN.equals(role);
    }

    /** Copy used by the UI so it can edit without changing the list on screen before saving. */
    public User copy() {
        User u = new User();
        u.userId = userId;
        u.fullName = fullName;
        u.username = username;
        u.passwordHash = passwordHash;
        u.role = role;
        u.isActive = isActive;
        return u;
    }
}
