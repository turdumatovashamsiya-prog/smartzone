package com.smartzone.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/** Everything the Analytics page shows for the chosen period. */
public class AnalyticsReport {
    private final int days;
    private final BigDecimal revenue;
    private final long orders;
    private final long unitsSold;
    private final BigDecimal averageOrder;
    private final long cancelled;
    private final List<DailyRevenue> daily;
    private final List<SalesRow> topProducts;
    private final List<SalesRow> categories;
    private final List<SalesRow> months;
    private final Map<String, Long> byStatus;

    public AnalyticsReport(int days, BigDecimal revenue, long orders, long unitsSold, BigDecimal averageOrder,
                           long cancelled, List<DailyRevenue> daily, List<SalesRow> topProducts,
                           List<SalesRow> categories, List<SalesRow> months, Map<String, Long> byStatus) {
        this.days = days;
        this.revenue = revenue;
        this.orders = orders;
        this.unitsSold = unitsSold;
        this.averageOrder = averageOrder;
        this.cancelled = cancelled;
        this.daily = daily;
        this.topProducts = topProducts;
        this.categories = categories;
        this.months = months;
        this.byStatus = byStatus;
    }

    public int getDays() { return days; }
    public BigDecimal getRevenue() { return revenue; }
    public long getOrders() { return orders; }
    public long getUnitsSold() { return unitsSold; }
    public BigDecimal getAverageOrder() { return averageOrder; }
    public long getCancelled() { return cancelled; }
    public List<DailyRevenue> getDaily() { return daily; }
    public List<SalesRow> getTopProducts() { return topProducts; }
    public List<SalesRow> getCategories() { return categories; }
    public List<SalesRow> getMonths() { return months; }
    public Map<String, Long> getByStatus() { return byStatus; }
}
