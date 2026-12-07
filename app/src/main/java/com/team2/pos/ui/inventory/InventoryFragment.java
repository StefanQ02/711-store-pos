package com.team2.pos.ui.inventory;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.team2.pos.R;
import com.team2.pos.data.model.MovementType;
import com.team2.pos.data.model.Product;
import com.team2.pos.data.model.StockMovement;
import com.team2.pos.data.repository.Callback;
import com.team2.pos.databinding.FragmentInventoryBinding;
import com.team2.pos.viewmodel.InventoryViewModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Stock overview for the admin (proposal 6.5): what needs restocking, restock, adjust, history. */
public class InventoryFragment extends Fragment {

    private FragmentInventoryBinding b;
    private InventoryViewModel vm;
    private InventoryAdapter adapter;

    private List<Product> allProducts = new ArrayList<>();
    private List<Product> lowStock = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentInventoryBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        vm = new ViewModelProvider(this).get(InventoryViewModel.class);

        adapter = new InventoryAdapter(new InventoryAdapter.Listener() {
            @Override
            public void onRestock(Product p) {
                askStock(p, false);
            }

            @Override
            public void onAdjust(Product p) {
                askStock(p, true);
            }

            @Override
            public void onHistory(Product p) {
                showHistory(p);
            }
        });
        b.rvInventory.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.rvInventory.setAdapter(adapter);

        vm.getAllProducts().observe(getViewLifecycleOwner(), products -> {
            allProducts = products;
            showCounts();
            render();
        });
        vm.getLowStock().observe(getViewLifecycleOwner(), products -> {
            lowStock = products;
            render();
        });
        b.chipFilter.setOnCheckedStateChangeListener((group, ids) -> render());
    }

    private void showCounts() {
        int out = 0;
        int low = 0;
        for (Product p : allProducts) {
            if (p.isOutOfStock()) out++;
            else if (p.isLowStock()) low++;
        }
        b.tvOutCount.setText(String.valueOf(out));
        b.tvLowCount.setText(String.valueOf(low));
        b.tvTotalCount.setText(String.valueOf(allProducts.size()));
    }

    private void render() {
        boolean showAll = b.chipFilter.getCheckedChipId() == R.id.chipAll;
        List<Product> shown = showAll ? allProducts : lowStock;
        adapter.setItems(shown);
        b.tvEmpty.setVisibility(shown.isEmpty() ? View.VISIBLE : View.GONE);
    }

    // ------------------------------------------------------------ actions

    private void askStock(Product product, boolean adjust) {
        StockDialogs.show(requireContext(), product, adjust, (qty, reason) -> {
            Callback<Product> done = new Callback<Product>() {
                @Override
                public void onSuccess(Product updated) {
                    Toast.makeText(requireContext(), R.string.stock_updated, Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onError(String message) {
                    Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
                }
            };
            if (adjust) vm.adjust(product, qty, reason, done);
            else vm.restock(product, qty, done);
        });
    }

    private void showHistory(Product product) {
        LiveData<List<StockMovement>> live = vm.getMovements(product.productId);
        live.observe(getViewLifecycleOwner(), new Observer<List<StockMovement>>() {
            @Override
            public void onChanged(List<StockMovement> movements) {
                live.removeObserver(this); // show the dialog once, not on every later change
                SimpleDateFormat format = new SimpleDateFormat("d MMM HH:mm", Locale.US);
                StringBuilder sb = new StringBuilder();
                for (StockMovement m : movements) {
                    // IN adds, OUT subtracts (stored as a positive number), ADJUST stores the signed difference
                    String sign = MovementType.IN.equals(m.type) ? "+"
                            : MovementType.OUT.equals(m.type) ? "-"
                            : (m.quantity > 0 ? "+" : "");
                    sb.append(format.format(new Date(m.dateTime))).append("   ")
                            .append(m.type).append(' ').append(sign).append(m.quantity)
                            .append("   ").append(m.reason == null ? "" : m.reason).append('\n');
                }
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle(getString(R.string.history_title, product.name))
                        .setMessage(movements.isEmpty() ? getString(R.string.no_history) : sb.toString())
                        .setPositiveButton(R.string.close, null)
                        .show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
