package com.smartzone.dao.jdbc;

import com.smartzone.dao.AddressDao;
import com.smartzone.model.Address;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcAddressDao implements AddressDao {
    private static final String SELECT = "SELECT id, user_id, title, city, street, is_default FROM addresses";

    private static final RowMapper<Address> MAPPER = (rs, rowNum) -> {
        Address a = new Address();
        a.setId(rs.getLong("id"));
        a.setUserId(rs.getLong("user_id"));
        a.setTitle(rs.getString("title"));
        a.setCity(rs.getString("city"));
        a.setStreet(rs.getString("street"));
        a.setDefaultAddress(rs.getBoolean("is_default"));
        return a;
    };

    private final JdbcTemplate jdbc;

    public JdbcAddressDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Address save(Address a) {
        if (a.getId() == null) {
            KeyHolder keys = new GeneratedKeyHolder();
            jdbc.update(con -> {
                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO addresses (user_id, title, city, street, is_default) VALUES (?, ?, ?, ?, ?)",
                        new String[]{"ID"});
                ps.setLong(1, a.getUserId());
                ps.setString(2, a.getTitle());
                ps.setString(3, a.getCity());
                ps.setString(4, a.getStreet());
                ps.setBoolean(5, a.isDefaultAddress());
                return ps;
            }, keys);
            a.setId(((Number) keys.getKeys().get("ID")).longValue());
        } else {
            jdbc.update("UPDATE addresses SET title = ?, city = ?, street = ?, is_default = ? WHERE id = ?",
                    a.getTitle(), a.getCity(), a.getStreet(), a.isDefaultAddress(), a.getId());
        }
        return a;
    }

    @Override
    public Optional<Address> findById(Long id) {
        return jdbc.query(SELECT + " WHERE id = ?", MAPPER, id).stream().findFirst();
    }

    @Override
    public List<Address> findAll() {
        return jdbc.query(SELECT + " ORDER BY id", MAPPER);
    }

    @Override
    public boolean deleteById(Long id) {
        return jdbc.update("DELETE FROM addresses WHERE id = ?", id) > 0;
    }

    @Override
    public List<Address> findByUser(long userId) {
        return jdbc.query(SELECT + " WHERE user_id = ? ORDER BY is_default DESC, id", MAPPER, userId);
    }

    @Override
    public void clearDefault(long userId) {
        jdbc.update("UPDATE addresses SET is_default = FALSE WHERE user_id = ?", userId);
    }

    @Override
    public int countByUser(long userId) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM addresses WHERE user_id = ?", Integer.class, userId);
        return n == null ? 0 : n;
    }
}
