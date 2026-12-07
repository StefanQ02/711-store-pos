package com.team2.pos.data.repository;

import com.team2.pos.data.model.User;

import java.util.List;

/**
 * Proposal 6.1 - Authentication and User Management.
 * USED BY: Login screen, MainActivity (role check), Users screen, and CartViewModel (who is the cashier).
 */
public interface AuthRepository {

    /**
     * Check username + PIN/password against the hashed value.
     * onError("Invalid username or PIN") when wrong OR when the user is inactive (same message on purpose).
     * On success also remember the user so getCurrentUser() returns it.
     */
    void login(String username, String pin, Callback<User> callback);

    /** The logged-in user, or null if nobody is logged in. Synchronous (just a field). */
    User getCurrentUser();

    void logout();

    // ---------------- Admin: Users screen ----------------

    /** All users (active and inactive), A-Z by full name. */
    void getAllUsers(Callback<List<User>> callback);

    /**
     * Insert when user.userId == 0, otherwise update.
     * plainPin: hash it before storing. For an EXISTING user, null or "" means "keep the old PIN".
     * onError("Username already taken") on a duplicate username (ignore case).
     */
    void saveUser(User user, String plainPin, Callback<User> callback);

    /** Deactivate instead of deleting, so old transactions keep their cashier. */
    void setUserActive(long userId, boolean active, Callback<Void> callback);
}
