package com.smartzone.controller;

import com.smartzone.dto.ProductFilter;
import com.smartzone.model.Product;
import com.smartzone.service.CategoryService;
import com.smartzone.service.ReviewService;
import jakarta.servlet.http.HttpServletRequest;
import com.smartzone.service.ProductService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class CatalogController {
    private final ProductService productService;
    private final CategoryService categoryService;
    private final ReviewService reviewService;
    private final String saleEndsAt;

    public CatalogController(ProductService productService, CategoryService categoryService, ReviewService reviewService,
                             @Value("${smartzone.sale.ends-at}") String saleEndsAt) {
        this.reviewService = reviewService;
        this.productService = productService;
        this.categoryService = categoryService;
        this.saleEndsAt = saleEndsAt;
    }

    @GetMapping("/catalog")
    public String catalog(@ModelAttribute("filter") ProductFilter filter, Model model) {
        model.addAttribute("products", productService.search(filter));
        model.addAttribute("categories", categoryService.listWithCounts());
        model.addAttribute("brands", productService.brandCounts());
        return "catalog";
    }

    @GetMapping("/deals")
    public String deals(Model model) {
        model.addAttribute("deals", productService.deals());
        model.addAttribute("saleEndsAt", saleEndsAt);
        return "deals";
    }

    @GetMapping("/product/{slug}")
    public String product(@PathVariable String slug, Principal principal, HttpServletRequest request, Model model) {
        Product product = productService.getBySlug(slug);
        model.addAttribute("product", product);
        model.addAttribute("similar", productService.similar(product, 4));
        model.addAttribute("reviews", reviewService.forProduct(product.getId()));
        model.addAttribute("rating", reviewService.summary(product.getId()));
        boolean customer = request.isUserInRole("USER");
        model.addAttribute("canReview", customer && reviewService.canReview(principal.getName(), product.getId()));
        model.addAttribute("ownReview", customer ? reviewService.own(principal.getName(), product.getId()).orElse(null) : null);
        return "product";
    }

    /** Rating 1..5 and an optional text. ReviewService checks that the customer really bought the product. */
    @PostMapping("/product/{slug}/review")
    public String review(@PathVariable String slug, @RequestParam int rating,
                         @RequestParam(required = false) String text, Principal principal, RedirectAttributes redirect) {
        Product product = productService.getBySlug(slug);
        reviewService.save(principal.getName(), product.getId(), rating, text);
        redirect.addFlashAttribute("flash", "flash.review-saved");
        return "redirect:/product/" + slug + "#reviews";
    }
}
