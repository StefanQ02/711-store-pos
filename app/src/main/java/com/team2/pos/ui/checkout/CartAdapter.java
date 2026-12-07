package com.team2.pos.ui.checkout;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.team2.pos.databinding.ItemCartBinding;
import com.team2.pos.ui.common.Money;
import com.team2.pos.viewmodel.CartItem;

import java.util.ArrayList;
import java.util.List;

/** Lines of the current order (item_cart.xml). */
public class CartAdapter extends RecyclerView.Adapter<CartAdapter.Holder> {

    public interface Listener {
        void onPlus(CartItem item);

        void onMinus(CartItem item);
    }

    private final List<CartItem> items = new ArrayList<>();
    private final Listener listener;

    public CartAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<CartItem> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    public CartItem getItemAt(int position) {
        return items.get(position);
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemCartBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        CartItem item = items.get(position);
        ItemCartBinding b = holder.binding;
        b.tvCartName.setText(item.product.name);
        b.tvCartUnit.setText(Money.format(item.product.price));
        b.tvQty.setText(String.valueOf(item.quantity));
        b.tvLineTotal.setText(Money.format(item.getLineTotal()));
        b.btnPlus.setOnClickListener(v -> listener.onPlus(item));
        b.btnMinus.setOnClickListener(v -> listener.onMinus(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ItemCartBinding binding;

        Holder(ItemCartBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
