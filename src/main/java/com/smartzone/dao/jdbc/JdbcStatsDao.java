package com.smartzone.dao.jdbc;

import com.smartzone.dao.StatsDao;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public class JdbcStatsDao implements StatsDao {
    private final JdbcTemplate jdbc;

    public JdbcStatsDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public BigDecimal totalRevenue() {
        BigDecimal v = jdbc.queryForObject(
                "SELECT COALESCE(SUM(total), 0) FROM orders WHERE status <> 'CANCELLED'", BigDecimal.class);
        return v == null ? BigDecimal.ZERO : v;
    }

    @Override
    public long orderCount() {
        Long n = jdbc.queryForObject("SELECT COUNT(*) FROM orders", Long.class);
        return n == null ? 0 : n;
    }

    @Override
    public long paidOrderCount() {
        Long n = jdbc.queryForObject("SELECT COUNT(*) FROM orders WHERE status <> 'CANCELLED'", Long.class);
        return n == null ? 0 : n;
    }
}
