package com.smartzone.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Order {
    private Long id;
    private String orderNumber;
    private long userId;
    private OrderStatus status = OrderStatus.PENDING;
    private BigDecimal subtotal = BigDecimal.ZERO;
    private BigDecimal discountTotal = BigDecimal.ZERO;
    private BigDecimal shipping = BigDecimal.ZERO;
    private BigDecimal total = BigDecimal.ZERO;
    private String fullName;
    private String phone;
    private String address;
    private String paymentMethod;
    private String cardLast4;
    private String promoCode;
    private LocalDateTime createdAt;
    private boolean stockRestored;
    /** 1:N Order -> OrderItem. */
    private final List<OrderItem> items = new ArrayList<>();
    /** 1:N Order -> status history. */
    private final List<OrderStatusChange> history = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = Objects.requireNonNull(status); }

    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }

    public BigDecimal getDiscountTotal() { return discountTotal; }
    public void setDiscountTotal(BigDecimal discountTotal) { this.discountTotal = discountTotal; }

    public BigDecimal getShipping() { return shipping; }
    public void setShipping(BigDecimal shipping) { this.shipping = shipping; }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getCardLast4() { return cardLast4; }
    public void setCardLast4(String cardLast4) { this.cardLast4 = cardLast4; }

    public String getPromoCode() { return promoCode; }
    public void setPromoCode(String promoCode) { this.promoCode = promoCode; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public boolean isStockRestored() { return stockRestored; }
    public void setStockRestored(boolean stockRestored) { this.stockRestored = stockRestored; }

    public List<OrderItem> getItems() { return Collections.unmodifiableList(items); }
    public void addItem(OrderItem item) { items.add(Objects.requireNonNull(item)); }

    public List<OrderStatusChange> getHistory() { return Collections.unmodifiableList(history); }
    public void addHistory(OrderStatusChange change) { history.add(Objects.requireNonNull(change)); }

    /** Number of units in the order. */
    public int getItemCount() { return items.stream().mapToInt(OrderItem::getQuantity).sum(); }

    /** The customer may cancel the order himself only while the shop has not started working on it. */
    public boolean isCancellableByCustomer() { return status == OrderStatus.PENDING; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Order)) return false;
        return Objects.equals(orderNumber, ((Order) o).orderNumber);
    }

    @Override
    public int hashCode() { return Objects.hash(orderNumber); }

    @Override
    public String toString() { return "Order{" + orderNumber + ", " + status + ", " + total + "}"; }
}
