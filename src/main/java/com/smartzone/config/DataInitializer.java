package com.smartzone.config;

import com.smartzone.dao.AddressDao;
import com.smartzone.dao.OrderDao;
import com.smartzone.dao.ProductDao;
import com.smartzone.dao.ReviewDao;
import com.smartzone.dao.WishlistDao;
import com.smartzone.dto.CartLine;
import com.smartzone.dto.CartTotals;
import com.smartzone.model.Address;
import com.smartzone.model.Order;
import com.smartzone.model.OrderItem;
import com.smartzone.model.OrderStatus;
import com.smartzone.model.Product;
import com.smartzone.model.Review;
import com.smartzone.model.User;
import com.smartzone.service.PricingService;
import com.smartzone.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Runs after schema.sql and data.sql (categories, products, stock and promo codes come from data.sql).
 * Creates the accounts, because passwords must be hashed with BCrypt in Java.
 * In demo mode it also creates three customers with addresses, a wishlist, reviews and ~20 orders spread over the
 * last 30 days, so the dashboard and analytics show real numbers from the database right after the first start.
 * Every step runs only when its data is missing, so a restart never duplicates anything.
 */
@Component
public class DataInitializer implements ApplicationRunner {

    private record DemoOrder(int daysAgo, OrderStatus status, Map<String, Integer> items) { }

    private static final List<DemoOrder> DEMO_ORDERS = List.of(
            new DemoOrder(28, OrderStatus.DELIVERED, Map.of("iphone-16", 1, "iphone-16-case", 1)),
            new DemoOrder(26, OrderStatus.DELIVERED, Map.of("airpods-pro-2", 2)),
            new DemoOrder(24, OrderStatus.DELIVERED, Map.of("macbook-air-m4", 1)),
            new DemoOrder(21, OrderStatus.CANCELLED, Map.of("galaxy-s25", 1)),
            new DemoOrder(19, OrderStatus.DELIVERED, Map.of("apple-watch-series-10", 1, "charger-20w", 2)),
            new DemoOrder(17, OrderStatus.DELIVERED, Map.of("xiaomi-14t", 1, "screen-protector", 2)),
            new DemoOrder(15, OrderStatus.DELIVERED, Map.of("sony-wh-1000xm5", 1)),
            new DemoOrder(13, OrderStatus.DELIVERED, Map.of("ipad-air", 1, "usb-c-cable-1m", 1)),
            new DemoOrder(11, OrderStatus.DELIVERED, Map.of("pixel-9", 1)),
            new DemoOrder(9, OrderStatus.SHIPPED, Map.of("airtag", 3, "power-bank", 1)),
            new DemoOrder(8, OrderStatus.DELIVERED, Map.of("iphone-16", 1)),
            new DemoOrder(6, OrderStatus.SHIPPED, Map.of("galaxy-watch-7", 1)),
            new DemoOrder(5, OrderStatus.PROCESSING, Map.of("ideapad-slim-5", 1, "usb-c-cable-1m", 2)),
            new DemoOrder(4, OrderStatus.CANCELLED, Map.of("airpods-pro-2", 1)),
            new DemoOrder(3, OrderStatus.PROCESSING, Map.of("iphone-16-pro", 1)),
            new DemoOrder(2, OrderStatus.PENDING, Map.of("charger-20w", 1, "iphone-16-case", 1)),
            new DemoOrder(1, OrderStatus.PENDING, Map.of("macbook-air-m4", 1)),
            new DemoOrder(0, OrderStatus.PENDING, Map.of("airpods-pro-2", 1, "airtag", 1))
    );

    private final UserService userService;
    private final ProductDao productDao;
    private final OrderDao orderDao;
    private final AddressDao addressDao;
    private final ReviewDao reviewDao;
    private final WishlistDao wishlistDao;
    private final PricingService pricingService;
    private final String adminUsername;
    private final String adminPassword;
    private final String adminEmail;
    private final boolean demoEnabled;

    public DataInitializer(UserService userService, ProductDao productDao, OrderDao orderDao, AddressDao addressDao,
                           ReviewDao reviewDao, WishlistDao wishlistDao, PricingService pricingService,
                           @Value("${smartzone.admin.username}") String adminUsername,
                           @Value("${smartzone.admin.password}") String adminPassword,
                           @Value("${smartzone.admin.email}") String adminEmail,
                           @Value("${smartzone.demo.enabled:false}") boolean demoEnabled) {
        this.userService = userService;
        this.productDao = productDao;
        this.orderDao = orderDao;
        this.addressDao = addressDao;
        this.reviewDao = reviewDao;
        this.wishlistDao = wishlistDao;
        this.pricingService = pricingService;
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
        this.adminEmail = adminEmail;
        this.demoEnabled = demoEnabled;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        userService.createAdminIfMissing(adminUsername, adminPassword, adminEmail);
        if (!demoEnabled) {
            return;
        }
        List<User> customers = List.of(
                userService.createDemoCustomerIfMissing("client", "client@example.com", "Айбек Садыков",
                        "+996 555 000 111", "Client#2026"),
                userService.createDemoCustomerIfMissing("aida", "aida@example.com", "Аида Осмонова",
                        "+996 700 123 456", "Client#2026"),
                userService.createDemoCustomerIfMissing("timur", "timur@example.com", "Тимур Эркинов",
                        "+996 777 654 321", "Client#2026"));
        if (orderDao.findRecent(1).isEmpty()) {
            seedAddresses(customers);
            seedOrders(customers);
            seedReviewsAndWishlist(customers);
        }
    }

