package com.smartzone.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * A product of the store. Money is BigDecimal. The stored price is the price WITHOUT discount;
 * the price the customer pays is calculated by {@link #getFinalPrice()}.
 */
public class Product {
    public static final String IN_STOCK = "IN";
    public static final String LOW_STOCK = "LOW";
    public static final String OUT_OF_STOCK = "OUT";

    public static final int HIT_POPULARITY = 85;
    public static final int INSTALLMENT_MONTHS = 12;

    private double averageRating;
    private int reviewCount;
    private Long id;
    private String slug;
    private String name;
    private String brand;
    private String description;
    private String image;
    private String sku;
    private Category category;
    private BigDecimal basePrice;
    private int discountPercent;
    private boolean active = true;
    private int popularity;
    private int stock;
    private int minStock = 5;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }

    public String getName() { return name; }
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Product name cannot be empty.");
        }
        this.name = name.trim();
    }

    public String getBrand() { return brand; }
    public void setBrand(String brand) {
        if (brand == null || brand.isBlank()) {
            throw new IllegalArgumentException("Brand cannot be empty.");
        }
        this.brand = brand.trim();
    }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    /** Seeded photos live in static/images/products; uploaded photos are stored as "/uploads/...". */
    /** True when the product has a real photo (a .jpg from the catalog or one uploaded in the admin panel). */
    public boolean hasPhoto() {
        return image != null && (image.startsWith("/uploads/") || image.endsWith(".jpg") || image.endsWith(".webp"));
    }

    public String getImageUrl() {
        if (image == null || image.isBlank()) return "/images/placeholder.svg";
        return image.startsWith("/") ? image : "/images/products/" + image;
    }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public BigDecimal getBasePrice() { return basePrice; }
    public void setBasePrice(BigDecimal basePrice) {
        if (basePrice == null || basePrice.signum() <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero.");
        }
        this.basePrice = basePrice;
    }

    public int getDiscountPercent() { return discountPercent; }
    public void setDiscountPercent(int discountPercent) {
        if (discountPercent < 0 || discountPercent > 100) {
            throw new IllegalArgumentException("Discount must be between 0 and 100.");
        }
        this.discountPercent = discountPercent;
    }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public int getPopularity() { return popularity; }
    public void setPopularity(int popularity) { this.popularity = popularity; }

    public int getStock() { return stock; }
    public void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative.");
        }
        this.stock = stock;
    }

    public int getMinStock() { return minStock; }
    public void setMinStock(int minStock) {
        if (minStock < 0) {
            throw new IllegalArgumentException("Minimum stock cannot be negative.");
        }
        this.minStock = minStock;
    }

    public boolean isDeal() {
        return active && discountPercent > 0;
    }

    /**
     * Price after the product discount: base * (100 - percent) / 100, rounded to the nearest 10 som.
     * Example: 87 990 with 10% -> 79 191 -> 79 190.
     */
    public BigDecimal getFinalPrice() {
        if (discountPercent <= 0) {
            return basePrice;
        }
        BigDecimal raw = basePrice
                .multiply(BigDecimal.valueOf(100L - discountPercent))
                .divide(BigDecimal.valueOf(100));
        return raw.divide(BigDecimal.TEN, 0, RoundingMode.HALF_UP).multiply(BigDecimal.TEN);
    }

    /** Average review rating (0 when there are no reviews) and number of reviews; read-only, filled by the DAO. */
    public double getAverageRating() { return averageRating; }
    public int getReviewCount() { return reviewCount; }
    public void setRating(double averageRating, int reviewCount) {
        this.averageRating = Math.max(0, Math.min(5, averageRating));
        this.reviewCount = Math.max(0, reviewCount);
    }

    /** Rounded rating for the stars (1..5). */
    public int getStars() { return (int) Math.round(averageRating); }

    /** "Хит продаж" badge: the most popular products. */
    public boolean isHit() { return popularity >= HIT_POPULARITY; }

    /** Monthly payment for the 12-month 0% installment shown on product cards, rounded up to 10 som. */
    public BigDecimal getMonthlyPayment() {
        return getFinalPrice().divide(BigDecimal.valueOf(INSTALLMENT_MONTHS * 10L), 0, RoundingMode.UP)
                .multiply(BigDecimal.TEN);
    }

    public String getStockStatus() {
        if (stock <= 0) return OUT_OF_STOCK;
        if (stock <= minStock) return LOW_STOCK;
        return IN_STOCK;
    }

    /** Products are equal if they have the same slug (the unique business key). */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product)) return false;
        return Objects.equals(slug, ((Product) o).slug);
    }

    @Override
    public int hashCode() { return Objects.hash(slug); }

    @Override
    public String toString() { return "Product{" + slug + ", " + getFinalPrice() + "}"; }
}
