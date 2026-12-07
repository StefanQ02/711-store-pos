package com.team2.pos.data.fake;

import androidx.lifecycle.LiveData;

import com.team2.pos.data.model.Category;
import com.team2.pos.data.model.Product;
import com.team2.pos.data.model.TransactionItem;
import com.team2.pos.data.repository.Callback;
import com.team2.pos.data.repository.ProductRepository;

import java.util.ArrayList;
import java.util.List;

/** Fake of ProductRepository. */
public class FakeProductRepository implements ProductRepository {

    private final FakeStore store = FakeStore.INSTANCE;

    @Override
    public LiveData<List<Product>> getAllProducts() {
        return store.products;
    }

    @Override
    public LiveData<List<Category>> getCategories() {
        return store.categories;
    }

    @Override
    public void findByBarcode(String barcode, Callback<Product> callback) {
        for (Product p : store.productsCopy()) {
            if (p.barcode.equals(barcode)) {
                callback.onSuccess(p);
                return;
            }
        }
        callback.onError("Product not found");
    }

    @Override
    public void saveProduct(Product product, Callback<Product> callback) {
        List<Product> all = store.productsCopy();
        for (Product other : all) {
            if (other.productId != product.productId && other.barcode.equals(product.barcode)) {
                callback.onError("Barcode already used by " + other.name);
                return;
            }
        }
        if (product.productId == 0) {
            product.productId = store.nextProductId++;
            all.add(product);
        } else {
            for (int i = 0; i < all.size(); i++) {
                if (all.get(i).productId == product.productId) {
                    all.set(i, product);
                }
            }
        }
        all.sort((a, b) -> a.name.compareToIgnoreCase(b.name));
        store.products.setValue(all);
        callback.onSuccess(product);
    }

    @Override
    public void deleteProduct(long productId, Callback<Void> callback) {
        for (TransactionItem item : store.transactionItems) {
            if (item.productId == productId) {
                callback.onError("This product has sales history and cannot be deleted");
                return;
            }
        }
        List<Product> all = store.productsCopy();
        all.removeIf(p -> p.productId == productId);
        store.products.setValue(all);
        callback.onSuccess(null);
    }

    @Override
    public void saveCategory(Category category, Callback<Category> callback) {
        List<Category> all = new ArrayList<>(store.categories.getValue());
        for (Category c : all) {
            if (c.categoryName.equalsIgnoreCase(category.categoryName)) {
                callback.onError("Category already exists");
                return;
            }
        }
        if (category.categoryId == 0) {
            category.categoryId = store.nextCategoryId++;
            all.add(category);
        }
        all.sort((a, b) -> a.categoryName.compareToIgnoreCase(b.categoryName));
        store.categories.setValue(all);
        callback.onSuccess(category);
    }
}
