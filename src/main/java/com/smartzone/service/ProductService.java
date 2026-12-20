package com.smartzone.service;

import com.smartzone.dao.CategoryDao;
import com.smartzone.dao.ProductDao;
import com.smartzone.dto.ProductFilter;
import com.smartzone.dto.ProductForm;
import com.smartzone.exception.NotFoundException;
import com.smartzone.exception.ValidationException;
import com.smartzone.model.Category;
import com.smartzone.model.Product;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

@Service
public class ProductService {
    private static final Pattern SLUG = Pattern.compile("^[a-z0-9]+(-[a-z0-9]+)*$");
    private static final BigDecimal MAX_PRICE = BigDecimal.valueOf(10_000_000);

    private final ProductDao productDao;
    private final CategoryDao categoryDao;
    private final ImageStorageService imageStorage;

    public ProductService(ProductDao productDao, CategoryDao categoryDao, ImageStorageService imageStorage) {
        this.productDao = productDao;
        this.categoryDao = categoryDao;
        this.imageStorage = imageStorage;
    }

    // ---------------------------------------------------------------- store front

    public List<Product> search(ProductFilter filter) {
        return productDao.search(filter);
    }

    /** Products with an active discount, most popular first. */
    public List<Product> deals() {
        ProductFilter filter = new ProductFilter();
        filter.setOnlyDeals(true);
        return productDao.search(filter);
    }

    public List<Product> popular(int limit) {
        List<Product> all = productDao.search(new ProductFilter());
        return all.size() <= limit ? all : all.subList(0, limit);
    }

    /** The most popular products of one category (home page sections such as "Игровая зона"). */
    public List<Product> topOfCategory(String categorySlug, int limit) {
        ProductFilter filter = new ProductFilter();
        filter.setCategory(categorySlug);
        List<Product> list = productDao.search(filter);
        return list.size() <= limit ? list : list.subList(0, limit);
    }

    /** Category slug -> its most popular product, used as the photo of the category tile. */
    public Map<String, Product> categoryCovers() {
        Map<String, Product> covers = new java.util.LinkedHashMap<>();
        List<Product> all = productDao.search(new ProductFilter());
        for (Product p : all) {                     // the most popular product that has a photo...
            if (p.hasPhoto()) covers.putIfAbsent(p.getCategory().getSlug(), p);
        }
        for (Product p : all) {                     // ...or simply the most popular one
            covers.putIfAbsent(p.getCategory().getSlug(), p);
        }
        return covers;
    }

    /** "Товар дня": the in-stock product with the biggest discount (ties: the more popular one). */
    public java.util.Optional<Product> dealOfTheDay() {
        return deals().stream()
                .filter(p -> !Product.OUT_OF_STOCK.equals(p.getStockStatus()))
                .max(java.util.Comparator.comparingInt(Product::getDiscountPercent)
                        .thenComparingInt(Product::getPopularity));
    }

    /** Products similar to the given one: same category, most popular first, without the product itself. */
    public List<Product> similar(Product product, int limit) {
        return topOfCategory(product.getCategory().getSlug(), limit + 1).stream()
                .filter(p -> !p.getId().equals(product.getId()))
                .limit(limit)
                .toList();
    }

    public Product getBySlug(String slug) {
        return productDao.findBySlug(slug)
                .filter(Product::isActive)
                .orElseThrow(() -> new NotFoundException("Product not found: " + slug));
    }

    public Map<String, Integer> brandCounts() {
        return productDao.countByBrand();
    }

    // ---------------------------------------------------------------- admin: CRUD

    public List<Product> listForAdmin(String query, Long categoryId) {
        return productDao.findForAdmin(query, categoryId);
    }

    public Product getById(long id) {
        return productDao.findById(id).orElseThrow(() -> new NotFoundException("Product not found: " + id));
    }

    public ProductForm formOf(long id) {
        Product p = getById(id);
        ProductForm f = new ProductForm();
        f.setId(p.getId());
        f.setName(p.getName());
        f.setSlug(p.getSlug());
        f.setBrand(p.getBrand());
        f.setCategoryId(p.getCategory().getId());
        f.setDescription(p.getDescription());
        f.setBasePrice(p.getBasePrice());
        f.setDiscountPercent(p.getDiscountPercent());
        f.setStock(p.getStock());
        f.setMinStock(p.getMinStock());
        f.setSku(p.getSku());
        f.setActive(p.isActive());
        f.setImage(p.getImage());
        return f;
    }

