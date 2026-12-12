// Author: Chia Junior, Esseme Keren (Team 1) | Part: pdf
package com.team1.chiajunior_essemekeren;

import com.team1.mohammedhabilu_madahanelly.PdfWriter;

import com.team10.benogonoah_kouechiecalix_kufejesse_medjilenkuie.ProfitService;
import com.team2.steve.ProductDAO;
import com.team2.steve.TransactionDAO;
import com.team2.cindy.Product;
import com.team2.cindy.Transaction;
import com.team5.awamark_fozohroyce_kwalarvictory_immaculatefutela.StockService;
import com.team7.andelabissani_ayebebelinga_imaculadaadugu_bietekeclaude.ChartPanel;
import com.team8.tangwantracy_nchangprince.SummaryData;
import com.team8.baiyeako_eyongtarh.SummaryService;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/** Produces the PDF report (requirement 3): stock table, summary, charts and recent transactions. */
public class ReportService {
    private final ProductDAO productDAO;
    private final TransactionDAO transactionDAO;
    private final SummaryService summaryService;
    private final ProfitService profitService;

    private PdfWriter pdf;
    private double y;

    public ReportService(ProductDAO productDAO, TransactionDAO transactionDAO,
                         SummaryService summaryService, ProfitService profitService) {
        this.productDAO = productDAO;
        this.transactionDAO = transactionDAO;
        this.summaryService = summaryService;
        this.profitService = profitService;
    }

    private static String money(double v) {
        return String.format(Locale.US, "%,.2f", v);
    }

    private static String cut(String s, int max) {
        if (s == null) {
            return "";
        }
        return s.length() <= max ? s : s.substring(0, max - 1) + ".";
    }

    private void newPage() {
        pdf.newPage();
        y = 800;
    }

    private void ensure(double space) {
        if (y < 50 + space) {
            newPage();
        }
    }

    public void generate(File out, String generatedBy) throws IOException {
        pdf = new PdfWriter();
        SummaryData s = summaryService.compute();

        // ---- Page 1: stock table ----
        newPage();
        pdf.text(40, y, 20, true, "Warehouse Report");
        y -= 18;
        String when = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        pdf.text(40, y, 10, false, "Generated: " + when + "   By: " + generatedBy);
        y -= 30;
        pdf.text(40, y, 14, true, "Current stock");
        y -= 20;
        stockHeader();
        for (Product p : productDAO.findAll()) {
            ensure(16);
            if (y == 800) {
                stockHeader();
            }
            pdf.text(40, y, 9, false, cut(p.getName(), 34));
            pdf.text(230, y, 9, false, cut(p.getCategory(), 16));
            pdf.text(340, y, 9, p.getQuantity() <= StockService.LOW_STOCK_LIMIT,
                    String.valueOf(p.getQuantity()) + (p.getQuantity() <= StockService.LOW_STOCK_LIMIT ? " LOW" : ""));
            pdf.text(400, y, 9, false, money(p.getCostPrice()));
            pdf.text(450, y, 9, false, money(p.getPrice()));
            pdf.text(500, y, 9, false, money(p.getQuantity() * p.getPrice()));
            y -= 14;
        }

        // ---- Summary page with charts ----
        newPage();
        pdf.text(40, y, 16, true, "Summary and profit");
        y -= 26;
        String[] labels = {"Revenue (sales)", "Profit", "Profit margin", "Units sold", "Number of sales",
            "Restock spending", "Stock value (cost)", "Stock value (retail)", "Products running low"};
        String[] values = {money(s.revenue), money(profitService.totalProfit()),
            String.format(Locale.US, "%.1f%%", profitService.marginPercent()), String.valueOf(s.unitsSold),
            String.valueOf(s.salesCount), money(s.restockCost), money(s.stockValueCost),
            money(s.stockValueRetail), String.valueOf(s.lowStockCount)};
        for (int i = 0; i < labels.length; i++) {
            pdf.text(40, y, 11, false, labels[i]);
            pdf.text(230, y, 11, true, values[i]);
            y -= 17;
        }
        ChartPanel c1 = new ChartPanel("Stock by category (units)", ChartPanel.Type.PIE);
        c1.setData(s.stockByCategory);
        ChartPanel c2 = new ChartPanel("Revenue by category", ChartPanel.Type.BAR);
        c2.setData(s.revenueByCategory);
        ChartPanel c3 = new ChartPanel("Revenue by day", ChartPanel.Type.BAR);
        c3.setData(s.revenueByDay);
        ChartPanel c4 = new ChartPanel("Profit by product", ChartPanel.Type.BAR);
        c4.setData(profitService.profitByProduct());
        double w = 255;
        double h = 174;
        pdf.image(c1.toImage(500, 340), 40, 400, w, h);
        pdf.image(c2.toImage(500, 340), 300, 400, w, h);
        pdf.image(c3.toImage(500, 340), 40, 200, w, h);
        pdf.image(c4.toImage(500, 340), 300, 200, w, h);

        // ---- Recent transactions ----
        newPage();
        pdf.text(40, y, 14, true, "Recent transactions (last 40)");
        y -= 22;
        txHeader();
        List<Transaction> all = transactionDAO.findAll();
        for (int i = 0; i < all.size() && i < 40; i++) {
            ensure(16);
            if (y == 800) {
                txHeader();
            }
            Transaction t = all.get(i);
            pdf.text(40, y, 9, false, t.getCreatedAt());
            pdf.text(135, y, 9, false, t.getType());
            pdf.text(190, y, 9, false, cut(t.getProductName(), 30));
            pdf.text(350, y, 9, false, String.valueOf(t.getQuantity()));
            pdf.text(390, y, 9, false, money(t.getTotal()));
            pdf.text(470, y, 9, false, cut(t.getUsername(), 14));
            y -= 14;
        }
        pdf.save(out);
    }

    private void stockHeader() {
        pdf.text(40, y, 9, true, "Product");
        pdf.text(230, y, 9, true, "Category");
        pdf.text(340, y, 9, true, "Qty");
        pdf.text(400, y, 9, true, "Cost");
        pdf.text(450, y, 9, true, "Price");
        pdf.text(500, y, 9, true, "Value");
        y -= 5;
        pdf.line(40, y, 555, y);
        y -= 13;
    }

    private void txHeader() {
        pdf.text(40, y, 9, true, "Date");
        pdf.text(135, y, 9, true, "Type");
        pdf.text(190, y, 9, true, "Product");
        pdf.text(350, y, 9, true, "Qty");
        pdf.text(390, y, 9, true, "Total");
        pdf.text(470, y, 9, true, "User");
        y -= 5;
        pdf.line(40, y, 555, y);
        y -= 13;
    }
}
