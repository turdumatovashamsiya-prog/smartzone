package com.smartzone.controller;

import com.smartzone.dto.PasswordForm;
import com.smartzone.dto.ProfileForm;
import com.smartzone.exception.ValidationException;
import com.smartzone.model.Address;
import com.smartzone.service.AddressService;
import com.smartzone.service.OrderService;
import com.smartzone.service.ReviewService;
import com.smartzone.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.Map;

/**
 * Personal account of a customer (ROLE_USER only, see SecurityConfig).
 * Every service call gets principal.getName(), so a customer can only ever read or change his own data.
 */
@Controller
@RequestMapping("/account")
public class AccountController {
    private final UserService userService;
    private final OrderService orderService;
    private final AddressService addressService;
    private final ReviewService reviewService;

    public AccountController(UserService userService, OrderService orderService,
                             AddressService addressService, ReviewService reviewService) {
        this.userService = userService;
        this.orderService = orderService;
        this.addressService = addressService;
        this.reviewService = reviewService;
    }

    // ---------------------------------------------------------------- profile and password

    @GetMapping
    public String profile(Principal principal, Model model) {
        fillProfilePage(principal, model, userService.profileOf(principal.getName()), Map.of(), Map.of());
        return "account/profile";
    }

    @PostMapping("/profile")
    public String saveProfile(@ModelAttribute("profile") ProfileForm form, Principal principal, Model model,
                              RedirectAttributes redirect) {
        try {
            userService.updateProfile(principal.getName(), form);
            redirect.addFlashAttribute("flash", "flash.profile-saved");
            return "redirect:/account";
        } catch (ValidationException e) {
            fillProfilePage(principal, model, form, e.getErrors(), Map.of());
            return "account/profile";
        }
    }

    @PostMapping("/password")
    public String changePassword(@ModelAttribute PasswordForm form, Principal principal, Model model,
                                 RedirectAttributes redirect) {
        try {
            userService.changePassword(principal.getName(), form);
            redirect.addFlashAttribute("flash", "flash.password-changed");
            return "redirect:/account";
        } catch (ValidationException e) {
            fillProfilePage(principal, model, userService.profileOf(principal.getName()), Map.of(), e.getErrors());
            return "account/profile";
        }
    }

    private void fillProfilePage(Principal principal, Model model, ProfileForm form,
                                 Map<String, String> errors, Map<String, String> passwordErrors) {
        model.addAttribute("user", userService.getByUsername(principal.getName()));
        model.addAttribute("profile", form);
        model.addAttribute("errors", errors);
        model.addAttribute("passwordErrors", passwordErrors);
        model.addAttribute("section", "profile");
    }

    // ---------------------------------------------------------------- orders

    @GetMapping("/orders")
    public String orders(Principal principal, Model model) {
        model.addAttribute("orders", orderService.listForUser(principal.getName()));
        model.addAttribute("section", "orders");
        return "account/orders";
    }

    @GetMapping("/orders/{number}")
    public String order(@PathVariable String number, Principal principal, Model model) {
        model.addAttribute("order", orderService.getForUser(principal.getName(), number));
        model.addAttribute("section", "orders");
        return "account/order";
    }

    @PostMapping("/orders/{number}/cancel")
    public String cancel(@PathVariable String number, Principal principal, RedirectAttributes redirect) {
        orderService.cancelByCustomer(principal.getName(), number);
        redirect.addFlashAttribute("flash", "flash.order-cancelled");
        return "redirect:/account/orders/" + number;
    }

    // ---------------------------------------------------------------- addresses

    @GetMapping("/addresses")
    public String addresses(Principal principal, Model model) {
        fillAddressPage(principal, model, new Address(), Map.of());
        return "account/addresses";
    }

    @PostMapping("/addresses")
    public String addAddress(@ModelAttribute("address") Address address, Principal principal, Model model,
                             RedirectAttributes redirect) {
        try {
            addressService.add(principal.getName(), address);
            redirect.addFlashAttribute("flash", "flash.address-saved");
            return "redirect:/account/addresses";
        } catch (ValidationException e) {
            fillAddressPage(principal, model, address, e.getErrors());
            return "account/addresses";
        }
    }

    @PostMapping("/addresses/{id}/default")
    public String makeDefault(@PathVariable long id, Principal principal) {
        addressService.makeDefault(principal.getName(), id);
        return "redirect:/account/addresses";
    }

    @PostMapping("/addresses/{id}/delete")
    public String deleteAddress(@PathVariable long id, Principal principal, RedirectAttributes redirect) {
        addressService.delete(principal.getName(), id);
        redirect.addFlashAttribute("flash", "flash.address-deleted");
        return "redirect:/account/addresses";
    }

    private void fillAddressPage(Principal principal, Model model, Address form, Map<String, String> errors) {
        model.addAttribute("addresses", addressService.list(principal.getName()));
        model.addAttribute("address", form);
        model.addAttribute("errors", errors);
        model.addAttribute("maxAddresses", AddressService.MAX_ADDRESSES);
        model.addAttribute("section", "addresses");
    }

    // ---------------------------------------------------------------- reviews

    @GetMapping("/reviews")
    public String reviews(Principal principal, Model model) {
        model.addAttribute("reviews", reviewService.byUser(principal.getName()));
        model.addAttribute("section", "reviews");
        return "account/reviews";
    }

    @PostMapping("/reviews/{id}/delete")
    public String deleteReview(@PathVariable long id, Principal principal, RedirectAttributes redirect) {
        reviewService.delete(principal.getName(), id);
        redirect.addFlashAttribute("flash", "flash.review-deleted");
        return "redirect:/account/reviews";
    }
}
