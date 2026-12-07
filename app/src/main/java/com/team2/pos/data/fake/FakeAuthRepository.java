package com.team2.pos.data.fake;

import com.team2.pos.data.model.User;
import com.team2.pos.data.repository.AuthRepository;
import com.team2.pos.data.repository.Callback;

import java.util.ArrayList;
import java.util.List;

/** Fake login. Demo accounts: admin / 1234, cashier / 1111, maria / 2222. */
public class FakeAuthRepository implements AuthRepository {

    private final FakeStore store = FakeStore.INSTANCE;
    private User currentUser;

    @Override
    public void login(String username, String pin, Callback<User> callback) {
        for (User u : store.users) {
            if (u.isActive && u.username.equalsIgnoreCase(username) && u.passwordHash.equals(pin)) {
                currentUser = u;
                callback.onSuccess(u);
                return;
            }
        }
        callback.onError("Invalid username or PIN");
    }

    @Override
    public User getCurrentUser() {
        return currentUser;
    }

    @Override
    public void logout() {
        currentUser = null;
    }

    @Override
    public void getAllUsers(Callback<List<User>> callback) {
        List<User> copy = new ArrayList<>();
        for (User u : store.users) copy.add(u.copy());
        copy.sort((a, b) -> a.fullName.compareToIgnoreCase(b.fullName));
        callback.onSuccess(copy);
    }

    @Override
    public void saveUser(User user, String plainPin, Callback<User> callback) {
        for (User other : store.users) {
            if (other.userId != user.userId && other.username.equalsIgnoreCase(user.username)) {
                callback.onError("Username already taken");
                return;
            }
        }
        if (user.userId == 0) {
            user.userId = store.users.size() + 1;
            user.passwordHash = plainPin;
            store.users.add(user.copy());
        } else {
            for (int i = 0; i < store.users.size(); i++) {
                if (store.users.get(i).userId == user.userId) {
                    User saved = user.copy();
                    boolean keepOldPin = plainPin == null || plainPin.isEmpty();
                    saved.passwordHash = keepOldPin ? store.users.get(i).passwordHash : plainPin;
                    store.users.set(i, saved);
                }
            }
        }
        callback.onSuccess(user);
    }

    @Override
    public void setUserActive(long userId, boolean active, Callback<Void> callback) {
        for (User u : store.users) {
            if (u.userId == userId) {
                u.isActive = active;
            }
        }
        callback.onSuccess(null);
    }
}
