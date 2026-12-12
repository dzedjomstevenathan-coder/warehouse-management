// Author: Cindy Ebangha (Team 2) | Part: models
package com.team2.cindy;

/** One product in the warehouse (a drink, wine, water...). */
public class Product {
    private int id;            // 0 means "not saved in the database yet"
    private String name;
    private String category;
    private int quantity;      // units in stock
    private double costPrice;  // what the warehouse PAYS for one unit
    private double price;      // what the warehouse SELLS one unit for

    public Product(int id, String name, String category, int quantity, double costPrice, double price) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.costPrice = costPrice;
        this.price = price;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public int getQuantity() { return quantity; }
    public double getCostPrice() { return costPrice; }
    public double getPrice() { return price; }

    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setCategory(String category) { this.category = category; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setCostPrice(double costPrice) { this.costPrice = costPrice; }
    public void setPrice(double price) { this.price = price; }

    @Override
    public String toString() {
        return id + " | " + name + " | " + category + " | qty: " + quantity + " | price: " + price;
    }
}