    private void seedAddresses(List<User> customers) {
        String[][] streets = {{"ул. Киевская, 77, кв. 12", "пр. Чуй, 155"}, {"ул. Токтогула, 101"}, {"мкр. Джал, 23/1"}};
        for (int i = 0; i < customers.size(); i++) {
            for (int j = 0; j < streets[i].length; j++) {
                Address a = new Address();
                a.setUserId(customers.get(i).getId());
                a.setTitle(j == 0 ? "Дом" : "Работа");
                a.setCity("Бишкек");
                a.setStreet(streets[i][j]);
                a.setDefaultAddress(j == 0);
                addressDao.save(a);
            }
        }
    }

    private void seedOrders(List<User> customers) {
        Map<String, Product> bySlug = productDao.findAll().stream()
                .collect(Collectors.toMap(Product::getSlug, Function.identity()));
        int n = 0;
        for (DemoOrder demo : DEMO_ORDERS) {
            User customer = customers.get(n++ % customers.size());
            List<CartLine> lines = new ArrayList<>();
            demo.items().forEach((slug, qty) -> {
                Product p = bySlug.get(slug);
                if (p != null && productDao.decreaseStock(p.getId(), qty)) {
                    lines.add(new CartLine(p, qty));
                }
            });
            if (lines.isEmpty()) {
                continue;
            }
            CartTotals totals = pricingService.calculate(lines, null);
            Order order = new Order();
            order.setUserId(customer.getId());
            order.setStatus(demo.status());
            order.setFullName(customer.getFullName());
            order.setPhone(customer.getPhone());
            order.setAddress(addressDao.findByUser(customer.getId()).get(0).getFullText());
            order.setPaymentMethod(n % 3 == 0 ? "APPLE_PAY" : "CARD");
            order.setCardLast4(n % 3 == 0 ? null : "4242");
            order.setCreatedAt(LocalDateTime.now().minusDays(demo.daysAgo()).withHour(10 + n % 9).withMinute(n * 7 % 60));
            lines.forEach(l -> order.addItem(new OrderItem(l.getProduct().getId(), l.getProduct().getName(),
                    l.getProduct().getFinalPrice(), l.getQuantity())));
            order.setSubtotal(totals.getListTotal());
            order.setDiscountTotal(totals.getTotalDiscount());
            order.setShipping(totals.getShipping());
            order.setTotal(totals.getTotal());
            orderDao.insert(order);
            writeHistory(order);
            if (demo.status() == OrderStatus.CANCELLED) {
                orderDao.markStockRestored(order.getId());
                order.getItems().forEach(i -> productDao.increaseStock(i.getProductId(), i.getQuantity()));
            }
        }
    }

    /** History lines PENDING -> ... -> current status, as if the shop had moved the order step by step. */
    private void writeHistory(Order order) {
        LocalDateTime at = order.getCreatedAt();
        orderDao.addHistory(order.getId(), OrderStatus.PENDING.name(), "client", at);
        if (order.getStatus() == OrderStatus.CANCELLED) {
            orderDao.addHistory(order.getId(), OrderStatus.CANCELLED.name(), adminUsername, at.plusHours(3));
            return;
        }
        int step = 0;
        for (OrderStatus s : List.of(OrderStatus.PROCESSING, OrderStatus.SHIPPED, OrderStatus.DELIVERED)) {
            if (s.ordinal() <= order.getStatus().ordinal()) {
                step++;
                LocalDateTime when = at.plusHours(step * 18L);
                orderDao.addHistory(order.getId(), s.name(), adminUsername,
                        when.isAfter(LocalDateTime.now()) ? LocalDateTime.now() : when);
            }
        }
    }

    private void seedReviewsAndWishlist(List<User> customers) {
        Object[][] reviews = {
                {0, "iphone-16", 5, "Отличный телефон, камера супер. Доставили за день."},
                {1, "airpods-pro-2", 5, "Шумоподавление лучше, чем ожидала."},
                {2, "macbook-air-m4", 4, "Быстрый и лёгкий, но хотелось бы больше портов."},
                {1, "apple-watch-series-10", 5, "Удобные, батареи хватает на полтора дня."},
                {0, "sony-wh-1000xm5", 4, "Звук отличный, амбушюры немного греются."}};
        for (Object[] r : reviews) {
            User u = customers.get((Integer) r[0]);
            productDao.findBySlug((String) r[1]).ifPresent(p -> {
                if (orderDao.hasPurchased(u.getId(), p.getId())) {
                    Review review = new Review();
                    review.setUserId(u.getId());
                    review.setProductId(p.getId());
                    review.setRating((Integer) r[2]);
                    review.setText((String) r[3]);
                    reviewDao.save(review);
                }
            });
        }
        for (String slug : List.of("galaxy-s25", "ipad-air", "sony-wh-1000xm5")) {
            productDao.findBySlug(slug).ifPresent(p -> wishlistDao.add(customers.get(0).getId(), p.getId()));
        }
    }
}
