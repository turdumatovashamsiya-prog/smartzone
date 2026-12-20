package com.smartzone.controller.admin;

import com.smartzone.dto.DiscountForm;
import com.smartzone.exception.ValidationException;
import com.smartzone.service.CategoryService;
import com.smartzone.service.DiscountService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

/** Promo codes. Product discounts (percent) are edited on the product itself. */
@Controller
@RequestMapping("/admin/discounts")
public class AdminDiscountController {
    private final DiscountService discountService;
    private final CategoryService categoryService;

    public AdminDiscountController(DiscountService discountService, CategoryService categoryService) {
        this.discountService = discountService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("discounts", discountService.listAll());
        model.addAttribute("categories", categoryService.listAll());
        return "admin/discounts";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        return form(model, new DiscountForm(), Map.of());
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable long id, Model model) {
        return form(model, discountService.formOf(id), Map.of());
    }

    @PostMapping("/save")
    public String save(@ModelAttribute("form") DiscountForm form, Model model, RedirectAttributes redirect) {
        try {
            discountService.save(form);
            redirect.addFlashAttribute("flash", "flash.discount-saved");
            return "redirect:/admin/discounts";
        } catch (ValidationException e) {
            return form(model, form, e.getErrors());
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable long id, RedirectAttributes redirect) {
        discountService.delete(id);
        redirect.addFlashAttribute("flash", "flash.discount-deleted");
        return "redirect:/admin/discounts";
    }

    private String form(Model model, DiscountForm form, Map<String, String> errors) {
        model.addAttribute("form", form);
        model.addAttribute("errors", errors);
        model.addAttribute("categories", categoryService.listAll());
        return "admin/discount-form";
    }
}
