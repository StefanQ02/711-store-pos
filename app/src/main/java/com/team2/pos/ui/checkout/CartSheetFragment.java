package com.team2.pos.ui.checkout;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.team2.pos.databinding.ViewCartPanelBinding;
import com.team2.pos.viewmodel.CartViewModel;

/** PHONE ONLY: the order panel as a bottom sheet, opened with the "View order" button. */
public class CartSheetFragment extends BottomSheetDialogFragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return ViewCartPanelBinding.inflate(inflater, container, false).getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        CartViewModel vm = new ViewModelProvider(requireActivity()).get(CartViewModel.class);

        // fill 85% of the screen so the list has room and Pay stays at the bottom
        view.setMinimumHeight((int) (getResources().getDisplayMetrics().heightPixels * 0.85f));

        new CartPanel(ViewCartPanelBinding.bind(view), getViewLifecycleOwner(), vm,
                () -> PaymentFlow.start(requireActivity(), vm, this::dismiss));
    }

    @Override
    public void onStart() {
        super.onStart();
        BottomSheetDialog dialog = (BottomSheetDialog) getDialog();
        if (dialog != null) {
            BottomSheetBehavior<?> behavior = dialog.getBehavior();
            behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
            behavior.setSkipCollapsed(true);
        }
    }
}
