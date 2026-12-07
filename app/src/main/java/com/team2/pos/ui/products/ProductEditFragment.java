package com.team2.pos.ui.products;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Filter;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.team2.pos.R;
import com.team2.pos.data.model.Category;
import com.team2.pos.data.model.Product;
import com.team2.pos.data.repository.Callback;
import com.team2.pos.databinding.FragmentProductEditBinding;
import com.team2.pos.ui.common.Dialogs;
import com.team2.pos.ui.common.Money;
import com.team2.pos.ui.common.SimpleTextWatcher;
import com.team2.pos.ui.scanner.ScannerActivity;
import com.team2.pos.viewmodel.ProductViewModel;

import java.util.ArrayList;
import java.util.List;

/**
 * Add / edit one product (proposal 6.2).
 * Argument ARG_PRODUCT_ID: 0 = new product, otherwise the id of the product to edit.
 * The stock quantity can only be typed for a NEW product. Later changes go through Inventory
 * (Restock / Adjust) so that every change is written to the stock history.
 */
public class ProductEditFragment extends Fragment {

    public static final String ARG_PRODUCT_ID = "productId";

    private FragmentProductEditBinding b;
    private ProductViewModel vm;

    private long productId = 0;
    private Product existing;            // null while adding
    private boolean existingLoaded = false;
    private long categoryId = 0;
    private List<Category> categories = new ArrayList<>();

    private final ActivityResultLauncher<android.content.Intent> scanLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    b.etBarcode.setText(result.getData().getStringExtra(ScannerActivity.EXTRA_BARCODE));
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentProductEditBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        vm = new ViewModelProvider(this).get(ProductViewModel.class);
        productId = requireArguments().getLong(ARG_PRODUCT_ID, 0);

        boolean editing = productId != 0;
        b.btnDelete.setVisibility(editing ? View.VISIBLE : View.GONE);
        b.etStock.setEnabled(!editing); // see class comment
        b.tvStockHint.setText(editing ? R.string.stock_hint_edit : R.string.stock_hint_new);

        vm.getCategories().observe(getViewLifecycleOwner(), list -> {
            categories = list;
            showCategories();
        });
        if (editing) {
            vm.getProducts().observe(getViewLifecycleOwner(), this::loadExisting);
        }

        b.tilBarcode.setEndIconOnClickListener(v -> scanLauncher.launch(ScannerActivity.createIntent(requireContext())));
        b.btnNewCategory.setOnClickListener(v -> addCategory());
        b.btnSave.setOnClickListener(v -> save());
        b.btnDelete.setOnClickListener(v -> confirmDelete());

