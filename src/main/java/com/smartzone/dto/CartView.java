package com.smartzone.dto;

import java.util.List;

public class CartView {
    private final List<CartLine> lines;
    private final CartTotals totals;
    private final int count;
    private final String promoCode;

    public CartView(List<CartLine> lines, CartTotals totals, int count, String promoCode) {
        this.lines = lines;
        this.totals = totals;
        this.count = count;
        this.promoCode = promoCode;
    }

    public List<CartLine> getLines() { return lines; }
    public CartTotals getTotals() { return totals; }
    public int getCount() { return count; }
    /** The promo code that is really applied (null if none or no longer valid). */
    public String getPromoCode() { return promoCode; }
    public boolean isEmpty() { return lines.isEmpty(); }
}
