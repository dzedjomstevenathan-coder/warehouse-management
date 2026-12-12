// Author: (members to be added) (Team 13) | Part: tests
package com.team13.members_to_add;

import com.team11.mballandzana.AppContext;
import com.team2.diabel.Database;
import com.team2.cindy.Product;
import com.team2.cindy.Transaction;
import com.team2.cindy.User;
import com.team7.andelabissani_ayebebelinga_imaculadaadugu_bietekeclaude.ChartPanel;
import com.team8.tangwantracy_nchangprince.SummaryData;
import java.io.File;
import java.util.List;

/**
 * Quick automatic check of the whole backend (no windows needed).
 * Uses a temporary database file, so your real data is never touched.
 * Run with test.bat (Windows) or ./test.sh (Linux/Mac).
 */
public class SelfTest {
    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, boolean ok) {
        if (ok) {
            passed++;
            System.out.println("  PASS  " + name);
        } else {
            failed++;
            System.out.println("  FAIL  " + name);
        }
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        File tmp = File.createTempFile("wh_test", ".db");
        tmp.deleteOnExit();
        AppContext.init();                    // normal start-up (creates / opens the real db)
        Database.init(tmp.getAbsolutePath()); // ...then switch to a clean temporary db
        com.team2.diabel.SampleData.seedIfEmpty(AppContext.userDAO, AppContext.productDAO,
                AppContext.transactionDAO);

        System.out.println("== Login and roles ==");
        check("wrong password refused", AppContext.auth.login("admin", "nope") == null);
        check("staff can log in", AppContext.auth.login("staff", "staff123") != null);
        check("staff is not admin", !AppContext.auth.isAdmin());
        boolean refused = false;
        try {
            AppContext.staff.add("x", "X", "", User.STAFF, "pass1234");
        } catch (SecurityException e) {
            refused = true;
        }
        check("staff cannot add staff", refused);
        check("admin can log in", AppContext.auth.login("admin", "admin123") != null);
        check("admin is admin", AppContext.auth.isAdmin());
        AppContext.staff.add("newguy", "New Guy", "123", User.STAFF, "secret1");
        check("admin can add staff", AppContext.userDAO.findByUsername("newguy") != null);

        System.out.println("== Search ==");
        check("search is case-insensitive", AppContext.search.search("WINE").size() == 3);
        check("search by category filter", AppContext.search.search("", "Water", null).size() == 2);
        check("low stock search", AppContext.search.findLowStock(10).size() == 3);

        System.out.println("== Stock input, sell, restock ==");
        Product p = AppContext.stock.addProduct(new Product(0, "Test Cola", "Soft drink", 20, 1.0, 2.0), "admin");
        check("new product gets an id", p.getId() > 0);
        AppContext.stock.sell(p.getId(), 5, "admin");
        check("sell reduces stock", AppContext.productDAO.findById(p.getId()).getQuantity() == 15);
        AppContext.stock.restock(p.getId(), 10, "admin");
        check("restock increases stock", AppContext.productDAO.findById(p.getId()).getQuantity() == 25);
        boolean overSell = false;
        try {
            AppContext.stock.sell(p.getId(), 999, "admin");
        } catch (IllegalArgumentException e) {
            overSell = true;
        }
        check("cannot sell more than in stock", overSell);

        System.out.println("== History, summary, profit ==");
        List<Transaction> sales = AppContext.history.filter("SALE", "Test Cola");
        check("sale recorded in history", sales.size() == 1 && sales.get(0).getQuantity() == 5);
        check("profit of that sale is 5.00", Math.abs(sales.get(0).getProfit() - 5.0) < 0.001);
        SummaryData s = AppContext.summary.compute();
        check("summary has revenue", s.revenue > 0);
        check("profit is positive", AppContext.profit.totalProfit() > 0);
        check("stock by category filled", !s.stockByCategory.isEmpty());

        System.out.println("== Charts and PDF ==");
        ChartPanel pie = new ChartPanel("t", ChartPanel.Type.PIE);
        pie.setData(s.stockByCategory);
        check("pie chart renders to image", pie.toImage(300, 200).getWidth() == 300);
        File pdf = File.createTempFile("wh_report", ".pdf");
        pdf.deleteOnExit();
        AppContext.report.generate(pdf, "test");
        check("PDF created", pdf.length() > 2000);
        File out = new File("test_report.pdf");
        AppContext.report.generate(out, "test");
        System.out.println("  (sample PDF saved as test_report.pdf)");

        System.out.println("== Connection mode ==");
        check("connection mode known", AppContext.connection.getMode() != null);

        System.out.println();
        System.out.println("RESULT: " + passed + " passed, " + failed + " failed");
        System.exit(failed == 0 ? 0 : 1);
    }
}
