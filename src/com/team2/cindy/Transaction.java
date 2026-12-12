// Author: Cindy Ebangha (Team 2) | Part: models
package com.team2.cindy;

/** One movement of stock: a SALE (stock goes out) or a RESTOCK (stock comes in). */
public class Transaction {
    public static final String SALE = "SALE";
    public static final String RESTOCK = "RESTOCK";

    private int id;
    private int productId;
    private String productName;  // copied here so history stays readable if the product is deleted
    private String category;
    private String type;         // SALE or RESTOCK
    private int quantity;
    private double unitPrice;    // selling price at that moment
    private double unitCost;     // cost price at that moment
    private String createdAt;    // "yyyy-MM-dd HH:mm:ss"
    private String username;     // who did it

    public Transaction(int id, int productId, String productName, String category, String type,
                       int quantity, double unitPrice, double unitCost, String createdAt, String username) {
        this.id = id;
        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.type = type;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.unitCost = unitCost;
        this.createdAt = createdAt;
        this.username = username;
    }

    public int getId() { return id; }
    public int getProductId() { return productId; }
    public String getProductName() { return productName; }
    public String getCategory() { return category; }
    public String getType() { return type; }
    public int getQuantity() { return quantity; }
    public double getUnitPrice() { return unitPrice; }
    public double getUnitCost() { return unitCost; }
    public String getCreatedAt() { return createdAt; }
    public String getUsername() { return username; }
    public void setId(int id) { this.id = id; }

    /** Money value of the movement: sales use the selling price, restocks use the cost price. */
    public double getTotal() {
        return quantity * (SALE.equals(type) ? unitPrice : unitCost);
    }

    /** Profit of a sale (0 for a restock). */
    public double getProfit() {
        return SALE.equals(type) ? (unitPrice - unitCost) * quantity : 0;
    }

    /** Just the date part: "yyyy-MM-dd". */
    public String getDay() {
        return createdAt != null && createdAt.length() >= 10 ? createdAt.substring(0, 10) : "";
    }
}
