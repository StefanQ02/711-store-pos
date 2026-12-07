package com.team2.pos.ui.checkout;

import android.content.Context;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.lifecycle.LifecycleOwner;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.team2.pos.R;
import com.team2.pos.databinding.ViewCartPanelBinding;
import com.team2.pos.ui.common.Money;
import com.team2.pos.viewmodel.CartItem;
import com.team2.pos.viewmodel.CartTotals;
import com.team2.pos.viewmodel.CartViewModel;
import com.team2.pos.viewmodel.HeldSale;

import java.text.DateFormat;
import java.util.Date;
import java.util.List;

/**
 * Connects view_cart_panel.xml to the CartViewModel: list, totals, discount, hold/resume, clear, Pay.
 * The same class is used on phones (inside CartSheetFragment) and on tablets (included in the checkout screen).
 */
public class CartPanel {

    private final ViewCartPanelBinding b;
    private final CartViewModel vm;
    private final Context context;

    /**
     * @param onPay called when the cashier taps Pay (and the order is not empty)
     */
    public CartPanel(ViewCartPanelBinding binding, LifecycleOwner owner, CartViewModel viewModel, Runnable onPay) {
        this.b = binding;
        this.vm = viewModel;
        this.context = binding.getRoot().getContext();

        // ----- list -----
        CartAdapter adapter = new CartAdapter(new CartAdapter.Listener() {
            @Override
            public void onPlus(CartItem item) {
                vm.increase(item);
            }

            @Override
            public void onMinus(CartItem item) {
                vm.decrease(item);
            }
        });
        b.rvCart.setLayoutManager(new LinearLayoutManager(context));
        b.rvCart.setAdapter(adapter);

        // swipe a line left or right to remove it
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder h,
                                  @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder holder, int direction) {
                vm.remove(adapter.getItemAt(holder.getBindingAdapterPosition()));
            }
        }).attachToRecyclerView(b.rvCart);

        // ----- observe state -----
        vm.getItems().observe(owner, items -> {
            adapter.setItems(items);
            boolean empty = items.isEmpty();
            b.tvCartEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            b.tvSwipeHint.setVisibility(empty ? View.GONE : View.VISIBLE);
            b.btnHold.setEnabled(!empty);
            b.btnClear.setEnabled(!empty);
        });
        vm.getTotals().observe(owner, this::showTotals);
        vm.getSeniorDiscountOn().observe(owner, on -> b.swDiscount.setChecked(Boolean.TRUE.equals(on)));
        vm.getHeldSales().observe(owner, held -> {
            b.btnResume.setText(context.getString(R.string.held_orders, held.size()));
            b.btnResume.setEnabled(!held.isEmpty());
        });

        // ----- actions -----
        // setOnClickListener (not OnCheckedChange) so only real taps trigger it, not our own setChecked() above
        b.swDiscount.setOnClickListener(v -> vm.setSeniorPwdDiscount(b.swDiscount.isChecked()));
        b.btnHold.setOnClickListener(v -> vm.holdCurrent());
        b.btnResume.setOnClickListener(v -> showHeldOrders());
        b.btnClear.setOnClickListener(v -> confirmClear());
        b.btnPay.setOnClickListener(v -> onPay.run());
    }

    private void showTotals(CartTotals t) {
        b.tvSubtotal.setText(Money.format(t.subtotal));
        b.tvVat.setText(Money.format(t.vat));
        b.tvDiscount.setText(t.discount > 0 ? "-" + Money.format(t.discount) : Money.format(0));
        b.tvTotal.setText(Money.format(t.total));
        b.btnPay.setText(context.getString(R.string.pay_amount, Money.format(t.total)));
        b.btnPay.setEnabled(t.total > 0);
    }

    private void confirmClear() {
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.clear_order_title)
                .setMessage(R.string.clear_order_message)
                .setPositiveButton(R.string.clear_cart, (d, w) -> vm.clear())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void showHeldOrders() {
        List<HeldSale> held = vm.getHeldSales().getValue();
        if (held == null || held.isEmpty()) return;
        DateFormat time = DateFormat.getTimeInstance(DateFormat.SHORT);
        String[] labels = new String[held.size()];
        for (int i = 0; i < held.size(); i++) {
            HeldSale h = held.get(i);
            labels[i] = context.getString(R.string.held_order_row, time.format(new Date(h.heldAt)),
                    context.getResources().getQuantityString(R.plurals.items_count, h.itemCount(), h.itemCount()),
                    Money.format(h.total()));
        }
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.resume_title)
                .setItems(labels, (d, which) -> vm.resume(held.get(which)))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
