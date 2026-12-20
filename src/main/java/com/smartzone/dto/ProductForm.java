package com.smartzone.dto;

import java.math.BigDecimal;

/** What the admin types into the product form. Kept apart from Product so a half-filled form never becomes an entity. */
public class ProductForm {
    private Long id;
    private String name;
    private String slug;
    private String brand;
    private Long categoryId;
    private String description;
    private BigDecimal basePrice;
    private Integer discountPercent = 0;
    private Integer stock = 0;
    private Integer minStock = 5;
    private String sku;
    private boolean active = true;
    private String image;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getBasePrice() { return basePrice; }
    public void setBasePrice(BigDecimal basePrice) { this.basePrice = basePrice; }
    public Integer getDiscountPercent() { return discountPercent; }
    public void setDiscountPercent(Integer discountPercent) { this.discountPercent = discountPercent; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public Integer getMinStock() { return minStock; }
    public void setMinStock(Integer minStock) { this.minStock = minStock; }
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }
}
