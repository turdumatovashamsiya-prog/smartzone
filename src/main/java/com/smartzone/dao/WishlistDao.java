package com.smartzone.dao;

import java.util.List;
import java.util.Set;

/** The wishlist is the N:M link table users <-> products. */
public interface WishlistDao {
    void add(long userId, long productId);

    void remove(long userId, long productId);

    boolean contains(long userId, long productId);

    /** Product ids in the order they were added, newest first. */
    List<Long> findProductIds(long userId);

    Set<Long> findProductIdSet(long userId);
}
