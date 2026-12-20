package com.smartzone.dao;

import com.smartzone.dto.CustomerSummary;
import com.smartzone.dto.DailyRevenue;
import com.smartzone.dto.SalesRow;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Read-only aggregates for the dashboard and the analytics page.
 * Every number is calculated by SQL from the orders / order_items tables; CANCELLED orders are never counted as sales.
 */
public interface AnalyticsDao {
    BigDecimal revenueSince(LocalDateTime from);

    long ordersSince(LocalDateTime from);

    long cancelledSince(LocalDateTime from);

    long unitsSoldSince(LocalDateTime from);

    /** Only days that had orders; the service fills the gaps with zeros. */
    List<DailyRevenue> revenueByDay(LocalDateTime from);

    List<SalesRow> topProducts(LocalDateTime from, int limit);

    List<SalesRow> salesByCategory(LocalDateTime from);

    List<SalesRow> revenueByMonth(int months);

    /** Status name -> number of orders (all time). */
    Map<String, Long> ordersByStatus(LocalDateTime from);

    List<CustomerSummary> customers(String query);
}
