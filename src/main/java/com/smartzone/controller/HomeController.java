package com.smartzone.controller;

import com.smartzone.service.CategoryService;
import com.smartzone.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {
    private static final int SECTION_SIZE = 8;

    private final ProductService productService;
    private final CategoryService categoryService;

    public HomeController(ProductService productService, CategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    @GetMapping("/")
    public String home(Model model) {
        var deals = productService.deals();
        model.addAttribute("deals", deals.size() > SECTION_SIZE ? deals.subList(0, SECTION_SIZE) : deals);
        model.addAttribute("popular", productService.popular(SECTION_SIZE));
        model.addAttribute("gaming", productService.topOfCategory("gaming", 4));
        var categories = categoryService.listWithCounts();
        model.addAttribute("categories", categories);
        model.addAttribute("productTotal", categories.stream().mapToInt(c -> c.getProductCount()).sum());
        model.addAttribute("covers", productService.categoryCovers());
        model.addAttribute("dealOfDay", productService.dealOfTheDay().orElse(null));
        model.addAttribute("brands", productService.brandCounts().keySet());
        model.addAttribute("heroSlugs", List.of("iphone-16-pro", "ps5-slim", "airpods-pro-2"));
        return "index";
    }
}
