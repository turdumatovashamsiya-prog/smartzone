package com.smartzone.service;

import com.smartzone.dao.OrderDao;
import com.smartzone.dao.ProductDao;
import com.smartzone.dto.AnalyticsReport;
import com.smartzone.dto.CheckoutForm;
import com.smartzone.dto.RegistrationForm;
import com.smartzone.exception.InvalidStatusTransitionException;
import com.smartzone.exception.OperationNotAllowedException;
import com.smartzone.exception.ValidationException;
import com.smartzone.model.Order;
import com.smartzone.model.OrderStatus;
import com.smartzone.model.Product;
import com.smartzone.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * End-to-end business scenarios on the real Spring beans and a fresh in-memory H2 database
 * (schema.sql + data.sql), without the web layer.
 */
@SpringBootTest
@ActiveProfiles("test")
class ShopFlowIntegrationTest {

    private static final AtomicInteger SEQ = new AtomicInteger();

    @Autowired UserService userService;
    @Autowired CartService cartService;
    @Autowired OrderService orderService;
    @Autowired ReviewService reviewService;
    @Autowired AnalyticsService analyticsService;
    @Autowired ProductDao productDao;
    @Autowired OrderDao orderDao;

    private User newCustomer() {
        int n = SEQ.incrementAndGet();
        RegistrationForm f = new RegistrationForm();
        f.setFullName("Test Customer " + n);
        f.setEmail("Buyer" + n + "@Test.kg");
        f.setPhone("+996 555 000 00" + n);
        f.setPassword("Secret#123");
        f.setPasswordConfirm("Secret#123");
        return userService.register(f);
    }

    private CheckoutForm checkout() {
        CheckoutForm f = new CheckoutForm();
        f.setFullName("Test Customer");
        f.setPhone("+996 555 000 000");
        f.setCity("Бишкек");
        f.setStreet("ул. Тестовая, 1");
        f.setPaymentMethod("PAYPAL");
        return f;
    }

    private Product product(String slug) {
        return productDao.findBySlug(slug).orElseThrow();
    }

    private int stockOf(String slug) {
        return productDao.findById(product(slug).getId()).orElseThrow().getStock();
    }

    @Test
    void registrationLowercasesEmailAndRejectsDuplicates() {
        User u = newCustomer();
        assertEquals(u.getEmail().toLowerCase(), u.getEmail());
        assertEquals("USER", u.getRole().name());

        RegistrationForm dup = new RegistrationForm();
        dup.setFullName("Copy");
        dup.setEmail(u.getEmail().toUpperCase());
        dup.setPhone("+996 555 111 111");
        dup.setPassword("Secret#123");
        dup.setPasswordConfirm("Secret#123");
        assertThrows(ValidationException.class, () -> userService.register(dup));
    }

    @Test
    void placingAnOrderTakesStockAndCancellingReturnsItExactlyOnce() {
        User u = newCustomer();
        int before = stockOf("airtag");

        cartService.add(u.getUsername(), product("airtag").getId(), 2);
        Order order = orderService.placeOrder(u.getUsername(), checkout(), null);
        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertEquals(before - 2, stockOf("airtag"));
        assertEquals(0, cartService.count(u.getUsername()), "cart is emptied after checkout");

        orderService.cancelByCustomer(u.getUsername(), order.getOrderNumber());
        assertEquals(before, stockOf("airtag"));

        // a second restore (double click, admin cancel after customer cancel) changes nothing
        Order cancelled = orderService.getById(order.getId());
        assertTrue(cancelled.isStockRestored());
        assertFalse(orderService.restoreStockOnce(cancelled));
        assertEquals(before, stockOf("airtag"));
    }

    @Test
    void adminCancelOfConfirmedOrderReturnsStock() {
        User u = newCustomer();
        int before = stockOf("power-bank");
        cartService.add(u.getUsername(), product("power-bank").getId(), 3);
        Order order = orderService.placeOrder(u.getUsername(), checkout(), null);

        orderService.changeStatus(order.getId(), OrderStatus.PROCESSING, "admin");
        assertThrows(OperationNotAllowedException.class,
                () -> orderService.cancelByCustomer(u.getUsername(), order.getOrderNumber()),
                "a confirmed order can only be cancelled by the store");

        orderService.changeStatus(order.getId(), OrderStatus.CANCELLED, "admin");
        assertEquals(before, stockOf("power-bank"));
        assertThrows(InvalidStatusTransitionException.class,
                () -> orderService.changeStatus(order.getId(), OrderStatus.CANCELLED, "admin"));
        assertEquals(before, stockOf("power-bank"), "stock is not returned twice");
    }

    @Test
    void statusCannotSkipSteps() {
        User u = newCustomer();
        cartService.add(u.getUsername(), product("airtag").getId(), 1);
        Order order = orderService.placeOrder(u.getUsername(), checkout(), null);
        assertThrows(InvalidStatusTransitionException.class,
                () -> orderService.changeStatus(order.getId(), OrderStatus.DELIVERED, "admin"));
    }

    @Test
    void customerSeesOnlyOwnOrders() {
        User owner = newCustomer();
        User stranger = newCustomer();
        cartService.add(owner.getUsername(), product("airtag").getId(), 1);
        Order order = orderService.placeOrder(owner.getUsername(), checkout(), null);

        assertEquals(1, orderService.listForUser(owner.getUsername()).size());
        assertTrue(orderService.listForUser(stranger.getUsername()).isEmpty());
        assertThrows(RuntimeException.class,
                () -> orderService.getForUser(stranger.getUsername(), order.getOrderNumber()));
    }

    @Test
    void onlyBuyersCanReview() {
        User u = newCustomer();
        long productId = product("screen-protector").getId();
        assertThrows(OperationNotAllowedException.class, () -> reviewService.save(u.getUsername(), productId, 5, "Nice"));

        cartService.add(u.getUsername(), productId, 1);
        orderService.placeOrder(u.getUsername(), checkout(), null);
        reviewService.save(u.getUsername(), productId, 4, "Хорошее стекло");
        reviewService.save(u.getUsername(), productId, 5, "Обновил отзыв"); // update, not a second review
        assertEquals(1, reviewService.byUser(u.getUsername()).size());
        assertEquals(5, reviewService.byUser(u.getUsername()).get(0).getRating());
    }

    @Test
    void analyticsCountsOnlyNotCancelledOrders() {
        AnalyticsReport before = analyticsService.report(30);
        User u = newCustomer();

        cartService.add(u.getUsername(), product("airtag").getId(), 1);
        Order kept = orderService.placeOrder(u.getUsername(), checkout(), null);
        cartService.add(u.getUsername(), product("airtag").getId(), 1);
        Order cancelled = orderService.placeOrder(u.getUsername(), checkout(), null);
        orderService.cancelByCustomer(u.getUsername(), cancelled.getOrderNumber());

        AnalyticsReport after = analyticsService.report(30);
        BigDecimal added = after.getRevenue().subtract(before.getRevenue());
        assertEquals(0, kept.getTotal().compareTo(added));
        assertEquals(before.getOrders() + 1, after.getOrders());
    }
}
