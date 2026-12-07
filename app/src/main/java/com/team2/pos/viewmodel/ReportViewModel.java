package com.team2.pos.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.team2.pos.ServiceLocator;
import com.team2.pos.data.model.CashierSales;
import com.team2.pos.data.model.CategorySales;
import com.team2.pos.data.model.ProductSales;
import com.team2.pos.data.model.SalesSummary;
import com.team2.pos.data.repository.Callback;
import com.team2.pos.data.repository.ReportRepository;

import java.util.ArrayList;
import java.util.List;

/** Reports screen (proposal 6.6). Picks a period, then loads the four report queries for it. */
public class ReportViewModel extends ViewModel {

    private static final int BEST_SELLER_LIMIT = 5;

    private final MutableLiveData<ReportPeriod> period = new MutableLiveData<>(ReportPeriod.TODAY);
    private final MutableLiveData<SalesSummary> summary = new MutableLiveData<>(new SalesSummary());
    private final MutableLiveData<List<ProductSales>> bestSellers = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<CategorySales>> byCategory = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<CashierSales>> byCashier = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<String> error = new MutableLiveData<>();

    public LiveData<ReportPeriod> getPeriod() { return period; }

    public LiveData<SalesSummary> getSummary() { return summary; }

    public LiveData<List<ProductSales>> getBestSellers() { return bestSellers; }

    public LiveData<List<CategorySales>> getByCategory() { return byCategory; }

    public LiveData<List<CashierSales>> getByCashier() { return byCashier; }

    public LiveData<String> getError() { return error; }

    public void consumeError() { error.setValue(null); }

    public void setPeriod(ReportPeriod newPeriod) {
        period.setValue(newPeriod);
        load();
    }

    /** (Re)load everything for the current period. Called when the screen opens and when the period changes. */
    public void load() {
        ReportPeriod p = period.getValue();
        long from = p.fromMillis();
        long to = p.toMillis();
        ReportRepository repo = ServiceLocator.reports();

        repo.getSalesSummary(from, to, new Callback<SalesSummary>() {
            @Override
            public void onSuccess(SalesSummary result) { summary.setValue(result); }

            @Override
            public void onError(String message) { error.setValue(message); }
        });
        repo.getBestSellers(from, to, BEST_SELLER_LIMIT, new Callback<List<ProductSales>>() {
            @Override
            public void onSuccess(List<ProductSales> result) { bestSellers.setValue(result); }

            @Override
            public void onError(String message) { error.setValue(message); }
        });
        repo.getSalesByCategory(from, to, new Callback<List<CategorySales>>() {
            @Override
            public void onSuccess(List<CategorySales> result) { byCategory.setValue(result); }

            @Override
            public void onError(String message) { error.setValue(message); }
        });
        repo.getSalesByCashier(from, to, new Callback<List<CashierSales>>() {
            @Override
            public void onSuccess(List<CashierSales> result) { byCashier.setValue(result); }

            @Override
            public void onError(String message) { error.setValue(message); }
        });
    }
}
