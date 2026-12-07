package com.team2.pos.ui.products;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.team2.pos.R;
import com.team2.pos.data.model.Category;
import com.team2.pos.data.model.Product;
import com.team2.pos.databinding.FragmentProductsBinding;
import com.team2.pos.ui.common.CategoryChips;
import com.team2.pos.ui.common.ProductFilter;
import com.team2.pos.ui.common.ProductRowAdapter;
import com.team2.pos.ui.common.SimpleTextWatcher;
import com.team2.pos.viewmodel.ProductViewModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Product list for the admin (proposal 6.2): search, filter by category, tap a row to edit, button to add.
 * The add/edit form is ProductEditFragment.
 */
public class ProductsFragment extends Fragment {

    private FragmentProductsBinding binding;
    private ProductRowAdapter adapter;
    private List<Product> allProducts = new ArrayList<>();
    private long selectedCategoryId = 0; // 0 = All

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentProductsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ProductViewModel vm = new ViewModelProvider(this).get(ProductViewModel.class);

        adapter = new ProductRowAdapter(product -> openForm(product.productId));
        binding.rvProducts.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvProducts.setAdapter(adapter);

        binding.fabAdd.setOnClickListener(v -> openForm(0));
        binding.etSearch.addTextChangedListener(new SimpleTextWatcher(this::applyFilter));

        vm.getProducts().observe(getViewLifecycleOwner(), products -> {
            allProducts = products;
            applyFilter();
        });
        vm.getCategories().observe(getViewLifecycleOwner(), categories -> {
            Map<Long, String> names = new HashMap<>();
            for (Category c : categories) names.put(c.categoryId, c.categoryName);
            adapter.setCategoryNames(names);
            CategoryChips.bind(binding.chipCategories, categories, selectedCategoryId, id -> {
                selectedCategoryId = id;
                applyFilter();
            });
        });
    }

    private void applyFilter() {
        List<Product> shown = ProductFilter.apply(allProducts,
                String.valueOf(binding.etSearch.getText()), selectedCategoryId);
        adapter.setItems(shown);
        binding.tvEmpty.setVisibility(shown.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /** @param productId 0 = new product */
    private void openForm(long productId) {
        Bundle args = new Bundle();
        args.putLong(ProductEditFragment.ARG_PRODUCT_ID, productId);
        NavHostFragment.findNavController(this).navigate(R.id.productEditFragment, args);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
