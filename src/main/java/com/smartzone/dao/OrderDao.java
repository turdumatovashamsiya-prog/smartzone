package com.smartzone.dao;

import com.smartzone.model.Order;

import java.util.List;
import java.util.Optional;

public interface OrderDao {
    /** Inserts the order and its items and assigns id and order number. */
    Order insert(Order order);

    Optional<Order> findByNumber(String orderNumber);

    List<Order> findByUserId(long userId);

    Optional<Order> findById(long id);

    /** All orders, newest first; status null means every status. */
    List<Order> findAll(String status, String query);

    List<Order> findRecent(int limit);

    void updateStatus(long orderId, String status);

    /**
     * Sets stock_restored = TRUE only if it is still FALSE. Returns true for the one call that changed it,
     * so stock can never be returned twice, even if two administrators cancel at the same moment.
     */
    boolean markStockRestored(long orderId);

    void addHistory(long orderId, String status, String changedBy);

    /** Same, with an explicit time (used for demo data). */
    void addHistory(long orderId, String status, String changedBy, java.time.LocalDateTime at);

    /** True if the user has a not-cancelled order that contains the product. */
    boolean hasPurchased(long userId, long productId);
}
