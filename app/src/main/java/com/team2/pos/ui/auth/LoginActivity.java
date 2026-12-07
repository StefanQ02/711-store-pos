package com.team2.pos.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.team2.pos.ServiceLocator;
import com.team2.pos.databinding.ActivityLoginBinding;
import com.team2.pos.ui.MainActivity;
import com.team2.pos.ui.common.SimpleTextWatcher;
import com.team2.pos.viewmodel.LoginViewModel;

/** Login screen (proposal 6.1). First screen of the app. */
public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private LoginViewModel vm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        vm = new ViewModelProvider(this).get(LoginViewModel.class);

        vm.getLoggedInUser().observe(this, user -> {
            if (user != null) {
                startActivity(new Intent(this, MainActivity.class));
                finish();
            }
        });
        vm.getError().observe(this, msg -> {
            binding.tvError.setText(msg);
            binding.tvError.setVisibility(msg == null ? View.GONE : View.VISIBLE);
        });

        binding.btnLogin.setOnClickListener(v -> submit());
        binding.etPin.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submit();
                return true;
            }
            return false;
        });
        // hide the old error as soon as the user starts typing again
        Runnable hideError = () -> binding.tvError.setVisibility(View.GONE);
        binding.etUsername.addTextChangedListener(new SimpleTextWatcher(hideError));
        binding.etPin.addTextChangedListener(new SimpleTextWatcher(hideError));

        // DEMO shortcuts: only visible while the app uses fake data. They disappear automatically
        // when the backend dev sets ServiceLocator.USE_FAKE_DATA = false.
        binding.demoBox.setVisibility(ServiceLocator.USE_FAKE_DATA ? View.VISIBLE : View.GONE);
        binding.btnDemoCashier.setOnClickListener(v -> fillAndLogin("cashier", "1111"));
        binding.btnDemoAdmin.setOnClickListener(v -> fillAndLogin("admin", "1234"));
    }

    private void submit() {
        vm.login(String.valueOf(binding.etUsername.getText()), String.valueOf(binding.etPin.getText()));
    }

    private void fillAndLogin(String username, String pin) {
        binding.etUsername.setText(username);
        binding.etPin.setText(pin);
        submit();
    }
}
