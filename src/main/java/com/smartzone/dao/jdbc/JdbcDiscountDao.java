package com.smartzone.dao.jdbc;

import com.smartzone.dao.DiscountDao;
import com.smartzone.model.Discount;
import com.smartzone.model.DiscountType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcDiscountDao implements DiscountDao {

    private static final String SELECT = "SELECT id, code, discount_type, discount_value, starts_at, ends_at, "
            + "usage_limit, used_count, active, product_id, category_id FROM discounts";

    private static final RowMapper<Discount> MAPPER = (rs, rowNum) -> {
        Discount d = new Discount();
        d.setId(rs.getLong("id"));
        d.setCode(rs.getString("code"));
        d.setType(DiscountType.valueOf(rs.getString("discount_type")));
        d.setValue(rs.getBigDecimal("discount_value"));
        Timestamp start = rs.getTimestamp("starts_at");
        Timestamp end = rs.getTimestamp("ends_at");
        d.setStartsAt(start == null ? null : start.toLocalDateTime());
        d.setEndsAt(end == null ? null : end.toLocalDateTime());
        d.setUsageLimit(rs.getObject("usage_limit", Integer.class));
        d.setUsedCount(rs.getInt("used_count"));
        d.setActive(rs.getBoolean("active"));
        d.setProductId(rs.getObject("product_id", Long.class));
        d.setCategoryId(rs.getObject("category_id", Long.class));
        return d;
    };

    private final JdbcTemplate jdbc;

    public JdbcDiscountDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static Timestamp ts(LocalDateTime t) {
        return t == null ? null : Timestamp.valueOf(t);
    }

    @Override
    public Discount save(Discount d) {
        if (d.getId() == null) {
            KeyHolder keys = new GeneratedKeyHolder();
            jdbc.update(con -> {
                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO discounts (code, discount_type, discount_value, starts_at, ends_at, usage_limit, "
                                + "used_count, active, product_id, category_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                        new String[]{"ID"});
                ps.setString(1, d.getCode());
                ps.setString(2, d.getType().name());
                ps.setBigDecimal(3, d.getValue());
                ps.setObject(4, ts(d.getStartsAt()));
                ps.setObject(5, ts(d.getEndsAt()));
                ps.setObject(6, d.getUsageLimit());
                ps.setInt(7, d.getUsedCount());
                ps.setBoolean(8, d.isActive());
                ps.setObject(9, d.getProductId());
                ps.setObject(10, d.getCategoryId());
                return ps;
            }, keys);
            d.setId(((Number) keys.getKeys().get("ID")).longValue());
        } else {
            jdbc.update("UPDATE discounts SET code = ?, discount_type = ?, discount_value = ?, starts_at = ?, "
                            + "ends_at = ?, usage_limit = ?, active = ?, product_id = ?, category_id = ? WHERE id = ?",
                    d.getCode(), d.getType().name(), d.getValue(), ts(d.getStartsAt()), ts(d.getEndsAt()),
                    d.getUsageLimit(), d.isActive(), d.getProductId(), d.getCategoryId(), d.getId());
        }
        return d;
    }

    @Override
    public Optional<Discount> findById(Long id) {
        return jdbc.query(SELECT + " WHERE id = ?", MAPPER, id).stream().findFirst();
    }

    @Override
    public List<Discount> findAll() {
        return jdbc.query(SELECT + " ORDER BY id", MAPPER);
    }

    @Override
    public boolean deleteById(Long id) {
        return jdbc.update("DELETE FROM discounts WHERE id = ?", id) > 0;
    }

    @Override
    public Optional<Discount> findByCode(String code) {
        return jdbc.query(SELECT + " WHERE code = ?", MAPPER, code).stream().findFirst();
    }

    @Override
    public boolean incrementUsage(long discountId) {
        return jdbc.update("UPDATE discounts SET used_count = used_count + 1 "
                + "WHERE id = ? AND (usage_limit IS NULL OR used_count < usage_limit)", discountId) > 0;
    }
}
