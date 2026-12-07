package com.team2.pos.ui.common;

import android.text.Editable;
import android.text.TextWatcher;

/** A TextWatcher that only runs one action after the text changed (the other two methods are never needed). */
public class SimpleTextWatcher implements TextWatcher {

    private final Runnable onChanged;

    public SimpleTextWatcher(Runnable onChanged) {
        this.onChanged = onChanged;
    }

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {}

    @Override
    public void afterTextChanged(Editable s) {
        onChanged.run();
    }
}
