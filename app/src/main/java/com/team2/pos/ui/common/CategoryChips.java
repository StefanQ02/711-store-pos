package com.team2.pos.ui.common;

import android.view.LayoutInflater;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.team2.pos.R;
import com.team2.pos.data.model.Category;

import java.util.List;

/** Fills a ChipGroup with an "All" chip + one chip per category. Single selection. */
public final class CategoryChips {

    public interface OnSelected {
        /** @param categoryId 0 = "All" */
        void onSelected(long categoryId);
    }

    private CategoryChips() {}

    public static void bind(ChipGroup group, List<Category> categories, long selectedId, OnSelected listener) {
        group.setOnCheckedStateChangeListener(null); // avoid events while we rebuild
        group.removeAllViews();
        addChip(group, group.getContext().getString(R.string.category_all), 0, selectedId);
        for (Category c : categories) {
            addChip(group, c.categoryName, c.categoryId, selectedId);
        }
        group.setOnCheckedStateChangeListener((g, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            Chip chip = g.findViewById(checkedIds.get(0));
            if (chip != null) listener.onSelected((Long) chip.getTag());
        });
    }

    private static void addChip(ChipGroup group, String label, long categoryId, long selectedId) {
        Chip chip = (Chip) LayoutInflater.from(group.getContext()).inflate(R.layout.chip_category, group, false);
        chip.setId(android.view.View.generateViewId());
        chip.setText(label);
        chip.setTag(categoryId);
        chip.setChecked(categoryId == selectedId);
        group.addView(chip);
    }
}
