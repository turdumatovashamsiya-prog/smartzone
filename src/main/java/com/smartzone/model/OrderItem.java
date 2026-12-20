package com.smartzone.model;

import java.math.BigDecimal;
import java.util.Objects;

/** Snapshot of a purchased product: the order keeps its name and price even if the product changes later. */
public class OrderItem {
    private final long productId;
    private final String productName;
    private final BigDecimal unitPrice;
    private final int quantity;

    public OrderItem(long productId, String productName, BigDecimal unitPrice, int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be greater than zero.");
        this.productId = productId;
        this.productName = productName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public long getProductId() { return productId; }
    public String getProductName() { return productName; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }
    public BigDecimal getLineTotal() { return unitPrice.multiply(BigDecimal.valueOf(quantity)); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OrderItem)) return false;
        return productId == ((OrderItem) o).productId;
    }

    @Override
    public int hashCode() { return Objects.hash(productId); }

    @Override
    public String toString() { return "OrderItem{" + productName + " x" + quantity + "}"; }
}
