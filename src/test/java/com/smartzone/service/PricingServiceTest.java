package com.smartzone.service;

import com.smartzone.dto.CartLine;
import com.smartzone.dto.CartTotals;
import com.smartzone.model.Discount;
import com.smartzone.model.DiscountType;
import com.smartzone.model.Product;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Discounts, promo codes and delivery fee. PricingService has no dependencies, so it is created with new. */
class PricingServiceTest {

    private final PricingService pricing = new PricingService();

    private static Product product(long id, int price, int discount) {
        Product p = new Product();
        p.setId(id);
        p.setName("P" + id);
        p.setBrand("Test");
        p.setBasePrice(BigDecimal.valueOf(price));
        p.setDiscountPercent(discount);
        return p;
    }

    private static Discount promo(DiscountType type, int value) {
        Discount d = new Discount();
        d.setCode("TEST");
        d.setType(type);
        d.setValue(BigDecimal.valueOf(value));
        d.setActive(true);
        return d;
    }

    private static void assertMoney(int expected, BigDecimal actual) {
        assertEquals(0, BigDecimal.valueOf(expected).compareTo(actual), "expected " + expected + " but was " + actual);
    }

    @Test
    void productDiscountAndShippingFee() {
        CartTotals t = pricing.calculate(List.of(new CartLine(product(1, 10000, 10), 2)), null);
        assertMoney(20000, t.getListTotal());
        assertMoney(2000, t.getProductDiscount());
        assertMoney(300, t.getShipping());
        assertMoney(18300, t.getTotal());
    }

    @Test
    void freeShippingFrom50000() {
        CartTotals t = pricing.calculate(List.of(new CartLine(product(1, 60000, 0), 1)), null);
        assertMoney(0, t.getShipping());
        assertMoney(60000, t.getTotal());
    }

    @Test
    void percentPromoSkipsProductsThatAreAlreadyDiscounted() {
        List<CartLine> lines = List.of(
                new CartLine(product(1, 10000, 0), 1),   // gets 10%
                new CartLine(product(2, 10000, 20), 1)); // already on sale: no promo
        CartTotals t = pricing.calculate(lines, promo(DiscountType.PERCENT, 10));
        assertMoney(1000, t.getPromoDiscount());
        assertMoney(10000 + 8000 - 1000 + 300, t.getTotal());
    }

    @Test
    void fixedPromoNeverExceedsTheCart() {
        CartTotals t = pricing.calculate(List.of(new CartLine(product(1, 300, 0), 1)), promo(DiscountType.FIXED, 500));
        assertMoney(300, t.getPromoDiscount());
    }
}