    /**
     * Creates (form.id == null) or updates a product. Validates every field, makes the slug and SKU if they are empty,
     * and saves the uploaded photo. All errors are collected and thrown together as ValidationException.
     */
    @Transactional
    public Product save(ProductForm form, MultipartFile photo) {
        Map<String, String> errors = new LinkedHashMap<>();
        String name = clean(form.getName());
        if (name.length() < 2 || name.length() > 120) errors.put("name", "error.product.name");
        String brand = clean(form.getBrand());
        if (brand.isEmpty() || brand.length() > 60) errors.put("brand", "error.product.brand");
        Category category = form.getCategoryId() == null ? null : categoryDao.findById(form.getCategoryId()).orElse(null);
        if (category == null) errors.put("categoryId", "error.product.category");
        if (form.getBasePrice() == null || form.getBasePrice().signum() <= 0 || form.getBasePrice().compareTo(MAX_PRICE) > 0) {
            errors.put("basePrice", "error.product.price");
        }
        int discount = form.getDiscountPercent() == null ? 0 : form.getDiscountPercent();
        if (discount < 0 || discount > 90) errors.put("discountPercent", "error.product.discount");
        int stock = form.getStock() == null ? -1 : form.getStock();
        if (stock < 0 || stock > 100_000) errors.put("stock", "error.product.stock");
        int minStock = form.getMinStock() == null ? -1 : form.getMinStock();
        if (minStock < 0 || minStock > 10_000) errors.put("minStock", "error.product.min-stock");
        if (clean(form.getDescription()).length() > 2000) errors.put("description", "error.product.description");

        String slug = clean(form.getSlug()).isEmpty() ? slugify(name) : clean(form.getSlug()).toLowerCase(Locale.ROOT);
        if (!SLUG.matcher(slug).matches() || slug.length() > 80) {
            errors.put("slug", "error.product.slug");
        } else if (productDao.existsBySlug(slug, form.getId())) {
            errors.put("slug", "error.product.slug-taken");
        }
        String sku = clean(form.getSku()).toUpperCase(Locale.ROOT);
        if (!sku.isEmpty() && productDao.existsBySku(sku, form.getId())) errors.put("sku", "error.product.sku-taken");
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }

        Product product = form.getId() == null ? new Product() : getById(form.getId());
        product.setName(name);
        product.setSlug(slug);
        product.setBrand(brand);
        product.setCategory(category);
        product.setDescription(clean(form.getDescription()));
        product.setBasePrice(form.getBasePrice());
        product.setDiscountPercent(discount);
        product.setStock(stock);
        product.setMinStock(minStock);
        product.setActive(form.isActive());
        if (photo != null && !photo.isEmpty()) {
            product.setImage(imageStorage.saveProductImage(photo));
        } else if (product.getImage() == null) {
            product.setImage(slug + ".png");
        }
        product.setSku(sku.isEmpty() ? (product.getSku() != null ? product.getSku() : nextSku()) : sku);
        return productDao.save(product);
    }

    /**
     * Deletes a product. A product that appears in orders is only hidden (active = false), because the order history
     * must keep pointing to it. Returns true if the row was really deleted.
     */
    @Transactional
    public boolean delete(long id) {
        Product product = getById(id);
        if (productDao.isUsedInOrders(id)) {
            product.setActive(false);
            productDao.save(product);
            return false;
        }
        return productDao.deleteById(id);
    }

    /** Quick price / discount change from the product list. */
    @Transactional
    public void updatePrice(long id, BigDecimal basePrice, int discountPercent) {
        Product product = getById(id);
        if (basePrice == null || basePrice.signum() <= 0 || basePrice.compareTo(MAX_PRICE) > 0) {
            throw new ValidationException(Map.of("basePrice", "error.product.price"));
        }
        if (discountPercent < 0 || discountPercent > 90) {
            throw new ValidationException(Map.of("discountPercent", "error.product.discount"));
        }
        product.setBasePrice(basePrice);
        product.setDiscountPercent(discountPercent);
        productDao.save(product);
    }

    // ---------------------------------------------------------------- admin: inventory

    public List<Product> lowStock() {
        return productDao.findLowStock();
    }

    /** Sets the exact quantity on hand and the minimum level. */
    @Transactional
    public void setStock(long productId, int quantity, int minLevel) {
        getById(productId);
        if (quantity < 0 || quantity > 100_000) throw new ValidationException(Map.of("stock", "error.product.stock"));
        if (minLevel < 0 || minLevel > 10_000) throw new ValidationException(Map.of("minStock", "error.product.min-stock"));
        productDao.updateStock(productId, quantity, minLevel);
    }

    /** Goods received from the supplier: adds units to the current stock. */
    @Transactional
    public void receive(long productId, int units) {
        getById(productId);
        if (units <= 0 || units > 10_000) throw new ValidationException(Map.of("units", "error.stock.units"));
        productDao.increaseStock(productId, units);
    }

    private String nextSku() {
        String sku;
        long n = productDao.count() + 1;
        do {
            sku = String.format("SZ-%04d", n++);
        } while (productDao.existsBySku(sku, null));
        return sku;
    }

    /** "Galaxy S25 Ultra!" -> "galaxy-s25-ultra". Cyrillic letters are dropped, so the admin can type a slug himself. */
    static String slugify(String text) {
        String ascii = Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        String slug = ascii.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
        return slug.isEmpty() ? "product-" + System.currentTimeMillis() % 100000 : slug;
    }

    private static String clean(String s) {
        return s == null ? "" : s.trim();
    }
}
