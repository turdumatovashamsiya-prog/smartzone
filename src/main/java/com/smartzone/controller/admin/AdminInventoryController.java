package com.smartzone.controller.admin;

import com.smartzone.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Warehouse: quantity on hand, minimum level, goods receipt. */
@Controller
@RequestMapping("/admin/inventory")
public class AdminInventoryController {
    private final ProductService productService;

    public AdminInventoryController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "false") boolean low, @RequestParam(required = false) String q,
                       Model model) {
        model.addAttribute("products", low ? productService.lowStock() : productService.listForAdmin(q, null));
        model.addAttribute("lowCount", productService.lowStock().size());
        model.addAttribute("low", low);
        model.addAttribute("q", q);
        return "admin/inventory";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable long id, @RequestParam int quantity, @RequestParam int minLevel,
                         RedirectAttributes redirect) {
        productService.setStock(id, quantity, minLevel);
        redirect.addFlashAttribute("flash", "flash.stock-saved");
        return "redirect:/admin/inventory";
    }

    @PostMapping("/{id}/receive")
    public String receive(@PathVariable long id, @RequestParam int units, RedirectAttributes redirect) {
        productService.receive(id, units);
        redirect.addFlashAttribute("flash", "flash.stock-received");
        return "redirect:/admin/inventory";
    }
}
