package com.smartzone.dto;

import com.smartzone.model.Product;

import java.math.BigDecimal;

public class CartLine {
    private final Product product;
    private final int quantity;

    public CartLine(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }

    /** Price of the line after the product discount. */
    public BigDecimal getLineTotal() {
        return product.getFinalPrice().multiply(BigDecimal.valueOf(quantity));
    }
}
