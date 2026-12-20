package com.smartzone.dao.jdbc;

import com.smartzone.dao.SubscriberDao;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcSubscriberDao implements SubscriberDao {
    private final JdbcTemplate jdbc;

    public JdbcSubscriberDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public boolean saveIfAbsent(String email) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM subscribers WHERE email = ?", Integer.class, email);
        if (n != null && n > 0) {
            return false;
        }
        jdbc.update("INSERT INTO subscribers (email) VALUES (?)", email);
        return true;
    }
}
