// Author: Baiye Ako, Eyong Tarh (Team 8) | Part: summary
package com.team8.baiyeako_eyongtarh;

import com.team8.tangwantracy_nchangprince.SummaryData;

import com.team2.steve.ProductDAO;
import com.team2.steve.TransactionDAO;
import com.team2.cindy.Product;
import com.team2.cindy.Transaction;
import com.team5.awamark_fozohroyce_kwalarvictory_immaculatefutela.StockService;
import java.util.Map;
import java.util.TreeMap;

/** Summary of transactions and stock (feeds the dashboard, the charts and the PDF). */
public class SummaryService {
    private final ProductDAO productDAO;
    private final TransactionDAO transactionDAO;

    public SummaryService(ProductDAO productDAO, TransactionDAO transactionDAO) {
        this.productDAO = productDAO;
        this.transactionDAO = transactionDAO;
    }

    public SummaryData compute() {
        SummaryData s = new SummaryData();
        Map<String, Double> stockCat = new TreeMap<>();
        for (Product p : productDAO.findAll()) {
            s.totalProducts++;
            s.unitsInStock += p.getQuantity();
            s.stockValueCost += p.getQuantity() * p.getCostPrice();
            s.stockValueRetail += p.getQuantity() * p.getPrice();
            if (p.getQuantity() <= StockService.LOW_STOCK_LIMIT) {
                s.lowStockCount++;
            }
            add(stockCat, p.getCategory(), p.getQuantity());
        }
        Map<String, Double> revCat = new TreeMap<>();
        Map<String, Double> revDay = new TreeMap<>();
        for (Transaction t : transactionDAO.findAll()) {
            if (Transaction.SALE.equals(t.getType())) {
                s.revenue += t.getTotal();
                s.unitsSold += t.getQuantity();
                s.salesCount++;
                add(revCat, t.getCategory(), t.getTotal());
                add(revDay, t.getDay(), t.getTotal());
            } else {
                s.restockCost += t.getTotal();
            }
        }
        s.stockByCategory.putAll(stockCat);
        s.revenueByCategory.putAll(revCat);
        s.revenueByDay.putAll(revDay);
        return s;
    }

    private static void add(Map<String, Double> map, String key, double value) {
        String k = key == null ? "Other" : key;
        map.put(k, map.containsKey(k) ? map.get(k) + value : value);
    }
}
