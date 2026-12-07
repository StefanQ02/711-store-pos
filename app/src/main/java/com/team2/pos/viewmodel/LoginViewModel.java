package com.team2.pos.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.team2.pos.ServiceLocator;
import com.team2.pos.data.model.User;
import com.team2.pos.data.repository.Callback;

public class LoginViewModel extends ViewModel {

    private final MutableLiveData<User> loggedInUser = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();

    public LiveData<User> getLoggedInUser() { return loggedInUser; }

    public LiveData<String> getError() { return error; }

    public void login(String username, String pin) {
        if (username.trim().isEmpty() || pin.isEmpty()) {
            error.setValue("Enter your username and PIN");
            return;
        }
        ServiceLocator.auth().login(username.trim(), pin, new Callback<User>() {
            @Override
            public void onSuccess(User user) {
                loggedInUser.setValue(user);
            }

            @Override
            public void onError(String message) {
                error.setValue(message);
            }
        });
    }
}
