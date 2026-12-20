package com.smartzone.dao;

import com.smartzone.dto.ProductFilter;
import com.smartzone.model.Product;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface ProductDao extends CrudDao<Product, Long> {
    List<Product> search(ProductFilter filter);

    Optional<Product> findBySlug(String slug);

    /** Brand name -> number of active products. */
    Map<String, Integer> countByBrand();

    /** Active products whose stock is at or below the minimum level. */
    List<Product> findLowStock();

    long count();

    /** Atomic: reduces stock only if enough units exist. Returns false if there is not enough stock. */
    boolean decreaseStock(long productId, int quantity);

    void increaseStock(long productId, int quantity);

    /** Admin list: inactive products too; query and categoryId are optional. */
    List<Product> findForAdmin(String query, Long categoryId);

    /** Sets the exact stock and minimum level (inventory screen). */
    void updateStock(long productId, int quantity, int minLevel);

    boolean existsBySlug(String slug, Long exceptId);

    boolean existsBySku(String sku, Long exceptId);

    /** True if any order line refers to the product (then it cannot be deleted, only hidden). */
    boolean isUsedInOrders(long productId);

    List<Product> findByIds(List<Long> ids);
}
