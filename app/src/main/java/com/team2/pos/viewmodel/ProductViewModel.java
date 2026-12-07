package com.team2.pos.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.team2.pos.ServiceLocator;
import com.team2.pos.data.model.Category;
import com.team2.pos.data.model.Product;
import com.team2.pos.data.repository.Callback;

import java.util.List;

/** Products + categories for Checkout, the Products screen and the Product form. */
public class ProductViewModel extends ViewModel {

    public LiveData<List<Product>> getProducts() {
        return ServiceLocator.products().getAllProducts();
    }

    public LiveData<List<Category>> getCategories() {
        return ServiceLocator.products().getCategories();
    }

    public void save(Product product, Callback<Product> callback) {
        ServiceLocator.products().saveProduct(product, callback);
    }

    public void delete(long productId, Callback<Void> callback) {
        ServiceLocator.products().deleteProduct(productId, callback);
    }

    public void saveCategory(String name, Callback<Category> callback) {
        ServiceLocator.products().saveCategory(new Category(0, name.trim()), callback);
    }
}
