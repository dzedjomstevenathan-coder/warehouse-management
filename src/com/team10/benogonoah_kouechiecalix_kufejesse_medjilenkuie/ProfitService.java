// Author: Benogo Noah, Kouechie Calix, Kufe Jesse, Medjile Nkuie (Team 10) | Part: profit
package com.team10.benogonoah_kouechiecalix_kufejesse_medjilenkuie;

import com.team2.steve.TransactionDAO;
import com.team2.cindy.Transaction;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

/** Evaluates the profit: profit of a sale = (selling price - cost price) x quantity. */
public class ProfitService {
    private final TransactionDAO transactionDAO;

    public ProfitService(TransactionDAO transactionDAO) {
        this.transactionDAO = transactionDAO;
    }

    public double totalProfit() {
        double sum = 0;
        for (Transaction t : transactionDAO.findAll()) {
            sum += t.getProfit();
        }
        return sum;
    }

    /** Profit as a percentage of revenue (0 if nothing sold yet). */
    public double marginPercent() {
        double revenue = 0;
        double profit = 0;
        for (Transaction t : transactionDAO.findAll()) {
            if (Transaction.SALE.equals(t.getType())) {
                revenue += t.getTotal();
                profit += t.getProfit();
            }
        }
        return revenue == 0 ? 0 : profit * 100.0 / revenue;
    }

    public Map<String, Double> profitByProduct() {
        Map<String, Double> map = new TreeMap<>();
        for (Transaction t : transactionDAO.findAll()) {
            if (Transaction.SALE.equals(t.getType())) {
                String k = t.getProductName();
                map.put(k, map.containsKey(k) ? map.get(k) + t.getProfit() : t.getProfit());
            }
        }
        return new LinkedHashMap<>(map);
    }
}
