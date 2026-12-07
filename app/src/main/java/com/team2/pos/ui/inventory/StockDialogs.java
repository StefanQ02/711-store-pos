package com.team2.pos.ui.inventory;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.team2.pos.R;
import com.team2.pos.data.model.Product;
import com.team2.pos.databinding.DialogStockBinding;

/** The two stock dialogs: Restock (add quantity) and Adjust (set a new count with a reason). */
public final class StockDialogs {

    public interface OnConfirm {
        /** @param quantity amount to add (restock) or the new stock count (adjust); reason is "" for restock */
        void onConfirm(int quantity, String reason);
    }

    private StockDialogs() {}

    public static void show(Context context, Product product, boolean adjust, OnConfirm callback) {
        DialogStockBinding d = DialogStockBinding.inflate(LayoutInflater.from(context));
        d.tvCurrent.setText(context.getString(R.string.current_stock, product.stockQty));
        d.tilQty.setHint(context.getString(adjust ? R.string.new_stock_count : R.string.quantity_to_add));
        d.tilReason.setVisibility(adjust ? View.VISIBLE : View.GONE);

        AlertDialog dialog = new MaterialAlertDialogBuilder(context)
                .setTitle(context.getString(adjust ? R.string.adjust_title : R.string.restock_title, product.name))
                .setView(d.getRoot())
                .setPositiveButton(R.string.save, null) // real click below so errors keep the dialog open
                .setNegativeButton(R.string.cancel, null)
                .create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            d.tilQty.setError(null);
            d.tilReason.setError(null);

            String qtyText = String.valueOf(d.etQty.getText()).trim();
            if (qtyText.isEmpty()) {
                d.tilQty.setError(context.getString(R.string.error_required));
                return;
            }
            int qty;
            try {
                qty = Integer.parseInt(qtyText);
            } catch (NumberFormatException e) {
                d.tilQty.setError(context.getString(R.string.error_number));
                return;
            }
            if (!adjust && qty < 1) {
                d.tilQty.setError(context.getString(R.string.error_qty_positive));
                return;
            }
            String reason = String.valueOf(d.etReason.getText()).trim();
            if (adjust && reason.isEmpty()) {
                d.tilReason.setError(context.getString(R.string.error_reason_required));
                return;
            }
            dialog.dismiss();
            callback.onConfirm(qty, adjust ? reason : "");
        });
    }
}
