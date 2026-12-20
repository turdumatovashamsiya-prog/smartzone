package com.smartzone.dao.jdbc;

import com.smartzone.dao.ReviewDao;
import com.smartzone.dto.RatingSummary;
import com.smartzone.model.Review;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcReviewDao implements ReviewDao {
    private static final String SELECT =
            "SELECT r.id, r.product_id, r.user_id, r.rating, r.review_text, r.created_at, "
                    + "u.full_name, p.name AS product_name, p.slug AS product_slug "
                    + "FROM reviews r JOIN users u ON u.id = r.user_id JOIN products p ON p.id = r.product_id";

    private static final RowMapper<Review> MAPPER = (rs, rowNum) -> {
        Review r = new Review();
        r.setId(rs.getLong("id"));
        r.setProductId(rs.getLong("product_id"));
        r.setUserId(rs.getLong("user_id"));
        r.setRating(rs.getInt("rating"));
        r.setText(rs.getString("review_text"));
        r.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        r.setAuthorName(rs.getString("full_name"));
        r.setProductName(rs.getString("product_name"));
        r.setProductSlug(rs.getString("product_slug"));
        return r;
    };

    private final JdbcTemplate jdbc;

    public JdbcReviewDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Review save(Review r) {
        if (r.getId() == null) {
            KeyHolder keys = new GeneratedKeyHolder();
            jdbc.update(con -> {
                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO reviews (product_id, user_id, rating, review_text) VALUES (?, ?, ?, ?)",
                        new String[]{"ID"});
                ps.setLong(1, r.getProductId());
                ps.setLong(2, r.getUserId());
                ps.setInt(3, r.getRating());
                ps.setString(4, r.getText());
                return ps;
            }, keys);
            r.setId(((Number) keys.getKeys().get("ID")).longValue());
        } else {
            jdbc.update("UPDATE reviews SET rating = ?, review_text = ?, created_at = CURRENT_TIMESTAMP WHERE id = ?",
                    r.getRating(), r.getText(), r.getId());
        }
        return r;
    }

    @Override
    public Optional<Review> findById(Long id) {
        return jdbc.query(SELECT + " WHERE r.id = ?", MAPPER, id).stream().findFirst();
    }

    @Override
    public List<Review> findAll() {
        return jdbc.query(SELECT + " ORDER BY r.created_at DESC", MAPPER);
    }

    @Override
    public boolean deleteById(Long id) {
        return jdbc.update("DELETE FROM reviews WHERE id = ?", id) > 0;
    }

    @Override
    public List<Review> findByProduct(long productId) {
        return jdbc.query(SELECT + " WHERE r.product_id = ? ORDER BY r.created_at DESC", MAPPER, productId);
    }

    @Override
    public List<Review> findByUser(long userId) {
        return jdbc.query(SELECT + " WHERE r.user_id = ? ORDER BY r.created_at DESC", MAPPER, userId);
    }

    @Override
    public Optional<Review> findByUserAndProduct(long userId, long productId) {
        return jdbc.query(SELECT + " WHERE r.user_id = ? AND r.product_id = ?", MAPPER, userId, productId)
                .stream().findFirst();
    }

    @Override
    public RatingSummary summary(long productId) {
        return jdbc.queryForObject("SELECT AVG(CAST(rating AS DECIMAL(4, 2))) AS avg_rating, COUNT(*) AS cnt "
                        + "FROM reviews WHERE product_id = ?",
                (rs, rowNum) -> new RatingSummary(rs.getBigDecimal("avg_rating"), rs.getLong("cnt")), productId);
    }
}
