package com.smartzone.controller;

import com.smartzone.service.CartService;
import com.smartzone.service.WishlistService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.security.Principal;
import java.util.Set;

/** Puts the cart counter and the wishlist ids (filled hearts on product cards) into every page. */
@ControllerAdvice
public class GlobalModelAdvice {
    private final CartService cartService;
    private final WishlistService wishlistService;

    public GlobalModelAdvice(CartService cartService, WishlistService wishlistService) {
        this.cartService = cartService;
        this.wishlistService = wishlistService;
    }

    @ModelAttribute("cartCount")
    public int cartCount(Principal principal, HttpServletRequest request) {
        return principal == null || !request.isUserInRole("USER") ? 0 : cartService.count(principal.getName());
    }

    @ModelAttribute("wishlistIds")
    public Set<Long> wishlistIds(Principal principal, HttpServletRequest request) {
        return principal == null || !request.isUserInRole("USER") ? Set.of() : wishlistService.ids(principal.getName());
    }
}
