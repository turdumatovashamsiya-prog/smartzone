package com.smartzone.model;

import java.util.EnumSet;
import java.util.Set;

/**
 * Life cycle of an order. Each status knows which statuses may follow it:
 * PENDING -> PROCESSING -> SHIPPED -> DELIVERED, and PENDING / PROCESSING / SHIPPED -> CANCELLED.
 * DELIVERED and CANCELLED are final.
 */
public enum OrderStatus {
    PENDING, PROCESSING, SHIPPED, DELIVERED, CANCELLED;

    public Set<OrderStatus> next() {
        return switch (this) {
            case PENDING -> EnumSet.of(PROCESSING, CANCELLED);
            case PROCESSING -> EnumSet.of(SHIPPED, CANCELLED);
            case SHIPPED -> EnumSet.of(DELIVERED, CANCELLED);
            case DELIVERED, CANCELLED -> EnumSet.noneOf(OrderStatus.class);
        };
    }

    public boolean canChangeTo(OrderStatus target) {
        return next().contains(target);
    }

    public boolean isFinal() {
        return next().isEmpty();
    }

    /** Position on the progress line shown to the customer (0..3); CANCELLED is -1. */
    public int step() {
        return this == CANCELLED ? -1 : ordinal();
    }
}
