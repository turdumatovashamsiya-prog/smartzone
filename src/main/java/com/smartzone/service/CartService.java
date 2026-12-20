package com.smartzone.service;

import com.smartzone.dao.CartDao;
import com.smartzone.dao.ProductDao;
import com.smartzone.dao.UserDao;
import com.smartzone.dto.CartLine;
import com.smartzone.dto.CartTotals;
import com.smartzone.dto.CartView;
import com.smartzone.exception.InsufficientStockException;
import com.smartzone.exception.NotFoundException;
import com.smartzone.model.Discount;
import com.smartzone.model.Product;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class CartService {
    private static final int MAX_PER_PRODUCT = 99;

    private final CartDao cartDao;
    private final ProductDao productDao;
    private final UserDao userDao;
    private final PricingService pricingService;
    private final DiscountService discountService;

    public CartService(CartDao cartDao, ProductDao productDao, UserDao userDao,
                       PricingService pricingService, DiscountService discountService) {
        this.cartDao = cartDao;
        this.productDao = productDao;
        this.userDao = userDao;
        this.pricingService = pricingService;
        this.discountService = discountService;
    }

    public long userId(String username) {
        return userDao.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("Unknown user"))
                .getId();
    }

    /** Adds units to the cart. Never allows more units than the stock. */
    @Transactional
    public void add(String username, long productId, int quantity) {
        Product product = activeProduct(productId);
        long uid = userId(username);
        int wanted = cartDao.findByUser(uid).getOrDefault(productId, 0) + Math.max(1, quantity);
        checkStock(product, wanted);
        cartDao.setQuantity(uid, productId, Math.min(wanted, MAX_PER_PRODUCT));
    }

    /** Sets the exact quantity. Zero or less removes the product. */
    @Transactional
    public void setQuantity(String username, long productId, int quantity) {
        long uid = userId(username);
        if (quantity <= 0) {
            cartDao.remove(uid, productId);
            return;
        }
        checkStock(activeProduct(productId), quantity);
        cartDao.setQuantity(uid, productId, Math.min(quantity, MAX_PER_PRODUCT));
    }

    public void remove(String username, long productId) {
        cartDao.remove(userId(username), productId);
    }

    public int count(String username) {
        return userDao.findByUsername(username).map(u -> cartDao.countItems(u.getId())).orElse(0);
    }

    /** Builds the cart screen: lines, totals and the promo code if it is still valid. */
    @Transactional
    public CartView view(String username, String promoCode) {
        long uid = userId(username);
        List<CartLine> lines = new ArrayList<>();
        int count = 0;
        for (Map.Entry<Long, Integer> entry : cartDao.findByUser(uid).entrySet()) {
            Product p = productDao.findById(entry.getKey()).filter(Product::isActive).orElse(null);
            if (p == null) {
                cartDao.remove(uid, entry.getKey());   // product was deleted or deactivated
                continue;
            }
            lines.add(new CartLine(p, entry.getValue()));
            count += entry.getValue();
        }
        Discount promo = discountService.findValid(promoCode).orElse(null);
        CartTotals totals = pricingService.calculate(lines, promo);
        return new CartView(lines, totals, count, promo == null ? null : promo.getCode());
    }

    public void clear(long userId) {
        cartDao.clear(userId);
    }

    private Product activeProduct(long productId) {
        return productDao.findById(productId).filter(Product::isActive)
                .orElseThrow(() -> new NotFoundException("Product not found: " + productId));
    }

    private void checkStock(Product product, int wanted) {
        if (wanted > product.getStock()) {
            throw new InsufficientStockException(product.getName(), product.getStock());
        }
    }
}
