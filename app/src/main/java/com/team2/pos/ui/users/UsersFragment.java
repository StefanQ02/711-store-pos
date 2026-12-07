package com.team2.pos.ui.users;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.team2.pos.R;
import com.team2.pos.data.model.Role;
import com.team2.pos.data.model.User;
import com.team2.pos.data.repository.Callback;
import com.team2.pos.databinding.DialogUserBinding;
import com.team2.pos.databinding.FragmentUsersBinding;
import com.team2.pos.viewmodel.UsersViewModel;

/** User management (admin only, proposal 6.1): create, edit, deactivate cashier and admin accounts. */
public class UsersFragment extends Fragment {

    private static final int MIN_PIN_LENGTH = 4;

    private FragmentUsersBinding b;
    private UsersViewModel vm;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentUsersBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        vm = new ViewModelProvider(this).get(UsersViewModel.class);

        UserAdapter adapter = new UserAdapter(new UserAdapter.Listener() {
            @Override
            public void onEdit(User user) {
                showDialog(user);
            }

            @Override
            public void onActiveChanged(User user, boolean active) {
                vm.setActive(user, active);
            }
        });
        b.rvUsers.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.rvUsers.setAdapter(adapter);

        vm.getUsers().observe(getViewLifecycleOwner(), adapter::setItems);
        vm.getMessage().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show();
                vm.consumeMessage();
            }
        });
        b.fabAddUser.setOnClickListener(v -> showDialog(null));
        vm.load();
    }

    /** @param existing the user to edit, or null to add a new one */
    private void showDialog(@Nullable User existing) {
        DialogUserBinding d = DialogUserBinding.inflate(getLayoutInflater());
        boolean editing = existing != null;
        if (editing) {
            d.etFullName.setText(existing.fullName);
            d.etUsernameField.setText(existing.username);
            d.rbAdmin.setChecked(existing.isAdmin());
            d.rbCashier.setChecked(!existing.isAdmin());
        }
        d.tvPinHint.setText(editing ? R.string.pin_hint_edit : R.string.pin_hint_new);

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(editing ? R.string.edit_user : R.string.add_user)
                .setView(d.getRoot())
                .setPositiveButton(R.string.save, null) // real click below so errors keep the dialog open
                .setNegativeButton(R.string.cancel, null)
                .create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            d.tilFullName.setError(null);
            d.tilUsername.setError(null);
            d.tilPin.setError(null);

            String name = String.valueOf(d.etFullName.getText()).trim();
            String username = String.valueOf(d.etUsernameField.getText()).trim();
            String pin = String.valueOf(d.etPinField.getText());

            boolean valid = true;
            if (name.isEmpty()) {
                d.tilFullName.setError(getString(R.string.error_required));
                valid = false;
            }
            if (username.isEmpty()) {
                d.tilUsername.setError(getString(R.string.error_required));
                valid = false;
            }
            boolean pinNeeded = !editing || !pin.isEmpty();
            if (pinNeeded && pin.length() < MIN_PIN_LENGTH) {
                d.tilPin.setError(getString(R.string.error_pin_length, MIN_PIN_LENGTH));
                valid = false;
            }
            if (!valid) return;

            User user = editing ? existing.copy() : new User();
            user.fullName = name;
            user.username = username;
            user.role = d.rbAdmin.isChecked() ? Role.ADMIN : Role.CASHIER;

            vm.save(user, pin, new Callback<User>() {
                @Override
                public void onSuccess(User saved) {
                    dialog.dismiss();
                    Toast.makeText(requireContext(), R.string.user_saved, Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onError(String message) {
                    if (message.toLowerCase().contains("username")) d.tilUsername.setError(message);
                    else Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
