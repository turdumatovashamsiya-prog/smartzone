package com.smartzone.dao.jdbc;

import com.smartzone.dao.CartDao;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.LinkedHashMap;
import java.util.Map;

@Repository
public class JdbcCartDao implements CartDao {
    private final JdbcTemplate jdbc;

    public JdbcCartDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Map<Long, Integer> findByUser(long userId) {
        Map<Long, Integer> result = new LinkedHashMap<>();
        jdbc.query("SELECT product_id, quantity FROM cart_items WHERE user_id = ? ORDER BY id",
                rs -> {
                    result.put(rs.getLong("product_id"), rs.getInt("quantity"));
                }, userId);
        return result;
    }

    @Override
    public void setQuantity(long userId, long productId, int quantity) {
        jdbc.update("MERGE INTO cart_items (user_id, product_id, quantity) KEY (user_id, product_id) VALUES (?, ?, ?)",
                userId, productId, quantity);
    }

    @Override
    public void remove(long userId, long productId) {
        jdbc.update("DELETE FROM cart_items WHERE user_id = ? AND product_id = ?", userId, productId);
    }

    @Override
    public void clear(long userId) {
        jdbc.update("DELETE FROM cart_items WHERE user_id = ?", userId);
    }

    @Override
    public int countItems(long userId) {
        Integer n = jdbc.queryForObject("SELECT COALESCE(SUM(quantity), 0) FROM cart_items WHERE user_id = ?",
                Integer.class, userId);
        return n == null ? 0 : n;
    }
}
