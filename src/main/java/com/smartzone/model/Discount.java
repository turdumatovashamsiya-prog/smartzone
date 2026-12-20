package com.smartzone.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/** A promo code. productId / categoryId are optional scopes; both null means the whole cart. */
public class Discount {
    private Long id;
    private String code;
    private DiscountType type = DiscountType.PERCENT;
    private BigDecimal value;
    private LocalDateTime startsAt;
    private LocalDateTime endsAt;
    private Integer usageLimit;
    private int usedCount;
    private boolean active = true;
    private Long productId;
    private Long categoryId;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code == null ? null : code.trim().toUpperCase(); }

    public DiscountType getType() { return type; }
    public void setType(DiscountType type) { this.type = Objects.requireNonNull(type); }

    public BigDecimal getValue() { return value; }
    public void setValue(BigDecimal value) {
        if (value == null || value.signum() <= 0) {
            throw new IllegalArgumentException("Discount value must be greater than zero.");
        }
        if (type == DiscountType.PERCENT && value.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("Percent discount cannot exceed 100.");
        }
        this.value = value;
    }

    public LocalDateTime getStartsAt() { return startsAt; }
    public void setStartsAt(LocalDateTime startsAt) { this.startsAt = startsAt; }

    public LocalDateTime getEndsAt() { return endsAt; }
    public void setEndsAt(LocalDateTime endsAt) { this.endsAt = endsAt; }

    public Integer getUsageLimit() { return usageLimit; }
    public void setUsageLimit(Integer usageLimit) { this.usageLimit = usageLimit; }

    public int getUsedCount() { return usedCount; }
    public void setUsedCount(int usedCount) { this.usedCount = usedCount; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }

    public boolean appliesTo(Product p) {
        if (productId == null && categoryId == null) return true;
        if (productId != null && productId.equals(p.getId())) return true;
        return categoryId != null && p.getCategory() != null && categoryId.equals(p.getCategory().getId());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Discount)) return false;
        return Objects.equals(code, ((Discount) o).code);
    }

    @Override
    public int hashCode() { return Objects.hash(code); }

    @Override
    public String toString() { return "Discount{" + code + ", " + type + " " + value + "}"; }
}
