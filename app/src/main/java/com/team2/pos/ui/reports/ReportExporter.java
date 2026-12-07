package com.team2.pos.ui.reports;

import com.team2.pos.data.model.CashierSales;
import com.team2.pos.data.model.CategorySales;
import com.team2.pos.data.model.ProductSales;
import com.team2.pos.data.model.SalesSummary;
import com.team2.pos.ui.common.Money;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Turns the loaded report into plain text (for PDF) or CSV (for Excel). Proposal 6.6: "Export reports as PDF or CSV". */
public final class ReportExporter {

    private ReportExporter() {}

    /** Everything the report screen currently shows. */
    public static class Data {
        public String periodLabel;
        public SalesSummary summary;
        public List<ProductSales> bestSellers;
        public List<CategorySales> byCategory;
        public List<CashierSales> byCashier;
        public double expectedCash;
        public Double countedCash; // null when the cashier did not type the counted cash
    }

    public static String toText(Data d) {
        StringBuilder sb = new StringBuilder();
        sb.append("7/11 STORE POS - SALES REPORT\n");
        sb.append("Period    : ").append(d.periodLabel).append('\n');
        sb.append("Generated : ").append(now()).append("\n\n");

        sb.append("SUMMARY\n");
        sb.append(line("Total sales", Money.formatPlain(d.summary.totalSales)));
        sb.append(line("Transactions", String.valueOf(d.summary.transactionCount)));
        sb.append(line("Average sale", Money.formatPlain(d.summary.averageSale())));
        sb.append(line("Cash", Money.formatPlain(d.summary.cashSales)));
        sb.append(line("E-wallet", Money.formatPlain(d.summary.eWalletSales)));
        sb.append(line("VAT collected", Money.formatPlain(d.summary.totalVat)));
        sb.append(line("Discounts given", Money.formatPlain(d.summary.totalDiscount)));

        sb.append("\nBEST SELLERS\n");
        int rank = 1;
        for (ProductSales p : d.bestSellers) {
            sb.append(line(rank++ + ". " + p.productName, p.quantitySold + " pcs  " + Money.formatPlain(p.revenue)));
        }
        sb.append("\nSALES BY CATEGORY\n");
        for (CategorySales c : d.byCategory) {
            sb.append(line(c.categoryName, Money.formatPlain(c.revenue)));
        }
        sb.append("\nSALES PER CASHIER\n");
        for (CashierSales c : d.byCashier) {
            sb.append(line(c.cashierName + " (" + c.transactionCount + ")", Money.formatPlain(c.total)));
        }

        sb.append("\nCASH DRAWER\n");
        sb.append(line("Expected cash", Money.formatPlain(d.expectedCash)));
        if (d.countedCash != null) {
            sb.append(line("Counted cash", Money.formatPlain(d.countedCash)));
            sb.append(line("Difference", Money.formatPlain(d.countedCash - d.expectedCash)));
        }
        return sb.toString();
    }

    public static String toCsv(Data d) {
        StringBuilder sb = new StringBuilder();
        sb.append("Report,7/11 Store POS sales report\n");
        sb.append("Period,").append(csv(d.periodLabel)).append('\n');
        sb.append("Generated,").append(now()).append("\n\n");

        sb.append("Summary,Value\n");
        sb.append("Total sales,").append(num(d.summary.totalSales)).append('\n');
        sb.append("Transactions,").append(d.summary.transactionCount).append('\n');
        sb.append("Average sale,").append(num(d.summary.averageSale())).append('\n');
        sb.append("Cash sales,").append(num(d.summary.cashSales)).append('\n');
        sb.append("E-wallet sales,").append(num(d.summary.eWalletSales)).append('\n');
        sb.append("VAT collected,").append(num(d.summary.totalVat)).append('\n');
        sb.append("Discounts given,").append(num(d.summary.totalDiscount)).append("\n\n");

        sb.append("Best sellers,Quantity,Revenue\n");
        for (ProductSales p : d.bestSellers) {
            sb.append(csv(p.productName)).append(',').append(p.quantitySold).append(',').append(num(p.revenue)).append('\n');
        }
        sb.append("\nCategory,Revenue\n");
        for (CategorySales c : d.byCategory) {
            sb.append(csv(c.categoryName)).append(',').append(num(c.revenue)).append('\n');
        }
        sb.append("\nCashier,Transactions,Total\n");
        for (CashierSales c : d.byCashier) {
            sb.append(csv(c.cashierName)).append(',').append(c.transactionCount).append(',').append(num(c.total)).append('\n');
        }
        sb.append("\nCash drawer,Value\n");
        sb.append("Expected cash,").append(num(d.expectedCash)).append('\n');
        if (d.countedCash != null) {
            sb.append("Counted cash,").append(num(d.countedCash)).append('\n');
            sb.append("Difference,").append(num(d.countedCash - d.expectedCash)).append('\n');
        }
        return sb.toString();
    }

    // ---------- helpers ----------

    private static String line(String left, String right) {
        int spaces = Math.max(1, 46 - left.length() - right.length());
        StringBuilder sb = new StringBuilder("  ").append(left);
        for (int i = 0; i < spaces; i++) sb.append(' ');
        return sb.append(right).append('\n').toString();
    }

    private static String now() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date());
    }

    private static String num(double v) {
        return String.format(Locale.US, "%.2f", v);
    }

    /** Wraps text in quotes when it contains a comma or quote, so Excel keeps one column. */
    private static String csv(String s) {
        if (s.contains(",") || s.contains("\"")) return "\"" + s.replace("\"", "\"\"") + "\"";
        return s;
    }
}
