package com.team2.pos.data.repository;

/**
 * Result of a one-time operation (login, save, checkout...).
 * BACKEND: always call these on the MAIN thread (use LiveData/Handler.post) after finishing on a background thread.
 */
public interface Callback<T> {
    void onSuccess(T result);

    void onError(String message); // message is shown to the user as-is, keep it readable
}
