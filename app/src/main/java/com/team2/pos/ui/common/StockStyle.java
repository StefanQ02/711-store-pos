package com.team2.pos.ui.common;

import android.content.Context;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.team2.pos.R;
import com.team2.pos.data.model.Product;

/** One place that decides how stock is shown everywhere: green = ok, orange = low, red = out. */
public final class StockStyle {
    private StockStyle() {}

    /** Sets the text, text color and pill background of a stock label. */
    public static void apply(TextView view, Product p) {
        Context c = view.getContext();
        int textColor;
        int background;
        String text;
        if (p.isOutOfStock()) {
            text = c.getString(R.string.stock_out);
            textColor = R.color.stock_out;
            background = R.drawable.bg_pill_out;
        } else if (p.isLowStock()) {
            text = c.getString(R.string.stock_low, p.stockQty);
            textColor = R.color.stock_low;
            background = R.drawable.bg_pill_low;
        } else {
            text = c.getString(R.string.stock_ok, p.stockQty);
            textColor = R.color.stock_ok;
            background = R.drawable.bg_pill_ok;
        }
        view.setText(text);
        view.setTextColor(ContextCompat.getColor(c, textColor));
        view.setBackgroundResource(background);
    }
}
