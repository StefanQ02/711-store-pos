package com.team2.pos.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.team2.pos.ServiceLocator;
import com.team2.pos.data.model.User;
import com.team2.pos.data.repository.Callback;

import java.util.ArrayList;
import java.util.List;

/** Users screen (proposal 6.1): admin creates, edits and deactivates accounts. */
public class UsersViewModel extends ViewModel {

    private final MutableLiveData<List<User>> users = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<String> message = new MutableLiveData<>();

    public LiveData<List<User>> getUsers() { return users; }

    public LiveData<String> getMessage() { return message; }

    public void consumeMessage() { message.setValue(null); }

    public long currentUserId() {
        User u = ServiceLocator.auth().getCurrentUser();
        return u == null ? 0 : u.userId;
    }

    public void load() {
        ServiceLocator.auth().getAllUsers(new Callback<List<User>>() {
            @Override
            public void onSuccess(List<User> result) {
                users.setValue(result);
            }

            @Override
            public void onError(String msg) {
                message.setValue(msg);
            }
        });
    }

    /** plainPin may be empty when editing: the old PIN is kept. */
    public void save(User user, String plainPin, Callback<User> callback) {
        ServiceLocator.auth().saveUser(user, plainPin, new Callback<User>() {
            @Override
            public void onSuccess(User saved) {
                load();
                callback.onSuccess(saved);
            }

            @Override
            public void onError(String msg) {
                callback.onError(msg);
            }
        });
    }

    public void setActive(User user, boolean active) {
        if (user.userId == currentUserId() && !active) {
            message.setValue("You cannot deactivate your own account");
            load(); // put the switch back
            return;
        }
        ServiceLocator.auth().setUserActive(user.userId, active, new Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                load();
            }

            @Override
            public void onError(String msg) {
                message.setValue(msg);
                load();
            }
        });
    }
}
