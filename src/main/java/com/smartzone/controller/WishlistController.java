package com.smartzone.controller;

import com.smartzone.service.WishlistService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class WishlistController {
    private final WishlistService wishlistService;

    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    @GetMapping("/wishlist")
    public String wishlist(Principal principal, Model model) {
        model.addAttribute("products", wishlistService.list(principal.getName()));
        model.addAttribute("section", "wishlist");
        return "account/wishlist";
    }

    @PostMapping("/wishlist/toggle")
    public String toggle(@RequestParam long productId, Principal principal,
                         @RequestHeader(value = "Referer", required = false) String referer, RedirectAttributes redirect) {
        boolean added = wishlistService.toggle(principal.getName(), productId);
        redirect.addFlashAttribute("flash", added ? "flash.wish-added" : "flash.wish-removed");
        return Redirects.backTo(referer, "/wishlist");
    }
}
