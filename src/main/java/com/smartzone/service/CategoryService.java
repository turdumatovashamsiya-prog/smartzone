package com.smartzone.service;

import com.smartzone.dao.CategoryDao;
import com.smartzone.exception.NotFoundException;
import com.smartzone.exception.OperationNotAllowedException;
import com.smartzone.exception.ValidationException;
import com.smartzone.model.Category;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

@Service
public class CategoryService {
    private static final Pattern SLUG = Pattern.compile("^[a-z0-9]+(-[a-z0-9]+)*$");

    private final CategoryDao categoryDao;

    public CategoryService(CategoryDao categoryDao) {
        this.categoryDao = categoryDao;
    }

    public List<Category> listWithCounts() {
        return categoryDao.findAllWithCounts();
    }

    public List<Category> listAll() {
        return categoryDao.findAll();
    }

    public Category getById(long id) {
        return categoryDao.findById(id).orElseThrow(() -> new NotFoundException("Category not found: " + id));
    }

    /** Creates (id == null) or renames a category. */
    @Transactional
    public Category save(Long id, String slug, String name, int sortOrder) {
        String cleanSlug = slug == null ? "" : slug.trim().toLowerCase(Locale.ROOT);
        String cleanName = name == null ? "" : name.trim();
        Map<String, String> errors = new LinkedHashMap<>();
        if (!SLUG.matcher(cleanSlug).matches() || cleanSlug.length() > 40) {
            errors.put("slug", "error.category.slug");
        } else if (categoryDao.existsBySlug(cleanSlug, id)) {
            errors.put("slug", "error.category.slug-taken");
        }
        if (cleanName.length() < 2 || cleanName.length() > 60) {
            errors.put("name", "error.category.name");
        }
        if (sortOrder < 0 || sortOrder > 1000) {
            errors.put("sortOrder", "error.category.order");
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        Category category = id == null ? new Category() : getById(id);
        category.setSlug(cleanSlug);
        category.setName(cleanName);
        category.setSortOrder(sortOrder);
        return categoryDao.save(category);
    }

    /** A category with products cannot be deleted: move or delete the products first. */
    @Transactional
    public void delete(long id) {
        getById(id);
        if (categoryDao.countProducts(id) > 0) {
            throw new OperationNotAllowedException("error.category.not-empty");
        }
        categoryDao.deleteById(id);
    }
}
