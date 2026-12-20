package com.smartzone.controller;

import com.smartzone.dto.CartView;
import com.smartzone.exception.InsufficientStockException;
import com.smartzone.exception.ValidationException;
import com.smartzone.model.Discount;
import com.smartzone.service.CartService;
import com.smartzone.service.DiscountService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.URI;
import java.security.Principal;

@Controller
@RequestMapping("/cart")
public class CartController {
    static final String PROMO_SESSION = "promo";

    private final CartService cartService;
    private final DiscountService discountService;

    public CartController(CartService cartService, DiscountService discountService) {
        this.cartService = cartService;
        this.discountService = discountService;
    }

    @GetMapping
    public String cart(Principal principal, HttpSession session, Model model) {
        String code = (String) session.getAttribute(PROMO_SESSION);
        CartView view = cartService.view(principal.getName(), code);
        if (code != null && view.getPromoCode() == null) {
            session.removeAttribute(PROMO_SESSION);   // the code expired or was used up meanwhile
        }
        model.addAttribute("cart", view);
        return "cart";
    }

    @PostMapping("/add")
    public String add(@RequestParam long productId, @RequestParam(defaultValue = "1") int quantity,
                      @RequestHeader(value = "Referer", required = false) String referer,
                      Principal principal, RedirectAttributes redirect) {
        try {
            cartService.add(principal.getName(), productId, quantity);
            redirect.addFlashAttribute("flash", "flash.added");
        } catch (InsufficientStockException e) {
            redirect.addFlashAttribute("flash", "flash.stock");
            redirect.addFlashAttribute("flashType", "err");
        }
        return backTo(referer);
    }

    @PostMapping("/update")
    public String update(@RequestParam long productId, @RequestParam int quantity,
                         Principal principal, RedirectAttributes redirect) {
        try {
            cartService.setQuantity(principal.getName(), productId, quantity);
        } catch (InsufficientStockException e) {
            redirect.addFlashAttribute("flash", "flash.stock");
            redirect.addFlashAttribute("flashType", "err");
        }
        return "redirect:/cart";
    }

    @PostMapping("/remove")
    public String remove(@RequestParam long productId, Principal principal) {
        cartService.remove(principal.getName(), productId);
        return "redirect:/cart";
    }

    @PostMapping("/promo")
    public String applyPromo(@RequestParam String code, HttpSession session, RedirectAttributes redirect) {
        try {
            Discount promo = discountService.requireValid(code);
            session.setAttribute(PROMO_SESSION, promo.getCode());
            redirect.addFlashAttribute("flash", "flash.promo-applied");
        } catch (ValidationException e) {
            redirect.addFlashAttribute("flash", e.getErrors().get("promo"));
            redirect.addFlashAttribute("flashType", "err");
        }
        return "redirect:/cart";
    }

    @PostMapping("/promo/remove")
    public String removePromo(HttpSession session) {
        session.removeAttribute(PROMO_SESSION);
        return "redirect:/cart";
    }

    /** Back to the page where the button was pressed. Only the path and query are used, never a foreign host. */
    private String backTo(String referer) {
        if (referer != null) {
            try {
                URI uri = URI.create(referer);
                String path = uri.getRawPath();
                if (path != null && path.startsWith("/") && !path.startsWith("//")) {
                    return "redirect:" + path + (uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery());
                }
            } catch (IllegalArgumentException ignored) {
                // malformed header: use the default below
            }
        }
        return "redirect:/catalog";
    }
}
