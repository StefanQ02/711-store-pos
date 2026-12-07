package com.team2.pos.ui.users;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.team2.pos.R;
import com.team2.pos.data.model.User;
import com.team2.pos.databinding.ItemUserBinding;

import java.util.ArrayList;
import java.util.List;

/** Rows of the Users screen: name, @username - role, and an Active switch. */
public class UserAdapter extends RecyclerView.Adapter<UserAdapter.Holder> {

    public interface Listener {
        void onEdit(User user);

        void onActiveChanged(User user, boolean active);
    }

    private final List<User> items = new ArrayList<>();
    private final Listener listener;

    public UserAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<User> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemUserBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        User u = items.get(position);
        ItemUserBinding b = holder.binding;
        Context c = b.getRoot().getContext();
        b.tvName.setText(u.fullName);
        b.tvMeta.setText(c.getString(R.string.user_meta, u.username,
                c.getString(u.isAdmin() ? R.string.role_admin : R.string.role_cashier)));
        b.swActive.setChecked(u.isActive);
        // setOnClickListener: fires only for real taps, not for the setChecked() call above
        b.swActive.setOnClickListener(v -> listener.onActiveChanged(u, b.swActive.isChecked()));
        b.getRoot().setAlpha(u.isActive ? 1f : 0.6f);
        b.getRoot().setOnClickListener(v -> listener.onEdit(u));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ItemUserBinding binding;

        Holder(ItemUserBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
