package com.smartzone.model;

import java.util.Objects;

public class Category {
    private Long id;
    private String slug;
    private int sortOrder;
    /** Name typed by the administrator. Seeded categories leave it empty and use messages_*.properties. */
    private String name;
    /** Filled only by queries that count products (catalog sidebar). */
    private int productCount;

    public Category() { }

    public Category(Long id, String slug) {
        this.id = id;
        this.slug = slug;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }

    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name == null || name.isBlank() ? null : name.trim(); }

    public int getProductCount() { return productCount; }
    public void setProductCount(int productCount) { this.productCount = productCount; }

    /** Key of the translated name in messages_*.properties. */
    public String getMessageKey() { return "category." + slug; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Category)) return false;
        return Objects.equals(slug, ((Category) o).slug);
    }

    @Override
    public int hashCode() { return Objects.hash(slug); }

    @Override
    public String toString() { return "Category{" + slug + "}"; }
}
