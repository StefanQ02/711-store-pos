package com.team2.pos.ui.reports;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.team2.pos.R;
import com.team2.pos.data.model.CashierSales;
import com.team2.pos.data.model.CategorySales;
import com.team2.pos.data.model.ProductSales;
import com.team2.pos.data.model.SalesSummary;
import com.team2.pos.databinding.FragmentReportsBinding;
import com.team2.pos.databinding.ItemReportBarBinding;
import com.team2.pos.ui.common.Files;
import com.team2.pos.ui.common.Money;
import com.team2.pos.ui.common.SimpleTextWatcher;
import com.team2.pos.viewmodel.ReportPeriod;
import com.team2.pos.viewmodel.ReportViewModel;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Reports and end-of-day cash check (proposal 6.6). All numbers come from ReportViewModel -> ReportRepository. */
public class ReportsFragment extends Fragment {

    private FragmentReportsBinding b;
    private ReportViewModel vm;

    private SalesSummary summary = new SalesSummary();
    private List<ProductSales> bestSellers = new ArrayList<>();
    private List<CategorySales> byCategory = new ArrayList<>();
    private List<CashierSales> byCashier = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentReportsBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        vm = new ViewModelProvider(this).get(ReportViewModel.class);

        b.togglePeriod.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            if (checkedId == R.id.btnToday) vm.setPeriod(ReportPeriod.TODAY);
            else if (checkedId == R.id.btnWeek) vm.setPeriod(ReportPeriod.THIS_WEEK);
            else vm.setPeriod(ReportPeriod.THIS_MONTH);
        });

        vm.getSummary().observe(getViewLifecycleOwner(), s -> {
            summary = s;
            showSummary();
            showCashCheck();
        });
        vm.getBestSellers().observe(getViewLifecycleOwner(), rows -> {
            bestSellers = rows;
            List<BarRow> bars = new ArrayList<>();
            for (ProductSales p : rows) {
                bars.add(new BarRow(p.productName, getString(R.string.pcs_sold, p.quantitySold), p.quantitySold));
            }
            fillBars(b.llBestSellers, bars);
        });
        vm.getByCategory().observe(getViewLifecycleOwner(), rows -> {
            byCategory = rows;
            List<BarRow> bars = new ArrayList<>();
            for (CategorySales c : rows) bars.add(new BarRow(c.categoryName, Money.format(c.revenue), c.revenue));
            fillBars(b.llCategory, bars);
        });
        vm.getByCashier().observe(getViewLifecycleOwner(), rows -> {
            byCashier = rows;
            List<BarRow> bars = new ArrayList<>();
            for (CashierSales c : rows) {
                bars.add(new BarRow(getString(R.string.cashier_row, c.cashierName, c.transactionCount),
                        Money.format(c.total), c.total));
            }
            fillBars(b.llCashier, bars);
        });
        vm.getError().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show();
                vm.consumeError();
            }
        });

        Runnable recalc = this::showCashCheck;
        b.etStartingCash.addTextChangedListener(new SimpleTextWatcher(recalc));
        b.etCountedCash.addTextChangedListener(new SimpleTextWatcher(recalc));
        b.btnExport.setOnClickListener(v -> chooseExport());

        vm.load(); // (re)load every time the screen opens so it is never stale
    }

    // ------------------------------------------------------------ summary + cash check

    private void showSummary() {
        b.tvTotalSales.setText(Money.format(summary.totalSales));
        b.tvTxnCount.setText(String.valueOf(summary.transactionCount));
        b.tvAverage.setText(Money.format(summary.averageSale()));
        b.tvCashSales.setText(Money.format(summary.cashSales));
        b.tvEwalletSales.setText(Money.format(summary.eWalletSales));
    }

    private double expectedCash() {
        return Money.parse(String.valueOf(b.etStartingCash.getText())) + summary.cashSales;
    }

    /** Expected cash = starting cash + cash sales. Compared with what the cashier counted in the drawer. */
    private void showCashCheck() {
        double expected = expectedCash();
        b.tvExpectedCash.setText(getString(R.string.expected_cash, Money.format(expected)));

        String counted = String.valueOf(b.etCountedCash.getText()).trim();
        if (counted.isEmpty()) {
            b.tvCashDifference.setText("");
            return;
        }
        double diff = Money.parse(counted) - expected;
        int color;
        String text;
        if (Math.abs(diff) < 0.005) {
            text = getString(R.string.cash_balanced);
            color = R.color.brand_green;
        } else if (diff > 0) {
            text = getString(R.string.cash_over, Money.format(diff));
            color = R.color.stock_low;
        } else {
            text = getString(R.string.cash_short, Money.format(-diff));
            color = R.color.brand_red;
        }
        b.tvCashDifference.setText(text);
        b.tvCashDifference.setTextColor(ContextCompat.getColor(requireContext(), color));
    }

    // ------------------------------------------------------------ bar lists

    private static class BarRow {
        final String label;
        final String valueText;
        final double amount;

        BarRow(String label, String valueText, double amount) {
            this.label = label;
            this.valueText = valueText;
            this.amount = amount;
        }
    }

    /** One row per entry; the bar length is relative to the biggest value. */
    private void fillBars(LinearLayout container, List<BarRow> rows) {
        container.removeAllViews();
        if (rows.isEmpty()) {
            TextView none = new TextView(requireContext());
            none.setText(R.string.no_data);
            none.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
            container.addView(none);
            return;
        }
        double max = 0;
        for (BarRow r : rows) max = Math.max(max, r.amount);
        for (BarRow r : rows) {
            ItemReportBarBinding row = ItemReportBarBinding.inflate(getLayoutInflater(), container, false);
            row.tvLabel.setText(r.label);
            row.tvValue.setText(r.valueText);
            row.bar.setProgress(max <= 0 ? 0 : (int) Math.round(r.amount / max * 100));
            container.addView(row.getRoot());
        }
    }

    // ------------------------------------------------------------ export

    private void chooseExport() {
        String[] options = {getString(R.string.export_pdf), getString(R.string.export_csv)};
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.export_report)
                .setItems(options, (d, which) -> export(which == 0))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void export(boolean pdf) {
        ReportExporter.Data data = new ReportExporter.Data();
        ReportPeriod period = vm.getPeriod().getValue();
        data.periodLabel = period == null ? "" : period.label;
        data.summary = summary;
        data.bestSellers = bestSellers;
        data.byCategory = byCategory;
        data.byCashier = byCashier;
        data.expectedCash = expectedCash();
        String counted = String.valueOf(b.etCountedCash.getText()).trim();
        data.countedCash = counted.isEmpty() ? null : Money.parse(counted);

        try {
            if (pdf) {
                Files.share(requireContext(),
                        Files.writePdf(requireContext(), "sales-report.pdf", ReportExporter.toText(data), true),
                        "application/pdf");
            } else {
                Files.share(requireContext(),
                        Files.writeText(requireContext(), "sales-report.csv", ReportExporter.toCsv(data)),
                        "text/csv");
            }
        } catch (IOException e) {
            Toast.makeText(requireContext(), R.string.export_failed, Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
