package com.smartzone.controller.admin;

import com.smartzone.exception.ValidationException;
import com.smartzone.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@Controller
@RequestMapping("/admin/categories")
public class AdminCategoryController {
    private final CategoryService categoryService;

    public AdminCategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) Long edit, Model model) {
        model.addAttribute("categories", categoryService.listWithCounts());
        model.addAttribute("editing", edit == null ? null : categoryService.getById(edit));
        model.addAttribute("errors", Map.of());
        return "admin/categories";
    }

    @PostMapping("/save")
    public String save(@RequestParam(required = false) Long id, @RequestParam String slug, @RequestParam String name,
                       @RequestParam(defaultValue = "0") int sortOrder, Model model, RedirectAttributes redirect) {
        try {
            categoryService.save(id, slug, name, sortOrder);
            redirect.addFlashAttribute("flash", "flash.category-saved");
            return "redirect:/admin/categories";
        } catch (ValidationException e) {
            model.addAttribute("categories", categoryService.listWithCounts());
            model.addAttribute("editing", id == null ? null : categoryService.getById(id));
            model.addAttribute("errors", e.getErrors());
            model.addAttribute("typedSlug", slug);
            model.addAttribute("typedName", name);
            return "admin/categories";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable long id, RedirectAttributes redirect) {
        categoryService.delete(id);
        redirect.addFlashAttribute("flash", "flash.category-deleted");
        return "redirect:/admin/categories";
    }
}
