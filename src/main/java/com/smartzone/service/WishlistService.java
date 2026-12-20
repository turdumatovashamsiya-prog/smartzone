package com.smartzone.service;

import com.smartzone.dao.ProductDao;
import com.smartzone.dao.WishlistDao;
import com.smartzone.exception.NotFoundException;
import com.smartzone.model.Product;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class WishlistService {
    private final WishlistDao wishlistDao;
    private final ProductDao productDao;
    private final UserService userService;

    public WishlistService(WishlistDao wishlistDao, ProductDao productDao, UserService userService) {
        this.wishlistDao = wishlistDao;
        this.productDao = productDao;
        this.userService = userService;
    }

    /** Active products in the user's wishlist. */
    public List<Product> list(String username) {
        long userId = userService.getByUsername(username).getId();
        return productDao.findByIds(wishlistDao.findProductIds(userId)).stream().filter(Product::isActive).toList();
    }

    public Set<Long> ids(String username) {
        return wishlistDao.findProductIdSet(userService.getByUsername(username).getId());
    }

    /** Adds the product if it is not in the wishlist, removes it otherwise. Returns true if it is now in the list. */
    public boolean toggle(String username, long productId) {
        productDao.findById(productId).filter(Product::isActive)
                .orElseThrow(() -> new NotFoundException("Product not found: " + productId));
        long userId = userService.getByUsername(username).getId();
        if (wishlistDao.contains(userId, productId)) {
            wishlistDao.remove(userId, productId);
            return false;
        }
        wishlistDao.add(userId, productId);
        return true;
    }
}
