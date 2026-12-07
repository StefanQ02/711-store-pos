package com.team2.pos.ui.common;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.team2.pos.data.model.Product;
import com.team2.pos.databinding.ItemProductTileBinding;

import java.util.ArrayList;
import java.util.List;

/** Product tiles for the Checkout grid. Shows a badge with the quantity already in the order. */
public class ProductTileAdapter extends RecyclerView.Adapter<ProductTileAdapter.Holder> {

    public interface Listener {
        void onProductClick(Product product);

        /** How many of this product are in the order right now (0 = none). */
        int quantityInCart(long productId);
    }

    private final List<Product> items = new ArrayList<>();
    private final Listener listener;

    public ProductTileAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<Product> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    /** Call when the cart changed so the quantity badges update. */
    public void refreshBadges() {
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemProductTileBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Product p = items.get(position);
        ItemProductTileBinding b = holder.binding;
        b.tvName.setText(p.name);
        b.tvPrice.setText(Money.format(p.price));
        StockStyle.apply(b.tvStock, p);
        // Dim name/price only so the red "Out of stock" pill stays readable.
        float contentAlpha = p.isOutOfStock() ? 0.72f : 1f;
        b.tvName.setAlpha(contentAlpha);
        b.tvPrice.setAlpha(contentAlpha);
        b.tvStock.setAlpha(1f);
        b.getRoot().setAlpha(1f);
        b.getRoot().setOnClickListener(v -> listener.onProductClick(p));

        int inCart = listener.quantityInCart(p.productId);
        b.tvQtyBadge.setVisibility(inCart > 0 ? View.VISIBLE : View.GONE);
        b.tvQtyBadge.setText(String.valueOf(inCart));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ItemProductTileBinding binding;

        Holder(ItemProductTileBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
