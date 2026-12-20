package com.smartzone.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/** Catalog query parameters: /catalog?category=...&brands=...&minPrice=...&sort=... */
public class ProductFilter {
    private static final Set<String> SORTS = Set.of("popular", "price_asc", "price_desc", "new");

    private String category;
    private List<String> brands;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private boolean onlyDeals;
    private String q;
    private String sort = "popular";
    private String view = "grid";

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public List<String> getBrands() { return brands; }
    public void setBrands(List<String> brands) { this.brands = brands; }

    public BigDecimal getMinPrice() { return minPrice; }
    public void setMinPrice(BigDecimal minPrice) { this.minPrice = minPrice; }

    public BigDecimal getMaxPrice() { return maxPrice; }
    public void setMaxPrice(BigDecimal maxPrice) { this.maxPrice = maxPrice; }

    public boolean isOnlyDeals() { return onlyDeals; }
    public void setOnlyDeals(boolean onlyDeals) { this.onlyDeals = onlyDeals; }

    public String getQ() { return q; }
    public void setQ(String q) { this.q = q; }

    public String getSort() { return sort; }
    /** Unknown values fall back to "popular", so the SQL ORDER BY is always one of our own. */
    public void setSort(String sort) { this.sort = SORTS.contains(sort) ? sort : "popular"; }

    public String getView() { return view; }
    public void setView(String view) { this.view = "list".equals(view) ? "list" : "grid"; }
}