        Runnable margin = this::showMargin;
        b.etPrice.addTextChangedListener(new SimpleTextWatcher(margin));
        b.etCost.addTextChangedListener(new SimpleTextWatcher(margin));
    }

    // ------------------------------------------------------------ loading

    /** Fills the form once with the product being edited. */
    private void loadExisting(List<Product> products) {
        if (existingLoaded) return;
        for (Product p : products) {
            if (p.productId == productId) {
                existing = p;
                existingLoaded = true;
                b.etName.setText(p.name);
                b.etBarcode.setText(p.barcode);
                b.etPrice.setText(Money.formatInput(p.price));
                b.etCost.setText(Money.formatInput(p.cost));
                b.etStock.setText(String.valueOf(p.stockQty));
                b.etLowStock.setText(String.valueOf(p.lowStockLevel));
                categoryId = p.categoryId;
                showCategories();
                return;
            }
        }
    }

    private void showCategories() {
        List<String> names = new ArrayList<>();
        String selectedName = null;
        for (Category c : categories) {
            names.add(c.categoryName);
            if (c.categoryId == categoryId) selectedName = c.categoryName;
        }
        b.acCategory.setAdapter(new AllItemsAdapter(requireContext(), names));
        b.acCategory.setOnItemClickListener((parent, v, position, id) -> {
            String name = (String) parent.getItemAtPosition(position);
            for (Category c : categories) {
                if (c.categoryName.equals(name)) categoryId = c.categoryId;
            }
            b.tilCategory.setError(null);
        });
        if (selectedName != null) b.acCategory.setText(selectedName, false);
    }

    private void showMargin() {
        double price = Money.parse(String.valueOf(b.etPrice.getText()));
        double cost = Money.parse(String.valueOf(b.etCost.getText()));
        if (price > 0 && cost > 0) {
            double profit = price - cost;
            b.tvMargin.setText(getString(R.string.profit_per_item, Money.format(profit), profit / price * 100));
        } else {
            b.tvMargin.setText("");
        }
    }

    // ------------------------------------------------------------ actions

    private void addCategory() {
        Dialogs.promptText(requireContext(), R.string.new_category, R.string.field_category_name, name ->
                vm.saveCategory(name, new Callback<Category>() {
                    @Override
                    public void onSuccess(Category saved) {
                        categoryId = saved.categoryId; // select the new category right away
                        showCategories();
                    }

                    @Override
                    public void onError(String message) {
                        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
                    }
                }));
    }

    private void save() {
        clearErrors();
        String name = text(b.etName);
        String barcode = text(b.etBarcode);
        double price = Money.parse(text(b.etPrice));
        double cost = Money.parse(text(b.etCost));
        int stock = (int) Money.parse(text(b.etStock));
        int lowStock = (int) Money.parse(text(b.etLowStock));

        boolean valid = true;
        if (name.isEmpty()) valid = fail(b.tilName, R.string.error_required);
        if (barcode.isEmpty()) valid = fail(b.tilBarcode, R.string.error_required);
        if (categoryId == 0) valid = fail(b.tilCategory, R.string.error_pick_category);
        if (price <= 0) valid = fail(b.tilPrice, R.string.error_price);
        if (!valid) return;

        Product p = existing != null ? existing : new Product();
        p.productId = productId;
        p.name = name;
        p.barcode = barcode;
        p.categoryId = categoryId;
        p.price = price;
        p.cost = cost;
        p.lowStockLevel = lowStock;
        if (existing == null) p.stockQty = stock; // existing stock is changed in Inventory only

        b.btnSave.setEnabled(false);
        vm.save(p, new Callback<Product>() {
            @Override
            public void onSuccess(Product saved) {
                Toast.makeText(requireContext(), R.string.product_saved, Toast.LENGTH_SHORT).show();
                NavHostFragment.findNavController(ProductEditFragment.this).popBackStack();
            }

            @Override
            public void onError(String message) {
                b.btnSave.setEnabled(true);
                if (message.toLowerCase().contains("barcode")) b.tilBarcode.setError(message);
                else Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void confirmDelete() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.delete_product_title)
                .setMessage(getString(R.string.delete_product_message, existing == null ? "" : existing.name))
                .setPositiveButton(R.string.delete, (d, w) ->
                        vm.delete(productId, new Callback<Void>() {
                            @Override
                            public void onSuccess(Void result) {
                                Toast.makeText(requireContext(), R.string.product_deleted, Toast.LENGTH_SHORT).show();
                                NavHostFragment.findNavController(ProductEditFragment.this).popBackStack();
                            }

                            @Override
                            public void onError(String message) {
                                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
                            }
                        }))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    // ------------------------------------------------------------ helpers

    private void clearErrors() {
        b.tilName.setError(null);
        b.tilBarcode.setError(null);
        b.tilCategory.setError(null);
        b.tilPrice.setError(null);
    }

    private boolean fail(com.google.android.material.textfield.TextInputLayout til, int messageRes) {
        til.setError(getString(messageRes));
        return false;
    }

    private static String text(com.google.android.material.textfield.TextInputEditText et) {
        return String.valueOf(et.getText()).trim();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }

    /** Dropdown adapter that always lists ALL categories (the default one hides the others after a pick). */
    private static class AllItemsAdapter extends ArrayAdapter<String> {
        private final List<String> all;

        AllItemsAdapter(Context context, List<String> items) {
            super(context, android.R.layout.simple_dropdown_item_1line, new ArrayList<>(items));
            this.all = new ArrayList<>(items);
        }

        @NonNull
        @Override
        public Filter getFilter() {
            return new Filter() {
                @Override
                protected FilterResults performFiltering(CharSequence constraint) {
                    FilterResults r = new FilterResults();
                    r.values = all;
                    r.count = all.size();
                    return r;
                }

                @Override
                protected void publishResults(CharSequence constraint, FilterResults results) {
                    notifyDataSetChanged();
                }
            };
        }
    }
}
