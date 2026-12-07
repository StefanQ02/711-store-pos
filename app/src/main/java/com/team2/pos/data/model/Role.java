package com.team2.pos.data.model;

/** Allowed values for User.role. Stored as plain text in the database. */
public final class Role {
    public static final String CASHIER = "CASHIER";
    public static final String ADMIN = "ADMIN"; // Store Manager / Admin

    private Role() {}
}
