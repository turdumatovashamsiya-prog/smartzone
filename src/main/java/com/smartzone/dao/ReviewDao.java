package com.smartzone.dao;

import com.smartzone.dto.RatingSummary;
import com.smartzone.model.Review;

import java.util.List;
import java.util.Optional;

public interface ReviewDao extends CrudDao<Review, Long> {
    List<Review> findByProduct(long productId);

    List<Review> findByUser(long userId);

    Optional<Review> findByUserAndProduct(long userId, long productId);

    RatingSummary summary(long productId);
}
