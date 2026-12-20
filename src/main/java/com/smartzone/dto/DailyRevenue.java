package com.smartzone.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Revenue of one day (one bar of the chart). */
public class DailyRevenue {
    private final LocalDate day;
    private final BigDecimal revenue;
    private final long orders;
    private int percentOfMax;

    public DailyRevenue(LocalDate day, BigDecimal revenue, long orders) {
        this.day = day;
        this.revenue = revenue;
        this.orders = orders;
    }

    public LocalDate getDay() { return day; }
    public BigDecimal getRevenue() { return revenue; }
    public long getOrders() { return orders; }

    /** Short label for the top of the bar: 0, 850, 12k, 1.2M. */
    public String getShortRevenue() {
        long v = revenue == null ? 0 : revenue.longValue();
        if (v >= 1_000_000) return String.format(java.util.Locale.ROOT, "%.1fM", v / 1_000_000.0);
        if (v >= 1_000) return (v / 1_000) + "k";
        return String.valueOf(v);
    }
    /** Height of the bar, 0..100, relative to the best day of the period. */
    public int getPercentOfMax() { return percentOfMax; }
    public void setPercentOfMax(int percentOfMax) { this.percentOfMax = percentOfMax; }
}
