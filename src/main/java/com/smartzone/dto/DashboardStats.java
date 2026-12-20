package com.smartzone.dto;

import com.smartzone.model.Order;
import com.smartzone.model.Product;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class DashboardStats {
    private final BigDecimal revenue;
    private final long orders;
    private final long customers;
    private final BigDecimal averageOrder;
    private final long products;
    private final List<Product> lowStock;
    private final List<Order> recentOrders;
    private final List<DailyRevenue> lastDays;
    private final Map<String, Long> byStatus;
    private final List<SalesRow> topProducts;

    public DashboardStats(BigDecimal revenue, long orders, long customers, BigDecimal averageOrder, long products,
                          List<Product> lowStock, List<Order> recentOrders, List<DailyRevenue> lastDays,
                          Map<String, Long> byStatus, List<SalesRow> topProducts) {
        this.revenue = revenue;
        this.orders = orders;
        this.customers = customers;
        this.averageOrder = averageOrder;
        this.products = products;
        this.lowStock = lowStock;
        this.recentOrders = recentOrders;
        this.lastDays = lastDays;
        this.byStatus = byStatus;
        this.topProducts = topProducts;
    }

    public BigDecimal getRevenue() { return revenue; }
    public long getOrders() { return orders; }
    public long getCustomers() { return customers; }
    public BigDecimal getAverageOrder() { return averageOrder; }
    public long getProducts() { return products; }
    public List<Product> getLowStock() { return lowStock; }
    public List<Order> getRecentOrders() { return recentOrders; }
    public List<DailyRevenue> getLastDays() { return lastDays; }
    public Map<String, Long> getByStatus() { return byStatus; }
    public List<SalesRow> getTopProducts() { return topProducts; }
}
