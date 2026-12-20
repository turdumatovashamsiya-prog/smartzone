package com.smartzone.dto;

import java.math.BigDecimal;

/** One line of a ranking: a product, a category or a month with the units sold and the revenue. */
public class SalesRow {
    private final String key;
    private final String label;
    private final long quantity;
    private final BigDecimal revenue;
    private int percentOfMax;

    public SalesRow(String key, String label, long quantity, BigDecimal revenue) {
        this.key = key;
        this.label = label;
        this.quantity = quantity;
        this.revenue = revenue;
    }

    /** Slug of the product / category, or "2026-12" for a month. */
    public String getKey() { return key; }
    public String getLabel() { return label; }
    public long getQuantity() { return quantity; }
    public BigDecimal getRevenue() { return revenue; }
    public int getPercentOfMax() { return percentOfMax; }
    public void setPercentOfMax(int percentOfMax) { this.percentOfMax = percentOfMax; }
}
