package com.smartzone.dao.jdbc;

import com.smartzone.dao.CategoryDao;
import com.smartzone.model.Category;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcCategoryDao implements CategoryDao {

    private static final RowMapper<Category> MAPPER = (rs, rowNum) -> {
        Category c = new Category(rs.getLong("id"), rs.getString("slug"));
        c.setSortOrder(rs.getInt("sort_order"));
        c.setName(rs.getString("name"));
        return c;
    };

    private final JdbcTemplate jdbc;

    public JdbcCategoryDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Category save(Category c) {
        if (c.getId() == null) {
            KeyHolder keys = new GeneratedKeyHolder();
            jdbc.update(con -> {
                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO categories (slug, sort_order, name) VALUES (?, ?, ?)", new String[]{"ID"});
                ps.setString(1, c.getSlug());
                ps.setInt(2, c.getSortOrder());
                ps.setString(3, c.getName());
                return ps;
            }, keys);
            Number key = (Number) keys.getKeys().get("ID");
            c.setId(key.longValue());
        } else {
            jdbc.update("UPDATE categories SET slug = ?, sort_order = ?, name = ? WHERE id = ?",
                    c.getSlug(), c.getSortOrder(), c.getName(), c.getId());
        }
        return c;
    }

    @Override
    public Optional<Category> findById(Long id) {
        return jdbc.query("SELECT id, slug, sort_order, name FROM categories WHERE id = ?", MAPPER, id)
                .stream().findFirst();
    }

    @Override
    public List<Category> findAll() {
        return jdbc.query("SELECT id, slug, sort_order, name FROM categories ORDER BY sort_order", MAPPER);
    }

    @Override
    public boolean deleteById(Long id) {
        return jdbc.update("DELETE FROM categories WHERE id = ?", id) > 0;
    }

    @Override
    public int countProducts(long categoryId) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM products WHERE category_id = ?", Integer.class, categoryId);
        return n == null ? 0 : n;
    }

    @Override
    public boolean existsBySlug(String slug, Long exceptId) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM categories WHERE slug = ? AND id <> ?",
                Integer.class, slug, exceptId == null ? -1L : exceptId);
        return n != null && n > 0;
    }

    @Override
    public List<Category> findAllWithCounts() {
        return jdbc.query(
                "SELECT c.id, c.slug, c.sort_order, c.name, COUNT(p.id) AS cnt "
                        + "FROM categories c LEFT JOIN products p ON p.category_id = c.id AND p.active = TRUE "
                        + "GROUP BY c.id, c.slug, c.sort_order, c.name ORDER BY c.sort_order",
                (rs, rowNum) -> {
                    Category c = MAPPER.mapRow(rs, rowNum);
                    c.setProductCount(rs.getInt("cnt"));
                    return c;
                });
    }
}
