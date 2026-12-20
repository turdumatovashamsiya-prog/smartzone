package com.smartzone.controller;

import com.smartzone.dto.CartView;
import com.smartzone.dto.CheckoutForm;
import com.smartzone.exception.InsufficientStockException;
import com.smartzone.exception.ValidationException;
import com.smartzone.model.Order;
import com.smartzone.model.Address;
import com.smartzone.service.AddressService;
import com.smartzone.service.CartService;
import com.smartzone.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@Controller
public class CheckoutController {
    private final CartService cartService;
    private final OrderService orderService;
    private final AddressService addressService;

    public CheckoutController(CartService cartService, OrderService orderService, AddressService addressService) {
        this.cartService = cartService;
        this.orderService = orderService;
        this.addressService = addressService;
    }

    /** Saved addresses as quick buttons above the address fields. */
    @ModelAttribute("addresses")
    public List<Address> addresses(Principal principal) {
        return addressService.list(principal.getName());
    }

    @GetMapping("/checkout")
    public String form(Principal principal, HttpSession session, Model model) {
        CartView cart = cartService.view(principal.getName(), (String) session.getAttribute(CartController.PROMO_SESSION));
        if (cart.isEmpty()) {
            return "redirect:/cart";
        }
        model.addAttribute("cart", cart);
        model.addAttribute("form", orderService.prefill(principal.getName()));
        model.addAttribute("errors", Map.of());
        return "checkout";
    }

    @PostMapping("/checkout")
    public String place(@ModelAttribute("form") CheckoutForm form, Principal principal, HttpSession session,
                        Model model, RedirectAttributes redirect) {
        String promo = (String) session.getAttribute(CartController.PROMO_SESSION);
        try {
            Order order = orderService.placeOrder(principal.getName(), form, promo);
            session.removeAttribute(CartController.PROMO_SESSION);
            return "redirect:/checkout/success/" + order.getOrderNumber();
        } catch (ValidationException e) {
            form.clearCardData();
            model.addAttribute("cart", cartService.view(principal.getName(), promo));
            model.addAttribute("errors", e.getErrors());
            return "checkout";
        } catch (InsufficientStockException e) {
            redirect.addFlashAttribute("flash", "flash.stock-order");
            redirect.addFlashAttribute("flashType", "err");
            return "redirect:/cart";
        }
    }

    @GetMapping("/checkout/success/{number}")
    public String success(@PathVariable String number, Principal principal, Model model) {
        model.addAttribute("order", orderService.getForUser(principal.getName(), number));
        return "checkout-success";
    }
}
