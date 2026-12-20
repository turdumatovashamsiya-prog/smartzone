package com.smartzone.model;

import java.time.LocalDateTime;
import java.util.Objects;

/** One line of an order's history: which status was set, by whom and when. */
public class OrderStatusChange {
    private final OrderStatus status;
    private final String changedBy;
    private final LocalDateTime changedAt;

    public OrderStatusChange(OrderStatus status, String changedBy, LocalDateTime changedAt) {
        this.status = Objects.requireNonNull(status);
        this.changedBy = changedBy;
        this.changedAt = changedAt;
    }

    public OrderStatus getStatus() { return status; }
    public String getChangedBy() { return changedBy; }
    public LocalDateTime getChangedAt() { return changedAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OrderStatusChange other)) return false;
        return status == other.status && Objects.equals(changedAt, other.changedAt);
    }

    @Override
    public int hashCode() { return Objects.hash(status, changedAt); }

    @Override
    public String toString() { return status + " by " + changedBy + " at " + changedAt; }
}
