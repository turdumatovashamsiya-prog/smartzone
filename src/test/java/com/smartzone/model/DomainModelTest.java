package com.smartzone.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/** Plain unit tests of the domain classes: no Spring, no database. */
class DomainModelTest {

    @Test
    void orderStatusFollowsTheAllowedPath() {
        assertTrue(OrderStatus.PENDING.canChangeTo(OrderStatus.PROCESSING));
        assertTrue(OrderStatus.PROCESSING.canChangeTo(OrderStatus.SHIPPED));
        assertTrue(OrderStatus.SHIPPED.canChangeTo(OrderStatus.DELIVERED));
        assertTrue(OrderStatus.PROCESSING.canChangeTo(OrderStatus.CANCELLED));

        assertFalse(OrderStatus.PENDING.canChangeTo(OrderStatus.DELIVERED), "no skipping steps");
        assertFalse(OrderStatus.DELIVERED.canChangeTo(OrderStatus.CANCELLED), "delivered is final");
        assertFalse(OrderStatus.CANCELLED.canChangeTo(OrderStatus.PENDING), "cancelled is final");
        assertTrue(OrderStatus.CANCELLED.isFinal());
    }

    @Test
    void onlyNewOrdersCanBeCancelledByTheCustomer() {
        Order order = new Order();
        order.setStatus(OrderStatus.PENDING);
        assertTrue(order.isCancellableByCustomer());
        order.setStatus(OrderStatus.PROCESSING);
        assertFalse(order.isCancellableByCustomer());
    }

    @Test
    void productFinalPriceUsesTheDiscount() {
        Product p = new Product();
        p.setBasePrice(BigDecimal.valueOf(10000));
        p.setDiscountPercent(15);
        assertEquals(0, BigDecimal.valueOf(8500).compareTo(p.getFinalPrice()));
    }

    @Test
    void productRejectsInvalidValues() {
        Product p = new Product();
        assertThrows(IllegalArgumentException.class, () -> p.setStock(-1));
        assertThrows(IllegalArgumentException.class, () -> p.setDiscountPercent(150));
    }

    @Test
    void reviewRatingMustBeOneToFive() {
        Review r = new Review();
        assertThrows(IllegalArgumentException.class, () -> r.setRating(0));
        assertThrows(IllegalArgumentException.class, () -> r.setRating(6));
        r.setRating(5);
        assertEquals(5, r.getRating());
    }

    @Test
    void reviewEqualityIsOneReviewPerUserAndProduct() {
        Review a = new Review();
        a.setProductId(1);
        a.setUserId(2);
        a.setRating(4);
        Review b = new Review();
        b.setProductId(1);
        b.setUserId(2);
        b.setRating(1);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }
}
