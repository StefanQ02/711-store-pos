package com.team2.pos.ui.checkout;

import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.FragmentActivity;

import com.google.android.material.chip.Chip;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.team2.pos.R;
import com.team2.pos.data.model.PaymentType;
import com.team2.pos.data.repository.Callback;
import com.team2.pos.databinding.DialogPaymentBinding;
import com.team2.pos.databinding.DialogReceiptBinding;
import com.team2.pos.ui.common.Files;
import com.team2.pos.ui.common.Money;
import com.team2.pos.ui.common.SimpleTextWatcher;
import com.team2.pos.ui.receipt.ReceiptFormatter;
import com.team2.pos.viewmodel.CartTotals;
import com.team2.pos.viewmodel.CartViewModel;
import com.team2.pos.viewmodel.ReceiptData;

import java.io.File;
import java.io.IOException;

/**
 * The payment steps (section 10 of the proposal):  Pay -> payment dialog -> save sale -> receipt dialog.
 * Saving is done by CartViewModel.checkout() -> SalesRepository.completeSale().
 */
public final class PaymentFlow {

    private static final int[] CASH_SHORTCUTS = {20, 50, 100, 200, 500, 1000};

    private PaymentFlow() {}

    /** @param onPaid runs after the sale was saved successfully (e.g. to close the order sheet) */
    public static void start(FragmentActivity activity, CartViewModel vm, Runnable onPaid) {
        CartTotals totals = vm.getTotals().getValue();
        if (totals == null || totals.total <= 0) {
            Toast.makeText(activity, R.string.cart_empty_short, Toast.LENGTH_SHORT).show();
            return;
        }

        DialogPaymentBinding d = DialogPaymentBinding.inflate(LayoutInflater.from(activity));
        d.tvDialogTotal.setText(Money.format(totals.total));

        AlertDialog dialog = new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.payment_title)
                .setView(d.getRoot())
                .setPositiveButton(R.string.confirm_payment, null) // real click set below so errors keep the dialog open
                .setNegativeButton(R.string.cancel, null)
                .create();

        Runnable refresh = () -> refreshChange(activity, d, totals, dialog);

        // quick cash buttons: Exact + common bills that cover the total
        addQuickChip(activity, d, activity.getString(R.string.quick_exact), totals.total, refresh);
        for (int bill : CASH_SHORTCUTS) {
            if (bill >= totals.total) {
                addQuickChip(activity, d, Money.format(bill), bill, refresh);
            }
        }

        d.toggleType.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            boolean cash = checkedId == R.id.btnCash;
            d.tilAmount.setVisibility(cash ? View.VISIBLE : View.GONE);
            d.chipQuick.setVisibility(cash ? View.VISIBLE : View.GONE);
            d.tvEwalletNote.setVisibility(cash ? View.GONE : View.VISIBLE);
            refresh.run();
        });
        d.etAmount.addTextChangedListener(new SimpleTextWatcher(refresh));

        dialog.show();
        refresh.run();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            boolean cash = d.toggleType.getCheckedButtonId() == R.id.btnCash;
            String type = cash ? PaymentType.CASH : PaymentType.E_WALLET;
            double paid = cash ? Money.parse(d.etAmount.getText()) : totals.total;
            vm.checkout(type, paid, new Callback<ReceiptData>() {
                @Override
                public void onSuccess(ReceiptData receipt) {
                    dialog.dismiss();
                    onPaid.run();
                    showReceipt(activity, receipt);
                }

                @Override
                public void onError(String message) {
                    Toast.makeText(activity, message, Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    private static void addQuickChip(FragmentActivity activity, DialogPaymentBinding d, String label,
                                     double amount, Runnable refresh) {
        Chip chip = (Chip) LayoutInflater.from(activity).inflate(R.layout.chip_quick_amount, d.chipQuick, false);
        chip.setText(label);
        chip.setOnClickListener(v -> {
            d.etAmount.setText(Money.formatInput(amount));
            d.etAmount.setSelection(d.etAmount.length());
            refresh.run();
        });
        d.chipQuick.addView(chip);
    }

    /** Updates the "Change" / "Short by" line and enables Confirm only when the money is enough. */
    private static void refreshChange(FragmentActivity activity, DialogPaymentBinding d, CartTotals totals,
                                      AlertDialog dialog) {
        boolean cash = d.toggleType.getCheckedButtonId() == R.id.btnCash;
        double paid = cash ? Money.parse(d.etAmount.getText()) : totals.total;
        boolean enough = paid + 0.001 >= totals.total;

        if (!cash) {
            d.tvChange.setText(R.string.ewallet_no_change);
            d.tvChange.setTextColor(activity.getColor(R.color.text_primary));
        } else if (paid <= 0) {
            d.tvChange.setText(R.string.enter_amount);
            d.tvChange.setTextColor(activity.getColor(R.color.text_secondary));
        } else if (enough) {
            d.tvChange.setText(activity.getString(R.string.change_amount, Money.format(paid - totals.total)));
            d.tvChange.setTextColor(activity.getColor(R.color.brand_green));
        } else {
            d.tvChange.setText(activity.getString(R.string.short_by, Money.format(totals.total - paid)));
            d.tvChange.setTextColor(activity.getColor(R.color.brand_red));
        }
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(enough);
    }

    // ---------------------------------------------------------------- receipt

    private static void showReceipt(FragmentActivity activity, ReceiptData receipt) {
        DialogReceiptBinding r = DialogReceiptBinding.inflate(LayoutInflater.from(activity));
        String text = ReceiptFormatter.format(receipt);
        r.tvReceipt.setText(text);

        AlertDialog dialog = new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.receipt_title)
                .setView(r.getRoot())
                .setCancelable(false)
                .setPositiveButton(R.string.new_sale, null)
                .setNeutralButton(R.string.share_pdf, null) // real click set below so the dialog stays open
                .create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v -> {
            try {
                File pdf = Files.writePdf(activity, "receipt-" + receipt.transaction.transactionId + ".pdf", text, false);
                Files.share(activity, pdf, "application/pdf");
            } catch (IOException e) {
                Toast.makeText(activity, R.string.export_failed, Toast.LENGTH_LONG).show();
            }
        });
    }
}
