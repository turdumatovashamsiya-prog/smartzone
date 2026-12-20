package com.smartzone.dao.jdbc;

import com.smartzone.dao.UserDao;
import com.smartzone.model.Role;
import com.smartzone.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcUserDao implements UserDao {

    private static final String SELECT =
            "SELECT id, username, password_hash, full_name, email, phone, role, enabled, created_at FROM users";

    private static final RowMapper<User> MAPPER = (rs, rowNum) -> {
        User u = new User();
        u.setId(rs.getLong("id"));
        u.setUsername(rs.getString("username"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setFullName(rs.getString("full_name"));
        u.setEmail(rs.getString("email"));
        u.setPhone(rs.getString("phone"));
        u.setRole(Role.valueOf(rs.getString("role")));
        u.setEnabled(rs.getBoolean("enabled"));
        u.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return u;
    };

    private final JdbcTemplate jdbc;

    public JdbcUserDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public User save(User u) {
        if (u.getId() == null) {
            KeyHolder keys = new GeneratedKeyHolder();
            jdbc.update(con -> {
                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO users (username, password_hash, full_name, email, phone, role, enabled) "
                                + "VALUES (?, ?, ?, ?, ?, ?, ?)", new String[]{"ID"});
                ps.setString(1, u.getUsername());
                ps.setString(2, u.getPasswordHash());
                ps.setString(3, u.getFullName());
                ps.setString(4, u.getEmail());
                ps.setString(5, u.getPhone());
                ps.setString(6, u.getRole().name());
                ps.setBoolean(7, u.isEnabled());
                return ps;
            }, keys);
            Number key = (Number) keys.getKeys().get("ID");
            u.setId(key.longValue());
        } else {
            jdbc.update("UPDATE users SET password_hash = ?, full_name = ?, email = ?, phone = ?, role = ?, enabled = ? WHERE id = ?",
                    u.getPasswordHash(), u.getFullName(), u.getEmail(), u.getPhone(),
                    u.getRole().name(), u.isEnabled(), u.getId());
        }
        return u;
    }

    @Override
    public Optional<User> findById(Long id) {
        return jdbc.query(SELECT + " WHERE id = ?", MAPPER, id).stream().findFirst();
    }

    @Override
    public List<User> findAll() {
        return jdbc.query(SELECT + " ORDER BY id", MAPPER);
    }

    @Override
    public boolean deleteById(Long id) {
        return jdbc.update("DELETE FROM users WHERE id = ?", id) > 0;
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return jdbc.query(SELECT + " WHERE username = ?", MAPPER, username).stream().findFirst();
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return jdbc.query(SELECT + " WHERE LOWER(email) = LOWER(?)", MAPPER, email).stream().findFirst();
    }

    @Override
    public boolean existsByUsername(String username) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM users WHERE username = ?", Integer.class, username);
        return n != null && n > 0;
    }

    @Override
    public boolean existsByEmail(String email) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM users WHERE LOWER(email) = LOWER(?)", Integer.class, email);
        return n != null && n > 0;
    }

    @Override
    public long countByRole(Role role) {
        Long n = jdbc.queryForObject("SELECT COUNT(*) FROM users WHERE role = ?", Long.class, role.name());
        return n == null ? 0 : n;
    }
}
