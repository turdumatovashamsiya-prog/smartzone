package com.smartzone.service;

import com.smartzone.dto.CartLine;
import com.smartzone.dto.CartTotals;
import com.smartzone.model.Discount;
import com.smartzone.model.DiscountType;
import com.smartzone.model.Product;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * All money rules of the store in one place.
 * 1. A product with its own discount keeps it; a promo code is NOT added on top of it.
 * 2. A promo code applies to the other products of the cart (all, or only its category / product).
 * 3. Delivery is free when the amount after discounts reaches 50 000 som, otherwise 300 som.
 */
@Service
public class PricingService {
    public static final BigDecimal FREE_SHIPPING_FROM = BigDecimal.valueOf(50000);
    public static final BigDecimal SHIPPING_FEE = BigDecimal.valueOf(300);
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    public CartTotals calculate(List<CartLine> lines, Discount promo) {
        BigDecimal listTotal = BigDecimal.ZERO;
        BigDecimal afterProductDiscounts = BigDecimal.ZERO;
        BigDecimal promoEligible = BigDecimal.ZERO;

        for (CartLine line : lines) {
            Product p = line.getProduct();
            listTotal = listTotal.add(p.getBasePrice().multiply(BigDecimal.valueOf(line.getQuantity())));
            afterProductDiscounts = afterProductDiscounts.add(line.getLineTotal());
            if (promo != null && p.getDiscountPercent() == 0 && promo.appliesTo(p)) {
                promoEligible = promoEligible.add(line.getLineTotal());
            }
        }
        BigDecimal productDiscount = listTotal.subtract(afterProductDiscounts);

        BigDecimal promoDiscount = BigDecimal.ZERO;
        if (promo != null && promoEligible.signum() > 0) {
            promoDiscount = promo.getType() == DiscountType.PERCENT
                    ? promoEligible.multiply(promo.getValue()).divide(HUNDRED, 0, RoundingMode.HALF_UP)
                    : promo.getValue().setScale(0, RoundingMode.HALF_UP).min(promoEligible);
        }

        BigDecimal afterPromo = afterProductDiscounts.subtract(promoDiscount);
        BigDecimal shipping = lines.isEmpty() || afterPromo.compareTo(FREE_SHIPPING_FROM) >= 0
                ? BigDecimal.ZERO : SHIPPING_FEE;
        BigDecimal left = FREE_SHIPPING_FROM.subtract(afterPromo).max(BigDecimal.ZERO);
        int progress = afterPromo.multiply(HUNDRED).divide(FREE_SHIPPING_FROM, 0, RoundingMode.DOWN)
                .min(HUNDRED).intValue();

        return new CartTotals(listTotal, productDiscount, promoDiscount, shipping,
                afterPromo.add(shipping), left, progress);
    }
}
