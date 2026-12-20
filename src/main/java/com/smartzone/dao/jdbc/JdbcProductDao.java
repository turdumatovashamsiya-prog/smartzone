package com.smartzone.dao.jdbc;

import com.smartzone.dao.ProductDao;
import com.smartzone.dto.ProductFilter;
import com.smartzone.model.Category;
import com.smartzone.model.Product;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class JdbcProductDao implements ProductDao {

    private static final String SELECT =
            "SELECT p.id, p.slug, p.name, p.brand, p.description, p.base_price, p.discount_percent, "
                    + "p.image, p.active, p.popularity, c.id AS category_id, c.slug AS category_slug, c.name AS category_name, "
                    + "i.sku, COALESCE(i.quantity, 0) AS quantity, COALESCE(i.min_level, 5) AS min_level, "
                    + "(SELECT AVG(CAST(r.rating AS DOUBLE)) FROM reviews r WHERE r.product_id = p.id) AS avg_rating, "
                    + "(SELECT COUNT(*) FROM reviews r WHERE r.product_id = p.id) AS review_count "
                    + "FROM products p JOIN categories c ON c.id = p.category_id "
                    + "LEFT JOIN inventory i ON i.product_id = p.id";

    private static final RowMapper<Product> MAPPER = (rs, rowNum) -> {
        Product p = new Product();
        p.setId(rs.getLong("id"));
        p.setSlug(rs.getString("slug"));
        p.setName(rs.getString("name"));
        p.setBrand(rs.getString("brand"));
        p.setDescription(rs.getString("description"));
        p.setBasePrice(rs.getBigDecimal("base_price"));
        p.setDiscountPercent(rs.getInt("discount_percent"));
        p.setImage(rs.getString("image"));
        p.setActive(rs.getBoolean("active"));
        p.setPopularity(rs.getInt("popularity"));
        Category category = new Category(rs.getLong("category_id"), rs.getString("category_slug"));
        category.setName(rs.getString("category_name"));
        p.setCategory(category);
        p.setSku(rs.getString("sku"));
        p.setStock(rs.getInt("quantity"));
        p.setMinStock(rs.getInt("min_level"));
        p.setRating(rs.getDouble("avg_rating"), rs.getInt("review_count"));
        return p;
    };

    private final JdbcTemplate jdbc;

    public JdbcProductDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Product save(Product p) {
        if (p.getId() == null) {
            KeyHolder keys = new GeneratedKeyHolder();
            jdbc.update(con -> {
                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO products (slug, name, brand, category_id, description, base_price, "
                                + "discount_percent, image, active, popularity) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                        new String[]{"ID"});
                ps.setString(1, p.getSlug());
                ps.setString(2, p.getName());
                ps.setString(3, p.getBrand());
                ps.setLong(4, p.getCategory().getId());
                ps.setString(5, p.getDescription());
                ps.setBigDecimal(6, p.getBasePrice());
                ps.setInt(7, p.getDiscountPercent());
                ps.setString(8, p.getImage());
                ps.setBoolean(9, p.isActive());
                ps.setInt(10, p.getPopularity());
                return ps;
            }, keys);
            Number key = (Number) keys.getKeys().get("ID");
            p.setId(key.longValue());
            jdbc.update("INSERT INTO inventory (product_id, sku, quantity, min_level) VALUES (?, ?, ?, ?)",
                    p.getId(), p.getSku(), p.getStock(), p.getMinStock());
        } else {
            jdbc.update("UPDATE products SET slug = ?, name = ?, brand = ?, category_id = ?, description = ?, "
                            + "base_price = ?, discount_percent = ?, image = ?, active = ?, popularity = ? WHERE id = ?",
                    p.getSlug(), p.getName(), p.getBrand(), p.getCategory().getId(), p.getDescription(),
                    p.getBasePrice(), p.getDiscountPercent(), p.getImage(), p.isActive(), p.getPopularity(), p.getId());
            jdbc.update("UPDATE inventory SET sku = ?, quantity = ?, min_level = ?, updated_at = CURRENT_TIMESTAMP "
                            + "WHERE product_id = ?",
                    p.getSku(), p.getStock(), p.getMinStock(), p.getId());
        }
        return p;
    }

    @Override
    public Optional<Product> findById(Long id) {
        return jdbc.query(SELECT + " WHERE p.id = ?", MAPPER, id).stream().findFirst();
    }

    @Override
    public Optional<Product> findBySlug(String slug) {
        return jdbc.query(SELECT + " WHERE p.slug = ?", MAPPER, slug).stream().findFirst();
    }

    @Override
    public List<Product> findAll() {
        return jdbc.query(SELECT + " ORDER BY p.id", MAPPER);
    }

    @Override
    public boolean deleteById(Long id) {
        return jdbc.update("DELETE FROM products WHERE id = ?", id) > 0;
    }

    @Override
    public List<Product> search(ProductFilter f) {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE p.active = TRUE");
        List<Object> args = new ArrayList<>();

        if (f.getCategory() != null && !f.getCategory().isBlank()) {
            sql.append(" AND c.slug = ?");
            args.add(f.getCategory());
        }
        if (f.getBrands() != null && !f.getBrands().isEmpty()) {
            sql.append(" AND p.brand IN (");
            for (int i = 0; i < f.getBrands().size(); i++) {
                sql.append(i == 0 ? "?" : ", ?");
                args.add(f.getBrands().get(i));
            }
            sql.append(")");
        }
        if (f.getQ() != null && !f.getQ().isBlank()) {
            sql.append(" AND (LOWER(p.name) LIKE ? OR LOWER(p.brand) LIKE ?)");
            String like = "%" + f.getQ().trim().toLowerCase() + "%";
            args.add(like);
            args.add(like);
        }
        String finalPrice = "(p.base_price * (100 - p.discount_percent) / 100)";
        if (f.getMinPrice() != null) {
            sql.append(" AND ").append(finalPrice).append(" >= ?");
            args.add(f.getMinPrice());
        }
        if (f.getMaxPrice() != null) {
            sql.append(" AND ").append(finalPrice).append(" <= ?");
            args.add(f.getMaxPrice());
        }
        if (f.isOnlyDeals()) {
            sql.append(" AND p.discount_percent > 0");
        }
        // ORDER BY comes from this fixed list only, never from user text
        switch (f.getSort()) {
            case "price_asc" -> sql.append(" ORDER BY ").append(finalPrice).append(", p.id");
            case "price_desc" -> sql.append(" ORDER BY ").append(finalPrice).append(" DESC, p.id");
            case "new" -> sql.append(" ORDER BY p.id DESC");
            default -> sql.append(" ORDER BY p.popularity DESC, p.id");
        }
        return jdbc.query(sql.toString(), MAPPER, args.toArray());
    }

    @Override
    public Map<String, Integer> countByBrand() {
        Map<String, Integer> result = new LinkedHashMap<>();
        jdbc.query("SELECT brand, COUNT(*) AS cnt FROM products WHERE active = TRUE GROUP BY brand ORDER BY brand",
                rs -> {
                    result.put(rs.getString("brand"), rs.getInt("cnt"));
                });
        return result;
    }

    @Override
    public List<Product> findLowStock() {
        return jdbc.query(SELECT + " WHERE p.active = TRUE AND COALESCE(i.quantity, 0) <= COALESCE(i.min_level, 5) "
                + "ORDER BY i.quantity, p.id", MAPPER);
    }

    @Override
    public long count() {
        Long n = jdbc.queryForObject("SELECT COUNT(*) FROM products", Long.class);
        return n == null ? 0 : n;
    }

    @Override
    public List<Product> findForAdmin(String query, Long categoryId) {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE 1 = 1");
        List<Object> args = new ArrayList<>();
        if (categoryId != null) {
            sql.append(" AND c.id = ?");
            args.add(categoryId);
        }
        if (query != null && !query.isBlank()) {
            sql.append(" AND (LOWER(p.name) LIKE ? OR LOWER(p.brand) LIKE ? OR LOWER(i.sku) LIKE ?)");
            String like = "%" + query.trim().toLowerCase() + "%";
            args.add(like);
            args.add(like);
            args.add(like);
        }
        sql.append(" ORDER BY p.id");
        return jdbc.query(sql.toString(), MAPPER, args.toArray());
    }

    @Override
    public void updateStock(long productId, int quantity, int minLevel) {
        jdbc.update("UPDATE inventory SET quantity = ?, min_level = ?, updated_at = CURRENT_TIMESTAMP WHERE product_id = ?",
                quantity, minLevel, productId);
    }

    @Override
    public boolean existsBySlug(String slug, Long exceptId) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM products WHERE slug = ? AND id <> ?",
                Integer.class, slug, exceptId == null ? -1L : exceptId);
        return n != null && n > 0;
    }

    @Override
    public boolean existsBySku(String sku, Long exceptId) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM inventory WHERE sku = ? AND product_id <> ?",
                Integer.class, sku, exceptId == null ? -1L : exceptId);
        return n != null && n > 0;
    }

    @Override
    public boolean isUsedInOrders(long productId) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM order_items WHERE product_id = ?", Integer.class, productId);
        return n != null && n > 0;
    }

    @Override
    public List<Product> findByIds(List<Long> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }
        String marks = String.join(", ", java.util.Collections.nCopies(ids.size(), "?"));
        return jdbc.query(SELECT + " WHERE p.id IN (" + marks + ") ORDER BY p.name", MAPPER, ids.toArray());
    }

    @Override
    public boolean decreaseStock(long productId, int quantity) {
        return jdbc.update("UPDATE inventory SET quantity = quantity - ?, updated_at = CURRENT_TIMESTAMP "
                + "WHERE product_id = ? AND quantity >= ?", quantity, productId, quantity) > 0;
    }

    @Override
    public void increaseStock(long productId, int quantity) {
        jdbc.update("UPDATE inventory SET quantity = quantity + ?, updated_at = CURRENT_TIMESTAMP "
                + "WHERE product_id = ?", quantity, productId);
    }
}
