package com.smartzone.controller.admin;

import com.smartzone.model.Order;
import com.smartzone.model.OrderStatus;
import com.smartzone.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/admin/orders")
public class AdminOrderController {
    private final OrderService orderService;

    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String status, @RequestParam(required = false) String q,
                       Model model) {
        String clean = status != null && isStatus(status) ? status : null;
        model.addAttribute("orders", orderService.listAll(clean, q));
        model.addAttribute("statuses", OrderStatus.values());
        model.addAttribute("status", clean);
        model.addAttribute("q", q);
        return "admin/orders";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable long id, Model model) {
        Order order = orderService.getById(id);
        model.addAttribute("order", order);
        model.addAttribute("customer", orderService.customerOf(order));
        return "admin/order";
    }

    /** Only the next statuses of OrderStatus.next() are accepted; CANCELLED returns the units to stock once. */
    @PostMapping("/{id}/status")
    public String changeStatus(@PathVariable long id, @RequestParam OrderStatus status, Principal principal,
                               RedirectAttributes redirect) {
        orderService.changeStatus(id, status, principal.getName());
        redirect.addFlashAttribute("flash", status == OrderStatus.CANCELLED ? "flash.order-cancelled-stock" : "flash.status-saved");
        return "redirect:/admin/orders/" + id;
    }

    private static boolean isStatus(String value) {
        for (OrderStatus s : OrderStatus.values()) {
            if (s.name().equals(value)) return true;
        }
        return false;
    }
}
