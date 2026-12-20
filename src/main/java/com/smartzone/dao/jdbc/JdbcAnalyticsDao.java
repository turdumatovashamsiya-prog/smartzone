package com.smartzone.dao.jdbc;

import com.smartzone.dao.AnalyticsDao;
import com.smartzone.dto.CustomerSummary;
import com.smartzone.dto.DailyRevenue;
import com.smartzone.dto.SalesRow;
import com.smartzone.model.Role;
import com.smartzone.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class JdbcAnalyticsDao implements AnalyticsDao {
    /** Orders that count as sales: everything except CANCELLED, created after the start of the period. */
    private static final String SOLD = "o.status <> 'CANCELLED' AND o.created_at >= ?";

    private final JdbcTemplate jdbc;

    public JdbcAnalyticsDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public BigDecimal revenueSince(LocalDateTime from) {
        BigDecimal v = jdbc.queryForObject("SELECT COALESCE(SUM(o.total), 0) FROM orders o WHERE " + SOLD,
                BigDecimal.class, Timestamp.valueOf(from));
        return v == null ? BigDecimal.ZERO : v;
    }

    @Override
    public long ordersSince(LocalDateTime from) {
        Long n = jdbc.queryForObject("SELECT COUNT(*) FROM orders o WHERE " + SOLD, Long.class, Timestamp.valueOf(from));
        return n == null ? 0 : n;
    }

    @Override
    public long cancelledSince(LocalDateTime from) {
        Long n = jdbc.queryForObject("SELECT COUNT(*) FROM orders o WHERE o.status = 'CANCELLED' AND o.created_at >= ?",
                Long.class, Timestamp.valueOf(from));
        return n == null ? 0 : n;
    }

    @Override
    public long unitsSoldSince(LocalDateTime from) {
        Long n = jdbc.queryForObject("SELECT COALESCE(SUM(i.quantity), 0) FROM order_items i "
                + "JOIN orders o ON o.id = i.order_id WHERE " + SOLD, Long.class, Timestamp.valueOf(from));
        return n == null ? 0 : n;
    }

    @Override
    public List<DailyRevenue> revenueByDay(LocalDateTime from) {
        return jdbc.query("SELECT CAST(o.created_at AS DATE) AS sale_day, SUM(o.total) AS revenue, COUNT(*) AS cnt "
                        + "FROM orders o WHERE " + SOLD + " GROUP BY CAST(o.created_at AS DATE) ORDER BY sale_day",
                (rs, rowNum) -> new DailyRevenue(rs.getDate("sale_day").toLocalDate(), rs.getBigDecimal("revenue"),
                        rs.getLong("cnt")),
                Timestamp.valueOf(from));
    }

    @Override
    public List<SalesRow> topProducts(LocalDateTime from, int limit) {
        return jdbc.query("SELECT p.slug, i.product_name, SUM(i.quantity) AS qty, SUM(i.line_total) AS revenue "
                        + "FROM order_items i JOIN orders o ON o.id = i.order_id "
                        + "LEFT JOIN products p ON p.id = i.product_id WHERE " + SOLD
                        + " GROUP BY p.slug, i.product_name ORDER BY qty DESC, revenue DESC LIMIT ?",
                (rs, rowNum) -> new SalesRow(rs.getString("slug"), rs.getString("product_name"),
                        rs.getLong("qty"), rs.getBigDecimal("revenue")),
                Timestamp.valueOf(from), limit);
    }

    @Override
    public List<SalesRow> salesByCategory(LocalDateTime from) {
        return jdbc.query("SELECT c.slug, c.name, SUM(i.quantity) AS qty, SUM(i.line_total) AS revenue "
                        + "FROM order_items i JOIN orders o ON o.id = i.order_id "
                        + "JOIN products p ON p.id = i.product_id JOIN categories c ON c.id = p.category_id "
                        + "WHERE " + SOLD + " GROUP BY c.slug, c.name ORDER BY revenue DESC",
                (rs, rowNum) -> new SalesRow(rs.getString("slug"), rs.getString("name"),
                        rs.getLong("qty"), rs.getBigDecimal("revenue")),
                Timestamp.valueOf(from));
    }

    @Override
    public List<SalesRow> revenueByMonth(int months) {
        LocalDateTime from = LocalDateTime.now().withDayOfMonth(1).toLocalDate().atStartOfDay().minusMonths(months - 1L);
        return jdbc.query("SELECT FORMATDATETIME(o.created_at, 'yyyy-MM') AS ym, COUNT(*) AS cnt, SUM(o.total) AS revenue "
                        + "FROM orders o WHERE " + SOLD + " GROUP BY FORMATDATETIME(o.created_at, 'yyyy-MM') ORDER BY ym",
                (rs, rowNum) -> new SalesRow(rs.getString("ym"), rs.getString("ym"),
                        rs.getLong("cnt"), rs.getBigDecimal("revenue")),
                Timestamp.valueOf(from));
    }

    @Override
    public Map<String, Long> ordersByStatus(LocalDateTime from) {
        Map<String, Long> result = new LinkedHashMap<>();
        jdbc.query("SELECT status, COUNT(*) AS cnt FROM orders WHERE created_at >= ? GROUP BY status",
                rs -> {
                    result.put(rs.getString("status"), rs.getLong("cnt"));
                }, Timestamp.valueOf(from));
        return result;
    }

    @Override
    public List<CustomerSummary> customers(String query) {
        StringBuilder sql = new StringBuilder(
                "SELECT u.id, u.username, u.full_name, u.email, u.phone, u.role, u.enabled, u.created_at, "
                        + "COUNT(o.id) AS orders_cnt, "
                        + "COALESCE(SUM(CASE WHEN o.status <> 'CANCELLED' THEN o.total ELSE 0 END), 0) AS spent, "
                        + "MAX(o.created_at) AS last_order "
                        + "FROM users u LEFT JOIN orders o ON o.user_id = u.id WHERE u.role = 'USER'");
        List<Object> args = new ArrayList<>();
        if (query != null && !query.isBlank()) {
            sql.append(" AND (LOWER(u.full_name) LIKE ? OR LOWER(u.email) LIKE ? OR u.phone LIKE ?)");
            String like = "%" + query.trim().toLowerCase() + "%";
            args.add(like);
            args.add(like);
            args.add(like);
        }
        sql.append(" GROUP BY u.id, u.username, u.full_name, u.email, u.phone, u.role, u.enabled, u.created_at"
                + " ORDER BY spent DESC, u.id");
        return jdbc.query(sql.toString(), (rs, rowNum) -> {
            User u = new User();
            u.setId(rs.getLong("id"));
            u.setUsername(rs.getString("username"));
            u.setFullName(rs.getString("full_name"));
            u.setEmail(rs.getString("email"));
            u.setPhone(rs.getString("phone"));
            u.setRole(Role.valueOf(rs.getString("role")));
            u.setEnabled(rs.getBoolean("enabled"));
            u.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
            Timestamp last = rs.getTimestamp("last_order");
            return new CustomerSummary(u, rs.getLong("orders_cnt"), rs.getBigDecimal("spent"),
                    last == null ? null : last.toLocalDateTime());
        }, args.toArray());
    }
}
