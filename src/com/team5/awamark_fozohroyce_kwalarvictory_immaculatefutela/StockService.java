// Author: Awa Mark, Fozoh Royce, Kwalar Victory, Immaculate Futela (Team 5) | Part: stock
package com.team5.awamark_fozohroyce_kwalarvictory_immaculatefutela;

import com.team2.steve.ProductDAO;
import com.team2.steve.TransactionDAO;
import com.team2.cindy.Product;
import com.team2.cindy.Transaction;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Input of new stock (requirement 4) plus selling. Every movement is recorded as a Transaction. */
public class StockService {
    public static final int LOW_STOCK_LIMIT = 10;

    private final ProductDAO productDAO;
    private final TransactionDAO transactionDAO;

    public StockService(ProductDAO productDAO, TransactionDAO transactionDAO) {
        this.productDAO = productDAO;
        this.transactionDAO = transactionDAO;
    }

    private static String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    private void validate(Product p) {
        if (p.getName() == null || p.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Product name is required.");
        }
        if (p.getCategory() == null || p.getCategory().trim().isEmpty()) {
            throw new IllegalArgumentException("Category is required.");
        }
        if (p.getQuantity() < 0 || p.getCostPrice() < 0 || p.getPrice() < 0) {
            throw new IllegalArgumentException("Quantity and prices cannot be negative.");
        }
    }

    /** Adds a new product. If it starts with some stock, that is recorded as a RESTOCK. */
    public Product addProduct(Product p, String username) {
        validate(p);
        p.setName(p.getName().trim());
        p.setCategory(p.getCategory().trim());
        productDAO.save(p);
        if (p.getQuantity() > 0) {
            transactionDAO.save(new Transaction(0, p.getId(), p.getName(), p.getCategory(), Transaction.RESTOCK,
                    p.getQuantity(), p.getPrice(), p.getCostPrice(), now(), username));
        }
        return p;
    }

    /** Edits name, category and prices (quantity changes go through restock/sell). */
    public void updateProduct(Product p) {
        validate(p);
        productDAO.save(p);
    }

    public void deleteProduct(int id) {
        productDAO.delete(id);
    }

    /** New units arrive in the warehouse. */
    public void restock(int productId, int qty, String username) {
        if (qty <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0.");
        }
        Product p = requireProduct(productId);
        p.setQuantity(p.getQuantity() + qty);
        productDAO.save(p);
        transactionDAO.save(new Transaction(0, p.getId(), p.getName(), p.getCategory(), Transaction.RESTOCK,
                qty, p.getPrice(), p.getCostPrice(), now(), username));
    }

    /** Units leave the warehouse (a sale). Refuses to sell more than we have. */
    public void sell(int productId, int qty, String username) {
        if (qty <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0.");
        }
        Product p = requireProduct(productId);
        if (qty > p.getQuantity()) {
            throw new IllegalArgumentException("Not enough stock. Available: " + p.getQuantity());
        }
        p.setQuantity(p.getQuantity() - qty);
        productDAO.save(p);
        transactionDAO.save(new Transaction(0, p.getId(), p.getName(), p.getCategory(), Transaction.SALE,
                qty, p.getPrice(), p.getCostPrice(), now(), username));
    }

    private Product requireProduct(int id) {
        Product p = productDAO.findById(id);
        if (p == null) {
            throw new IllegalArgumentException("Product not found.");
        }
        return p;
    }
}
