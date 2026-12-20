package com.smartzone.controller;

import com.smartzone.exception.NotFoundException;
import com.smartzone.service.CategoryService;
import com.smartzone.service.ProductService;
import com.smartzone.service.SubscriptionService;
import com.smartzone.exception.ValidationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Set;

@Controller
public class InfoController {
    private static final Set<String> TOPICS =
            Set.of("about", "contacts", "delivery", "returns", "warranty", "faq", "careers");

    private final SubscriptionService subscriptionService;
    private final ProductService productService;
    private final CategoryService categoryService;

    public InfoController(SubscriptionService subscriptionService, ProductService productService,
                          CategoryService categoryService) {
        this.subscriptionService = subscriptionService;
        this.productService = productService;
        this.categoryService = categoryService;
    }

    @GetMapping("/info/{topic}")
    public String info(@PathVariable String topic, Model model) {
        if (!TOPICS.contains(topic)) {
            throw new NotFoundException("Unknown page: " + topic);
        }
        model.addAttribute("topic", topic);
        if ("about".equals(topic)) {
            // real numbers from the database next to the company facts
            model.addAttribute("productTotal",
                    categoryService.listWithCounts().stream().mapToInt(c -> c.getProductCount()).sum());
            model.addAttribute("brands", productService.brandCounts().keySet());
            return "about";
        }
        return "info";
    }

    @PostMapping("/subscribe")
    public String subscribe(@RequestParam String email, RedirectAttributes redirect) {
        try {
            subscriptionService.subscribe(email);
            redirect.addFlashAttribute("flash", "flash.subscribed");
        } catch (ValidationException e) {
            redirect.addFlashAttribute("flash", "flash.subscribe-error");
        }
        return "redirect:/";
    }
}
