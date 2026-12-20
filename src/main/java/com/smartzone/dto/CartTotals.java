package com.smartzone.dto;

import java.math.BigDecimal;

public class CartTotals {
    private final BigDecimal listTotal;
    private final BigDecimal productDiscount;
    private final BigDecimal promoDiscount;
    private final BigDecimal shipping;
    private final BigDecimal total;
    private final BigDecimal freeShippingLeft;
    private final int shippingProgress;

    public CartTotals(BigDecimal listTotal, BigDecimal productDiscount, BigDecimal promoDiscount,
                      BigDecimal shipping, BigDecimal total, BigDecimal freeShippingLeft, int shippingProgress) {
        this.listTotal = listTotal;
        this.productDiscount = productDiscount;
        this.promoDiscount = promoDiscount;
        this.shipping = shipping;
        this.total = total;
        this.freeShippingLeft = freeShippingLeft;
        this.shippingProgress = shippingProgress;
    }

    /** Sum of base prices, before any discount. */
    public BigDecimal getListTotal() { return listTotal; }
    public BigDecimal getProductDiscount() { return productDiscount; }
    public BigDecimal getPromoDiscount() { return promoDiscount; }
    public BigDecimal getShipping() { return shipping; }
    public BigDecimal getTotal() { return total; }
    public BigDecimal getFreeShippingLeft() { return freeShippingLeft; }
    public int getShippingProgress() { return shippingProgress; }
    public boolean isFreeShipping() { return freeShippingLeft.signum() == 0; }
    /** Everything taken off the list price. */
    public BigDecimal getTotalDiscount() { return productDiscount.add(promoDiscount); }
}
