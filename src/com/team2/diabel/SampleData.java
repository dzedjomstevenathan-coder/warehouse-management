// Author: Mohammed Diabel (Team 2) | Part: database
package com.team2.diabel;

import com.team2.steve.ProductDAO;
import com.team2.steve.TransactionDAO;
import com.team2.steve.UserDAO;
import com.team2.cindy.Product;
import com.team2.cindy.Transaction;
import com.team2.cindy.User;
import com.team6.mifongnoel_mbitaserge.PasswordUtil;
import java.time.LocalDate;
import java.util.List;
import java.util.Random;

/** Fills an EMPTY database with demo data so the app is never blank on first run. */
public class SampleData {

    public static void seedIfEmpty(UserDAO users, ProductDAO products, TransactionDAO transactions) {
        if (users.findAll().isEmpty()) {
            users.save(new User(0, "admin", PasswordUtil.hash("admin123"), "Administrator", "", User.ADMIN));
            users.save(new User(0, "staff", PasswordUtil.hash("staff123"), "Warehouse Staff", "", User.STAFF));
        }
        if (!products.findAll().isEmpty()) {
            return;
        }
        String[][] items = {
            {"Coca-Cola 50cl", "Soft drink", "120", "0.80", "1.50"},
            {"Fanta Orange 50cl", "Soft drink", "8", "0.80", "1.50"},
            {"Sprite 50cl", "Soft drink", "60", "0.80", "1.50"},
            {"Red Wine Merlot", "Wine", "40", "7.00", "12.00"},
            {"White Wine Chardonnay", "Wine", "5", "8.00", "14.00"},
            {"Rose Wine", "Wine", "22", "6.50", "11.00"},
            {"Mineral Water 1.5L", "Water", "300", "0.40", "0.80"},
            {"Sparkling Water 1L", "Water", "90", "0.60", "1.20"},
            {"Lager Beer 65cl", "Beer", "150", "0.90", "1.80"},
            {"Stout Beer 33cl", "Beer", "9", "1.10", "2.20"},
            {"Orange Juice 1L", "Juice", "45", "1.00", "2.00"},
            {"Apple Juice 1L", "Juice", "30", "1.00", "2.00"}
        };
        for (String[] it : items) {
            products.save(new Product(0, it[0], it[1], Integer.parseInt(it[2]),
                    Double.parseDouble(it[3]), Double.parseDouble(it[4])));
        }
        // demo history: some sales over the last 10 days
        List<Product> saved = products.findAll();
        Random rnd = new Random(42);
        for (int day = 9; day >= 0; day--) {
            String date = LocalDate.now().minusDays(day).toString();
            for (int k = 0; k < 4; k++) {
                Product p = saved.get(rnd.nextInt(saved.size()));
                int qty = 1 + rnd.nextInt(12);
                transactions.save(new Transaction(0, p.getId(), p.getName(), p.getCategory(), Transaction.SALE,
                        qty, p.getPrice(), p.getCostPrice(), date + " 1" + k + ":15:00", "staff"));
            }
        }
        for (Product p : saved) {
            transactions.save(new Transaction(0, p.getId(), p.getName(), p.getCategory(), Transaction.RESTOCK,
                    p.getQuantity() + 20, p.getPrice(), p.getCostPrice(),
                    LocalDate.now().minusDays(10).toString() + " 09:00:00", "admin"));
        }
    }
}
