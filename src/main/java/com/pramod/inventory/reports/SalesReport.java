package com.pramod.inventory.reports;

public class SalesReport {
    private String productName;
    private int quantitySold;
    private double totalAmount;

    public SalesReport(String productName, int quantitySold, double totalAmount) {
        this.productName = productName;
        this.quantitySold = quantitySold;
        this.totalAmount = totalAmount;
    }

    public String getProductName() { return productName; }
    public int getQuantitySold() { return quantitySold; }
    public double getTotalAmount() { return totalAmount; }
}
