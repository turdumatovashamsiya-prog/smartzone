package com.smartzone.controller.admin;

import com.smartzone.dto.ProductForm;
import com.smartzone.exception.ValidationException;
import com.smartzone.service.CategoryService;
import com.smartzone.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.Map;

/** Products CRUD, prices, discounts and photos. */
@Controller
@RequestMapping("/admin/products")
public class AdminProductController {
    private final ProductService productService;
    private final CategoryService categoryService;

    public AdminProductController(ProductService productService, CategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q, @RequestParam(required = false) Long category,
                       Model model) {
        model.addAttribute("products", productService.listForAdmin(q, category));
        model.addAttribute("categories", categoryService.listAll());
        model.addAttribute("q", q);
        model.addAttribute("category", category);
        return "admin/products";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        return form(model, new ProductForm(), Map.of());
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable long id, Model model) {
        return form(model, productService.formOf(id), Map.of());
    }

    @PostMapping("/save")
    public String save(@ModelAttribute("form") ProductForm form,
                       @RequestParam(value = "photo", required = false) MultipartFile photo,
                       Model model, RedirectAttributes redirect) {
        try {
            productService.save(form, photo);
            redirect.addFlashAttribute("flash", "flash.product-saved");
            return "redirect:/admin/products";
        } catch (ValidationException e) {
            return form(model, form, e.getErrors());
        }
    }

    @PostMapping("/{id}/price")
    public String price(@PathVariable long id, @RequestParam BigDecimal basePrice, @RequestParam int discountPercent,
                        RedirectAttributes redirect) {
        productService.updatePrice(id, basePrice, discountPercent);
        redirect.addFlashAttribute("flash", "flash.price-saved");
        return "redirect:/admin/products";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable long id, RedirectAttributes redirect) {
        boolean deleted = productService.delete(id);
        redirect.addFlashAttribute("flash", deleted ? "flash.product-deleted" : "flash.product-hidden");
        return "redirect:/admin/products";
    }

    private String form(Model model, ProductForm form, Map<String, String> errors) {
        model.addAttribute("form", form);
        model.addAttribute("errors", errors);
        model.addAttribute("categories", categoryService.listAll());
        return "admin/product-form";
    }
}
