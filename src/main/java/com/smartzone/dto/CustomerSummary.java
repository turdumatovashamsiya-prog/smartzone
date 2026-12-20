package com.smartzone.dto;

import com.smartzone.model.User;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** A customer with the numbers the admin panel shows next to him. */
public class CustomerSummary {
    private final User user;
    private final long orders;
    private final BigDecimal spent;
    private final LocalDateTime lastOrderAt;

    public CustomerSummary(User user, long orders, BigDecimal spent, LocalDateTime lastOrderAt) {
        this.user = user;
        this.orders = orders;
        this.spent = spent;
        this.lastOrderAt = lastOrderAt;
    }

    public User getUser() { return user; }
    public long getOrders() { return orders; }
    public BigDecimal getSpent() { return spent; }
    public LocalDateTime getLastOrderAt() { return lastOrderAt; }
}
