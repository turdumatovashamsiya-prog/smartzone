package com.smartzone.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * A customer's rating of a product. Users and products are N:M (one user reviews many products,
 * one product has reviews from many users); Review is the association class that stores the extra data.
 */
public class Review {
    public static final int MIN_RATING = 1;
    public static final int MAX_RATING = 5;

    private Long id;
    private long productId;
    private long userId;
    private int rating;
    private String text;
    private LocalDateTime createdAt;
    /** Filled by queries for display only. */
    private String authorName;
    private String productName;
    private String productSlug;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public long getProductId() { return productId; }
    public void setProductId(long productId) { this.productId = productId; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    public int getRating() { return rating; }
    public void setRating(int rating) {
        if (rating < MIN_RATING || rating > MAX_RATING) {
            throw new IllegalArgumentException("Rating must be between 1 and 5.");
        }
        this.rating = rating;
    }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getProductSlug() { return productSlug; }
    public void setProductSlug(String productSlug) { this.productSlug = productSlug; }

    /** Business key: one review per (product, user). */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Review other)) return false;
        return productId == other.productId && userId == other.userId;
    }

    @Override
    public int hashCode() { return Objects.hash(productId, userId); }

    @Override
    public String toString() { return "Review{product=" + productId + ", user=" + userId + ", " + rating + "★}"; }
}
