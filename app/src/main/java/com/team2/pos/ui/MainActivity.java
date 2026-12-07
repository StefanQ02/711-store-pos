package com.team2.pos.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.navigation.NavigationBarView;
import com.team2.pos.R;
import com.team2.pos.ServiceLocator;
import com.team2.pos.data.model.User;
import com.team2.pos.databinding.ActivityMainBinding;
import com.team2.pos.ui.auth.LoginActivity;

/**
 * The shell after login: toolbar + the current screen + navigation.
 *  - Phones : bottom navigation bar.   - Tablets: navigation rail on the left (layout-sw600dp).
 *  - Cashiers land on Checkout.        - Admins land on the Dashboard (Home).
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        User user = ServiceLocator.auth().getCurrentUser();
        if (user == null) {
            goToLogin();
            return;
        }

        ActivityMainBinding binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        NavHostFragment host = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host);
        NavController nav = host.getNavController();

        NavigationBarView navBar = binding.bottomNav != null ? binding.bottomNav : binding.navRail;
        NavigationUI.setupWithNavController(navBar, nav);

        AppBarConfiguration topLevel = new AppBarConfiguration.Builder(
                R.id.dashboardFragment,
                R.id.checkoutFragment,
                R.id.productsFragment,
                R.id.inventoryFragment,
                R.id.reportsFragment).build();
        NavigationUI.setupWithNavController(binding.toolbar, nav, topLevel);
        binding.toolbar.setSubtitle(getString(R.string.logged_in_as, user.fullName,
                getString(user.isAdmin() ? R.string.role_admin : R.string.role_cashier)));

        binding.toolbar.inflateMenu(R.menu.toolbar_menu);
        binding.toolbar.getMenu().findItem(R.id.usersFragment).setVisible(user.isAdmin());
        binding.toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_logout) {
                confirmLogout();
                return true;
            }
            if (item.getItemId() == R.id.usersFragment) {
                nav.navigate(R.id.usersFragment);
                return true;
            }
            return false;
        });

        setUpRoleAccess(user, navBar, nav, savedInstanceState);
    }

    /**
     * Cashiers: Checkout only (hide the bottom nav).
     * Admins: full nav; open Dashboard the first time after login.
     */
    private void setUpRoleAccess(User user, NavigationBarView navBar, NavController nav,
                                 Bundle savedInstanceState) {
        if (!user.isAdmin()) {
            navBar.setVisibility(View.GONE);
            return;
        }
        if (savedInstanceState == null
                && nav.getCurrentDestination() != null
                && nav.getCurrentDestination().getId() == R.id.checkoutFragment) {
            nav.navigate(R.id.dashboardFragment);
        }
    }

    private void confirmLogout() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.action_logout)
                .setMessage(R.string.logout_confirm)
                .setPositiveButton(R.string.action_logout, (d, w) -> {
                    ServiceLocator.auth().logout();
                    goToLogin();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
