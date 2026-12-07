package com.team2.pos.ui.checkout;

import android.app.Activity;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import com.team2.pos.R;
import com.team2.pos.data.model.Product;
import com.team2.pos.databinding.FragmentCheckoutBinding;
import com.team2.pos.ui.common.CategoryChips;
import com.team2.pos.ui.common.Money;
import com.team2.pos.ui.common.ProductFilter;
import com.team2.pos.ui.common.ProductTileAdapter;
import com.team2.pos.ui.common.SimpleTextWatcher;
import com.team2.pos.ui.scanner.ScannerActivity;
import com.team2.pos.viewmodel.CartTotals;
import com.team2.pos.viewmodel.CartViewModel;
import com.team2.pos.viewmodel.ProductViewModel;

import java.util.ArrayList;
import java.util.List;

/**
 * The main cashier screen (proposal 6.3).
 *  - Phones : product grid + bottom bar "View order" (opens CartSheetFragment).
 *  - Tablets: product grid on the left, order panel always visible on the right (binding.cartPanel != null).
 */
public class CheckoutFragment extends Fragment {

    private static final int TABLET_PANEL_WIDTH_DP = 380;
    private static final int TILE_WIDTH_DP = 160;

    private FragmentCheckoutBinding binding;
    private CartViewModel cartVm;
    private ProductTileAdapter adapter;

    private List<Product> allProducts = new ArrayList<>();
    private long selectedCategoryId = 0; // 0 = All

    private final ActivityResultLauncher<android.content.Intent> scanLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    String code = result.getData().getStringExtra(ScannerActivity.EXTRA_BARCODE);
                    if (code != null) cartVm.addByBarcode(code);
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentCheckoutBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // The cart belongs to the Activity so it survives switching tabs.
        cartVm = new ViewModelProvider(requireActivity()).get(CartViewModel.class);
        ProductViewModel productVm = new ViewModelProvider(this).get(ProductViewModel.class);
        boolean tablet = binding.cartPanel != null;

        setUpProductGrid(tablet);
        setUpSearch();

        productVm.getProducts().observe(getViewLifecycleOwner(), products -> {
            allProducts = products;
            applyFilter();
        });
        productVm.getCategories().observe(getViewLifecycleOwner(), categories ->
                CategoryChips.bind(binding.chipCategories, categories, selectedCategoryId, id -> {
                    selectedCategoryId = id;
                    applyFilter();
                }));

        // quantity badges + tip banner follow the cart
        cartVm.getItems().observe(getViewLifecycleOwner(), items -> {
            adapter.refreshBadges();
            if (binding.tvCheckoutTip != null) {
                binding.tvCheckoutTip.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
            }
        });

        if (tablet) {
            new CartPanel(binding.cartPanel, getViewLifecycleOwner(), cartVm,
                    () -> PaymentFlow.start(requireActivity(), cartVm, () -> { }));
        } else {
            setUpBottomBar();
        }

        cartVm.getMessage().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
                cartVm.consumeMessage();
            }
        });

        binding.btnScan.setOnClickListener(v ->
                scanLauncher.launch(ScannerActivity.createIntent(requireContext())));
    }

    // ------------------------------------------------------------ product grid + search

    private void setUpProductGrid(boolean tablet) {
        adapter = new ProductTileAdapter(new ProductTileAdapter.Listener() {
            @Override
            public void onProductClick(Product product) {
                cartVm.addProduct(product);
            }

            @Override
            public int quantityInCart(long productId) {
                return cartVm.getQuantityInCart(productId);
            }
        });
        int widthDp = getResources().getConfiguration().screenWidthDp;
        int available = tablet ? widthDp - TABLET_PANEL_WIDTH_DP : widthDp;
        int columns = Math.max(2, available / TILE_WIDTH_DP);
        binding.rvProducts.setLayoutManager(new GridLayoutManager(requireContext(), columns));
        binding.rvProducts.setAdapter(adapter);
    }

    private void setUpSearch() {
        binding.etSearch.addTextChangedListener(new SimpleTextWatcher(this::applyFilter));

        // Enter / search key (also what a USB or Bluetooth barcode scanner sends after the digits):
        //   exact barcode -> add it;  only one match -> add it;  otherwise keep the list filtered.
        binding.etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId != EditorInfo.IME_ACTION_SEARCH && actionId != EditorInfo.IME_ACTION_DONE) {
                return false;
            }
            String text = String.valueOf(binding.etSearch.getText()).trim();
            if (text.isEmpty()) return true;

            for (Product p : allProducts) {
                if (p.barcode.equals(text)) {
                    cartVm.addProduct(p);
                    binding.etSearch.setText("");
                    return true;
                }
            }
            List<Product> matches = ProductFilter.apply(allProducts, text, 0);
            if (matches.size() == 1) {
                cartVm.addProduct(matches.get(0));
                binding.etSearch.setText("");
            } else if (matches.isEmpty()) {
                Toast.makeText(requireContext(), R.string.product_not_found, Toast.LENGTH_SHORT).show();
            }
            return true;
        });
    }

    private void applyFilter() {
        List<Product> shown = ProductFilter.apply(allProducts,
                String.valueOf(binding.etSearch.getText()), selectedCategoryId);
        adapter.setItems(shown);
        binding.tvNoResults.setVisibility(shown.isEmpty() ? View.VISIBLE : View.GONE);
    }

    // ------------------------------------------------------------ phone bottom bar

    private void setUpBottomBar() {
        cartVm.getTotals().observe(getViewLifecycleOwner(), this::showBar);
        binding.btnViewOrder.setOnClickListener(v ->
                new CartSheetFragment().show(getChildFragmentManager(), "cart"));
    }

    private void showBar(CartTotals totals) {
        int pieces = cartVm.getPieceCount();
        binding.tvCartCount.setText(pieces == 0
                ? getString(R.string.cart_bar_empty)
                : getResources().getQuantityString(R.plurals.items_count, pieces, pieces));
        binding.tvCartTotal.setText(Money.format(totals.total));
        binding.btnViewOrder.setEnabled(pieces > 0);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
