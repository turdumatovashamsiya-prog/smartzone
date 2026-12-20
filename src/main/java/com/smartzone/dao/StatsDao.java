package com.smartzone.dao;

import java.math.BigDecimal;

/** Aggregates over the orders table. Everything is calculated from real records. */
public interface StatsDao {
    BigDecimal totalRevenue();

    long orderCount();

    long paidOrderCount();
}
