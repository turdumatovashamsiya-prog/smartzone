package com.smartzone.service;

import com.smartzone.dao.OrderDao;
import com.smartzone.dao.ProductDao;
import com.smartzone.dao.ReviewDao;
import com.smartzone.dto.RatingSummary;
import com.smartzone.exception.NotFoundException;
import com.smartzone.exception.OperationNotAllowedException;
import com.smartzone.exception.ValidationException;
import com.smartzone.model.Product;
import com.smartzone.model.Review;
import com.smartzone.model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Reviews and ratings. Rules: only a customer who bought the product (order not cancelled) can review it,
 * one review per product (writing again updates it), rating 1..5, text up to 1000 characters.
 */
@Service
public class ReviewService {
    public static final int MAX_TEXT = 1000;

    private final ReviewDao reviewDao;
    private final OrderDao orderDao;
    private final ProductDao productDao;
    private final UserService userService;

    public ReviewService(ReviewDao reviewDao, OrderDao orderDao, ProductDao productDao, UserService userService) {
        this.reviewDao = reviewDao;
        this.orderDao = orderDao;
        this.productDao = productDao;
        this.userService = userService;
    }

    public List<Review> forProduct(long productId) {
        return reviewDao.findByProduct(productId);
    }

    public RatingSummary summary(long productId) {
        return reviewDao.summary(productId);
    }

    public List<Review> byUser(String username) {
        return reviewDao.findByUser(userService.getByUsername(username).getId());
    }

    public Optional<Review> own(String username, long productId) {
        return reviewDao.findByUserAndProduct(userService.getByUsername(username).getId(), productId);
    }

    public boolean canReview(String username, long productId) {
        return orderDao.hasPurchased(userService.getByUsername(username).getId(), productId);
    }

    @Transactional
    public Review save(String username, long productId, int rating, String text) {
        Product product = productDao.findById(productId)
                .orElseThrow(() -> new NotFoundException("Product not found: " + productId));
        User user = userService.getByUsername(username);
        if (!orderDao.hasPurchased(user.getId(), product.getId())) {
            throw new OperationNotAllowedException("error.review.not-bought");
        }
        if (rating < Review.MIN_RATING || rating > Review.MAX_RATING) {
            throw new ValidationException(Map.of("rating", "error.review.rating"));
        }
        String clean = text == null ? "" : text.trim();
        if (clean.length() > MAX_TEXT) {
            throw new ValidationException(Map.of("text", "error.review.text"));
        }
        Review review = reviewDao.findByUserAndProduct(user.getId(), product.getId()).orElseGet(Review::new);
        review.setProductId(product.getId());
        review.setUserId(user.getId());
        review.setRating(rating);
        review.setText(clean.isEmpty() ? null : clean);
        return reviewDao.save(review);
    }

    @Transactional
    public void delete(String username, long reviewId) {
        long userId = userService.getByUsername(username).getId();
        Review review = reviewDao.findById(reviewId)
                .filter(r -> r.getUserId() == userId)
                .orElseThrow(() -> new NotFoundException("Review not found"));
        reviewDao.deleteById(review.getId());
    }
}
