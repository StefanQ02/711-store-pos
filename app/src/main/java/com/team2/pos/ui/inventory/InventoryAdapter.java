package com.team2.pos.ui.inventory;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.team2.pos.R;
import com.team2.pos.data.model.Product;
import com.team2.pos.databinding.ItemInventoryBinding;
import com.team2.pos.ui.common.StockStyle;

import java.util.ArrayList;
import java.util.List;

/** Rows of the Inventory list, each with Restock / Adjust / History buttons. */
public class InventoryAdapter extends RecyclerView.Adapter<InventoryAdapter.Holder> {

    public interface Listener {
        void onRestock(Product product);

        void onAdjust(Product product);

        void onHistory(Product product);
    }

    private final List<Product> items = new ArrayList<>();
    private final Listener listener;

    public InventoryAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<Product> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemInventoryBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Product p = items.get(position);
        ItemInventoryBinding b = holder.binding;
        b.tvName.setText(p.name);
        b.tvInfo.setText(b.getRoot().getContext().getString(R.string.alert_level, p.lowStockLevel));
        StockStyle.apply(b.tvStock, p);
        b.btnRestock.setOnClickListener(v -> listener.onRestock(p));
        b.btnAdjust.setOnClickListener(v -> listener.onAdjust(p));
        b.btnHistory.setOnClickListener(v -> listener.onHistory(p));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ItemInventoryBinding binding;

        Holder(ItemInventoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
