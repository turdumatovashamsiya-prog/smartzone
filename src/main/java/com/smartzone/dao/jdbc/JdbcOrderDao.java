package com.smartzone.dao.jdbc;

import com.smartzone.dao.OrderDao;
import com.smartzone.model.Order;
import com.smartzone.model.OrderItem;
import com.smartzone.model.OrderStatus;
import com.smartzone.model.OrderStatusChange;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JdbcOrderDao implements OrderDao {

    private static final String SELECT = "SELECT id, order_number, user_id, status, subtotal, discount_total, "
            + "shipping, total, full_name, phone, address, payment_method, card_last4, promo_code, stock_restored, created_at FROM orders";

    private static final RowMapper<Order> MAPPER = (rs, rowNum) -> {
        Order o = new Order();
        o.setId(rs.getLong("id"));
        o.setOrderNumber(rs.getString("order_number"));
        o.setUserId(rs.getLong("user_id"));
        o.setStatus(OrderStatus.valueOf(rs.getString("status")));
        o.setSubtotal(rs.getBigDecimal("subtotal"));
        o.setDiscountTotal(rs.getBigDecimal("discount_total"));
        o.setShipping(rs.getBigDecimal("shipping"));
        o.setTotal(rs.getBigDecimal("total"));
        o.setFullName(rs.getString("full_name"));
        o.setPhone(rs.getString("phone"));
        o.setAddress(rs.getString("address"));
        o.setPaymentMethod(rs.getString("payment_method"));
        o.setCardLast4(rs.getString("card_last4"));
        o.setPromoCode(rs.getString("promo_code"));
        o.setStockRestored(rs.getBoolean("stock_restored"));
        o.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return o;
    };

    private final JdbcTemplate jdbc;

    public JdbcOrderDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Order insert(Order o) {
        String temporaryNumber = UUID.randomUUID().toString().substring(0, 16);
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO orders (order_number, user_id, status, subtotal, discount_total, shipping, total, "
                            + "full_name, phone, address, payment_method, card_last4, promo_code, created_at, updated_at) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)", new String[]{"ID"});
            ps.setString(1, temporaryNumber);
            ps.setLong(2, o.getUserId());
            ps.setString(3, o.getStatus().name());
            ps.setBigDecimal(4, o.getSubtotal());
            ps.setBigDecimal(5, o.getDiscountTotal());
            ps.setBigDecimal(6, o.getShipping());
            ps.setBigDecimal(7, o.getTotal());
            ps.setString(8, o.getFullName());
            ps.setString(9, o.getPhone());
            ps.setString(10, o.getAddress());
            ps.setString(11, o.getPaymentMethod());
            ps.setString(12, o.getCardLast4());
            ps.setString(13, o.getPromoCode());
            Timestamp created = Timestamp.valueOf(o.getCreatedAt() == null ? LocalDateTime.now() : o.getCreatedAt());
            ps.setTimestamp(14, created);
            ps.setTimestamp(15, created);
            return ps;
        }, keys);
        long id = ((Number) keys.getKeys().get("ID")).longValue();
        o.setId(id);
        if (o.getCreatedAt() == null) {
            o.setCreatedAt(LocalDateTime.now());
        }
        o.setOrderNumber("SZ-" + (10000 + id));
        jdbc.update("UPDATE orders SET order_number = ? WHERE id = ?", o.getOrderNumber(), id);
        for (OrderItem item : o.getItems()) {
            jdbc.update("INSERT INTO order_items (order_id, product_id, product_name, unit_price, quantity, line_total) "
                            + "VALUES (?, ?, ?, ?, ?, ?)",
                    id, item.getProductId(), item.getProductName(), item.getUnitPrice(),
                    item.getQuantity(), item.getLineTotal());
        }
        return o;
    }

    @Override
    public Optional<Order> findByNumber(String orderNumber) {
        return jdbc.query(SELECT + " WHERE order_number = ?", MAPPER, orderNumber).stream().findFirst()
                .map(this::withItems);
    }

    @Override
    public List<Order> findByUserId(long userId) {
        List<Order> orders = jdbc.query(SELECT + " WHERE user_id = ? ORDER BY id DESC", MAPPER, userId);
        orders.forEach(this::withItems);
        return orders;
    }

    @Override
    public Optional<Order> findById(long id) {
        return jdbc.query(SELECT + " WHERE id = ?", MAPPER, id).stream().findFirst().map(this::withItems);
    }

    @Override
    public List<Order> findAll(String status, String query) {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE 1 = 1");
        List<Object> args = new ArrayList<>();
        if (status != null && !status.isBlank()) {
            sql.append(" AND status = ?");
            args.add(status);
        }
        if (query != null && !query.isBlank()) {
            sql.append(" AND (LOWER(order_number) LIKE ? OR LOWER(full_name) LIKE ? OR phone LIKE ?)");
            String like = "%" + query.trim().toLowerCase() + "%";
            args.add(like);
            args.add(like);
            args.add(like);
        }
        sql.append(" ORDER BY id DESC");
        List<Order> orders = jdbc.query(sql.toString(), MAPPER, args.toArray());
        orders.forEach(this::withItems);
        return orders;
    }

    @Override
    public List<Order> findRecent(int limit) {
        List<Order> orders = jdbc.query(SELECT + " ORDER BY id DESC LIMIT ?", MAPPER, limit);
        orders.forEach(this::withItems);
        return orders;
    }

    @Override
    public void updateStatus(long orderId, String status) {
        jdbc.update("UPDATE orders SET status = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?", status, orderId);
    }

    @Override
    public boolean markStockRestored(long orderId) {
        return jdbc.update("UPDATE orders SET stock_restored = TRUE WHERE id = ? AND stock_restored = FALSE",
                orderId) == 1;
    }

    @Override
    public void addHistory(long orderId, String status, String changedBy) {
        jdbc.update("INSERT INTO order_status_history (order_id, status, changed_by) VALUES (?, ?, ?)",
                orderId, status, changedBy);
    }

    @Override
    public void addHistory(long orderId, String status, String changedBy, LocalDateTime at) {
        jdbc.update("INSERT INTO order_status_history (order_id, status, changed_by, changed_at) VALUES (?, ?, ?, ?)",
                orderId, status, changedBy, Timestamp.valueOf(at));
    }

    @Override
    public boolean hasPurchased(long userId, long productId) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM orders o JOIN order_items i ON i.order_id = o.id "
                        + "WHERE o.user_id = ? AND i.product_id = ? AND o.status <> 'CANCELLED'",
                Integer.class, userId, productId);
        return n != null && n > 0;
    }

    private Order withItems(Order o) {
        jdbc.query("SELECT product_id, product_name, unit_price, quantity FROM order_items WHERE order_id = ? ORDER BY id",
                rs -> {
                    o.addItem(new OrderItem(rs.getLong("product_id"), rs.getString("product_name"),
                            rs.getBigDecimal("unit_price"), rs.getInt("quantity")));
                }, o.getId());
        jdbc.query("SELECT status, changed_by, changed_at FROM order_status_history WHERE order_id = ? ORDER BY id",
                rs -> {
                    o.addHistory(new OrderStatusChange(OrderStatus.valueOf(rs.getString("status")),
                            rs.getString("changed_by"), rs.getTimestamp("changed_at").toLocalDateTime()));
                }, o.getId());
        return o;
    }
}
