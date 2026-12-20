package com.smartzone.dao;

import com.smartzone.model.Category;

import java.util.List;

public interface CategoryDao extends CrudDao<Category, Long> {
    /** All categories in display order, with the number of active products in each. */
    List<Category> findAllWithCounts();

    /** All products of the category, active or not. */
    int countProducts(long categoryId);

    boolean existsBySlug(String slug, Long exceptId);
}
