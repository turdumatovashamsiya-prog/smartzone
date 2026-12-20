package com.smartzone.dao.jdbc;

import com.smartzone.dao.WishlistDao;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Repository
public class JdbcWishlistDao implements WishlistDao {
    private final JdbcTemplate jdbc;

    public JdbcWishlistDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void add(long userId, long productId) {
        jdbc.update("MERGE INTO wishlist_items (user_id, product_id) KEY (user_id, product_id) VALUES (?, ?)",
                userId, productId);
    }

    @Override
    public void remove(long userId, long productId) {
        jdbc.update("DELETE FROM wishlist_items WHERE user_id = ? AND product_id = ?", userId, productId);
    }

    @Override
    public boolean contains(long userId, long productId) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM wishlist_items WHERE user_id = ? AND product_id = ?",
                Integer.class, userId, productId);
        return n != null && n > 0;
    }

    @Override
    public List<Long> findProductIds(long userId) {
        return jdbc.queryForList("SELECT product_id FROM wishlist_items WHERE user_id = ? ORDER BY product_id",
                Long.class, userId);
    }

    @Override
    public Set<Long> findProductIdSet(long userId) {
        return new LinkedHashSet<>(findProductIds(userId));
    }
}
