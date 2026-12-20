package com.smartzone.dao;

import java.util.Map;

public interface CartDao {
    /** productId -> quantity, in the order the products were added. */
    Map<Long, Integer> findByUser(long userId);

    /** Inserts or replaces the quantity of one product. */
    void setQuantity(long userId, long productId, int quantity);

    void remove(long userId, long productId);

    void clear(long userId);

    int countItems(long userId);
}
