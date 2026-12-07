package com.team2.pos.ui.common;

import android.content.Context;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.team2.pos.R;

/** Small reusable dialogs. */
public final class Dialogs {

    public interface OnText {
        void onText(String text);
    }

    private Dialogs() {}

    /** A dialog with one text box. The dialog stays open until the text is not empty. */
    public static void promptText(Context context, int titleRes, int hintRes, OnText callback) {
        TextInputLayout til = new TextInputLayout(context);
        til.setHint(context.getString(hintRes));
        TextInputEditText input = new TextInputEditText(til.getContext());
        input.setSingleLine(true);
        til.addView(input, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        FrameLayout holder = new FrameLayout(context);
        int pad = context.getResources().getDimensionPixelSize(R.dimen.space_l);
        holder.setPadding(pad, pad / 2, pad, 0);
        holder.addView(til);

        AlertDialog dialog = new MaterialAlertDialogBuilder(context)
                .setTitle(titleRes)
                .setView(holder)
                .setPositiveButton(R.string.save, null)
                .setNegativeButton(R.string.cancel, null)
                .create();
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String text = String.valueOf(input.getText()).trim();
            if (text.isEmpty()) {
                til.setError(context.getString(R.string.error_required));
                return;
            }
            dialog.dismiss();
            callback.onText(text);
        });
    }
}
