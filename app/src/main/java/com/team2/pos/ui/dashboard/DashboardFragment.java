package com.team2.pos.ui.dashboard;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.team2.pos.R;
import com.team2.pos.ServiceLocator;
import com.team2.pos.data.model.Product;
import com.team2.pos.data.model.SalesSummary;
import com.team2.pos.data.model.User;
import com.team2.pos.data.repository.Callback;
import com.team2.pos.databinding.FragmentDashboardBinding;
import com.team2.pos.ui.auth.LoginActivity;
import com.team2.pos.ui.common.Money;
import com.team2.pos.viewmodel.ReportPeriod;

import java.util.List;

/**
 * Admin home screen (proposal 6.6 "Reports and Dashboard").
 * Shows today's sales, stock alerts, and shortcuts. Cashiers never open this.
 */
public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding b;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentDashboardBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        User user = ServiceLocator.auth().getCurrentUser();
        String name = user == null ? "" : user.fullName;
        b.tvGreeting.setText(getString(R.string.dashboard_greeting, name));

        loadTodaySales();
        ServiceLocator.inventory().getLowStockProducts().observe(getViewLifecycleOwner(), this::showStockAlerts);

        NavController nav = NavHostFragment.findNavController(this);
        b.btnGoCheckout.setOnClickListener(v -> nav.navigate(R.id.checkoutFragment));
        b.btnGoProducts.setOnClickListener(v -> nav.navigate(R.id.productsFragment));
        b.btnGoInventory.setOnClickListener(v -> nav.navigate(R.id.inventoryFragment));
        b.btnGoReports.setOnClickListener(v -> nav.navigate(R.id.reportsFragment));
        b.btnGoUsers.setOnClickListener(v -> nav.navigate(R.id.usersFragment));
        b.cardLowStock.setOnClickListener(v -> nav.navigate(R.id.inventoryFragment));
        b.cardOutStock.setOnClickListener(v -> nav.navigate(R.id.inventoryFragment));
        b.btnLogout.setOnClickListener(v -> confirmLogout());
    }

    private void loadTodaySales() {
        long from = ReportPeriod.TODAY.fromMillis();
        long to = ReportPeriod.TODAY.toMillis();
        ServiceLocator.reports().getSalesSummary(from, to, new Callback<SalesSummary>() {
            @Override
            public void onSuccess(SalesSummary result) {
                if (b == null) return;
                b.tvTodaySales.setText(Money.format(result.totalSales));
                b.tvTodayTxns.setText(getResources().getQuantityString(
                        R.plurals.dashboard_txn_count, result.transactionCount, result.transactionCount));
            }

            @Override
            public void onError(String message) {
                if (b == null) return;
                b.tvTodaySales.setText(Money.format(0));
                b.tvTodayTxns.setText(message);
            }
        });
    }

    private void showStockAlerts(List<Product> lowStock) {
        int low = 0;
        int out = 0;
        if (lowStock != null) {
            for (Product p : lowStock) {
                if (p.isOutOfStock()) out++;
                else low++;
            }
        }
        b.tvLowCount.setText(String.valueOf(low));
        b.tvOutCount.setText(String.valueOf(out));
    }

    private void confirmLogout() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.action_logout)
                .setMessage(R.string.logout_confirm)
                .setPositiveButton(R.string.action_logout, (d, w) -> {
                    ServiceLocator.auth().logout();
                    Intent intent = new Intent(requireContext(), LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    requireActivity().finish();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
