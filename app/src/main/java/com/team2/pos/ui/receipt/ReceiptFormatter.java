package com.team2.pos.ui.receipt;

import com.team2.pos.data.model.PaymentType;
import com.team2.pos.data.model.SaleTransaction;
import com.team2.pos.ui.common.Money;
import com.team2.pos.viewmodel.CartItem;
import com.team2.pos.viewmodel.ReceiptData;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Turns a finished sale into receipt text (proposal 6.4): store name, date/time, transaction no., cashier,
 * items, VAT, payment and change. 32 characters wide so it also fits a small thermal printer later.
 * The same text is shown on screen and saved to PDF.
 */
public final class ReceiptFormatter {

    private static final int WIDTH = 32;
    private static final String STORE_NAME = "7/11 STORE";

    private ReceiptFormatter() {}

    public static String format(ReceiptData data) {
        SaleTransaction t = data.transaction;
        StringBuilder sb = new StringBuilder();

        sb.append(center(STORE_NAME)).append('\n');
        sb.append(rule());
        sb.append(row("Receipt #", String.valueOf(t.transactionId)));
        sb.append(row("Date", new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date(t.dateTime))));
        sb.append(row("Cashier", data.cashierName));
        sb.append(rule());

        for (CartItem item : data.items) {
            sb.append(item.product.name).append('\n');
            sb.append(row("  " + item.quantity + " x " + Money.formatPlain(item.product.price),
                    Money.formatPlain(item.getLineTotal())));
        }

        sb.append(rule());
        sb.append(row("Subtotal", Money.formatPlain(t.subtotal)));
        sb.append(row("VAT 12%", Money.formatPlain(t.vat)));
        if (t.discount > 0) {
            sb.append(row("Discount", "-" + Money.formatPlain(t.discount)));
        }
        sb.append(row("TOTAL", Money.formatPlain(t.total)));
        sb.append(rule());
        sb.append(row(PaymentType.CASH.equals(t.paymentType) ? "Cash" : "E-wallet", Money.formatPlain(t.amountPaid)));
        sb.append(row("Change", Money.formatPlain(t.changeDue)));
        sb.append(rule());
        sb.append(center("Thank you, come again!")).append('\n');
        return sb.toString();
    }

    private static String rule() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < WIDTH; i++) sb.append('-');
        return sb.append('\n').toString();
    }

    private static String center(String s) {
        int pad = Math.max(0, (WIDTH - s.length()) / 2);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < pad; i++) sb.append(' ');
        return sb.append(s).toString();
    }

    /** "label ........ value" with the value on the right edge. */
    private static String row(String left, String right) {
        int spaces = Math.max(1, WIDTH - left.length() - right.length());
        StringBuilder sb = new StringBuilder(left);
        for (int i = 0; i < spaces; i++) sb.append(' ');
        return sb.append(right).append('\n').toString();
    }
}
