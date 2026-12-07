package com.team2.pos.ui.common;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.team2.pos.data.model.Product;
import com.team2.pos.databinding.ItemProductRowBinding;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Rows for the Products management list (name, category + barcode, price, stock). */
public class ProductRowAdapter extends RecyclerView.Adapter<ProductRowAdapter.Holder> {

    public interface OnProductClick {
        void onClick(Product product);
    }

    private final List<Product> items = new ArrayList<>();
    private final Map<Long, String> categoryNames = new HashMap<>();
    private final OnProductClick listener;

    public ProductRowAdapter(OnProductClick listener) {
        this.listener = listener;
    }

    public void setItems(List<Product> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    public void setCategoryNames(Map<Long, String> names) {
        categoryNames.clear();
        categoryNames.putAll(names);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemProductRowBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Product p = items.get(position);
        ItemProductRowBinding b = holder.binding;
        String category = categoryNames.get(p.categoryId);
        b.tvName.setText(p.name);
        b.tvMeta.setText((category == null ? "-" : category) + "  \u00B7  " + p.barcode);
        b.tvPrice.setText(Money.format(p.price));
        StockStyle.apply(b.tvStock, p);
        b.getRoot().setOnClickListener(v -> listener.onClick(p));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ItemProductRowBinding binding;

        Holder(ItemProductRowBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
