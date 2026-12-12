// Author: Tangwan Tracy, Nchang Prince (Team 8) | Part: summary
package com.team8.tangwantracy_nchangprince;

import java.util.LinkedHashMap;
import java.util.Map;

/** A bag of numbers describing the warehouse. Public fields keep it simple. */
public class SummaryData {
    public double revenue;            // money from sales
    public double restockCost;        // money spent on restocking
    public int unitsSold;
    public int salesCount;            // number of sale transactions
    public int totalProducts;
    public int unitsInStock;
    public double stockValueCost;     // stock valued at cost price
    public double stockValueRetail;   // stock valued at selling price
    public int lowStockCount;
    public Map<String, Double> revenueByCategory = new LinkedHashMap<>();
    public Map<String, Double> revenueByDay = new LinkedHashMap<>();
    public Map<String, Double> stockByCategory = new LinkedHashMap<>();
}
