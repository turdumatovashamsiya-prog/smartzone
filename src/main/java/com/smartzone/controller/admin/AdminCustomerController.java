package com.smartzone.controller.admin;

import com.smartzone.model.User;
import com.smartzone.service.AddressService;
import com.smartzone.service.OrderService;
import com.smartzone.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/customers")
public class AdminCustomerController {
    private final UserService userService;
    private final OrderService orderService;
    private final AddressService addressService;

    public AdminCustomerController(UserService userService, OrderService orderService, AddressService addressService) {
        this.userService = userService;
        this.orderService = orderService;
        this.addressService = addressService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("customers", userService.customers(q));
        model.addAttribute("q", q);
        return "admin/customers";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable long id, Model model) {
        User user = userService.getById(id);
        model.addAttribute("customer", user);
        model.addAttribute("orders", orderService.listForUser(user.getUsername()));
        model.addAttribute("addresses", addressService.list(user.getUsername()));
        return "admin/customer";
    }

    @PostMapping("/{id}/enabled")
    public String setEnabled(@PathVariable long id, @RequestParam boolean enabled, RedirectAttributes redirect) {
        userService.setEnabled(id, enabled);
        redirect.addFlashAttribute("flash", enabled ? "flash.customer-unblocked" : "flash.customer-blocked");
        return "redirect:/admin/customers/" + id;
    }
}
