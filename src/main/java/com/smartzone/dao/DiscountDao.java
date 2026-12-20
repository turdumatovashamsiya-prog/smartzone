package com.smartzone.dao;

import com.smartzone.model.Discount;

import java.util.Optional;

public interface DiscountDao extends CrudDao<Discount, Long> {
    Optional<Discount> findByCode(String code);

    /** Adds 1 to used_count only while the usage limit is not reached. Returns false if the limit is reached. */
    boolean incrementUsage(long discountId);
}
