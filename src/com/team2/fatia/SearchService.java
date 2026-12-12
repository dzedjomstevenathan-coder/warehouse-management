// Author: Adama Fatia (Team 2) | Part: search
package com.team2.fatia;

import com.team2.steve.ProductDAO;
import com.team2.cindy.Product;
import java.util.ArrayList;
import java.util.List;

/** Search engine for products. Ignores upper/lower case. */
public class SearchService {
    private final ProductDAO productDAO;

    public SearchService(ProductDAO productDAO) {
        this.productDAO = productDAO;
    }

    /**
     * Filters products.
     * @param keyword  text found in the name or category (empty = everything)
     * @param category exact category, or null / "All" for any
     * @param maxQty   keep only products with quantity <= maxQty, or null for no limit
     */
    public List<Product> search(String keyword, String category, Integer maxQty) {
        String k = keyword == null ? "" : keyword.toLowerCase().trim();
        List<Product> results = new ArrayList<>();
        for (Product p : productDAO.findAll()) {
            boolean textOk = k.isEmpty()
                    || p.getName().toLowerCase().contains(k)
                    || p.getCategory().toLowerCase().contains(k);
            boolean categoryOk = category == null || category.equals("All")
                    || p.getCategory().equalsIgnoreCase(category);
            boolean qtyOk = maxQty == null || p.getQuantity() <= maxQty;
            if (textOk && categoryOk && qtyOk) {
                results.add(p);
            }
        }
        return results;
    }

    /** Simple keyword-only search. */
    public List<Product> search(String keyword) {
        return search(keyword, null, null);
    }

    /** Products running low. */
    public List<Product> findLowStock(int limit) {
        return search("", null, limit);
    }

    /** Distinct category names, sorted (used by the category drop-down). */
    public List<String> categories() {
        List<String> cats = new ArrayList<>();
        for (Product p : productDAO.findAll()) {
            if (!cats.contains(p.getCategory())) {
                cats.add(p.getCategory());
            }
        }
        java.util.Collections.sort(cats);
        return cats;
    }
}
