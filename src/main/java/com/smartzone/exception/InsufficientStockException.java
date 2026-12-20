package com.smartzone.exception;

public class InsufficientStockException extends RuntimeException {
    private final String productName;
    private final int available;

    public InsufficientStockException(String productName, int available) {
        super("Not enough stock for " + productName + ". Available: " + available);
        this.productName = productName;
        this.available = available;
    }

    public String getProductName() { return productName; }
    public int getAvailable() { return available; }
}
