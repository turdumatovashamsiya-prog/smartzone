package com.smartzone.service;

import com.smartzone.dao.AddressDao;
import com.smartzone.dao.CartDao;
import com.smartzone.dao.OrderDao;
import com.smartzone.dao.ProductDao;
import com.smartzone.dao.UserDao;
import com.smartzone.dto.CartLine;
import com.smartzone.dto.CartTotals;
import com.smartzone.dto.CartView;
import com.smartzone.dto.CheckoutForm;
import com.smartzone.exception.InsufficientStockException;
import com.smartzone.exception.InvalidStatusTransitionException;
import com.smartzone.exception.OperationNotAllowedException;
import com.smartzone.exception.NotFoundException;
import com.smartzone.exception.ValidationException;
import com.smartzone.model.Address;
import com.smartzone.model.Discount;
import com.smartzone.model.Order;
import com.smartzone.model.OrderItem;
import com.smartzone.model.OrderStatus;
import com.smartzone.model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

@Service
public class OrderService {
    private static final Set<String> PAYMENT_METHODS = Set.of("CARD", "APPLE_PAY", "PAYPAL");
    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9 ()\\-]{7,20}$");
    private static final Pattern CARD_NUMBER = Pattern.compile("^[0-9]{16}$");
    private static final Pattern CARD_EXPIRY = Pattern.compile("^(0[1-9]|1[0-2])/([0-9]{2})$");
    private static final Pattern CARD_CVV = Pattern.compile("^[0-9]{3,4}$");

    private final OrderDao orderDao;
    private final ProductDao productDao;
    private final CartDao cartDao;
    private final UserDao userDao;
    private final CartService cartService;
    private final DiscountService discountService;
    private final PricingService pricingService;
    private final AddressDao addressDao;

    public OrderService(OrderDao orderDao, ProductDao productDao, CartDao cartDao, UserDao userDao,
                        CartService cartService, DiscountService discountService, PricingService pricingService,
                        AddressDao addressDao) {
        this.addressDao = addressDao;
        this.orderDao = orderDao;
        this.productDao = productDao;
        this.cartDao = cartDao;
        this.userDao = userDao;
        this.cartService = cartService;
        this.discountService = discountService;
        this.pricingService = pricingService;
    }

    /** Fills the checkout form with the customer's name, phone and default delivery address. */
    public CheckoutForm prefill(String username) {
        User user = userDao.findByUsername(username).orElseThrow(() -> new NotFoundException("Unknown user"));
        CheckoutForm form = new CheckoutForm();
        form.setFullName(user.getFullName());
        form.setPhone(user.getPhone());
        addressDao.findByUser(user.getId()).stream().filter(Address::isDefaultAddress).findFirst().ifPresent(a -> {
            form.setCity(a.getCity());
            form.setStreet(a.getStreet());
        });
        return form;
    }

    /**
     * Creates the order in ONE transaction: stock is reduced, the promo usage is counted, the order is saved
     * and the cart is emptied. If anything fails (for example another customer bought the last unit),
     * everything is rolled back and nothing changes.
     * Payment is simulated. Only the method and the last 4 digits are saved. The full card number and the CVV
     * are checked and then forgotten.
     */
    @Transactional
    public Order placeOrder(String username, CheckoutForm form, String promoCode) {
        Map<String, String> errors = validate(form);
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        User user = userDao.findByUsername(username).orElseThrow(() -> new NotFoundException("Unknown user"));
        CartView cart = cartService.view(username, promoCode);
        if (cart.isEmpty()) {
            throw new ValidationException(Map.of("cart", "error.cart.empty"));
        }
        CartTotals totals = cart.getTotals();

        Order order = new Order();
        order.setUserId(user.getId());
        order.setStatus(OrderStatus.PENDING);
        order.setFullName(form.getFullName().trim());
        order.setPhone(form.getPhone().trim());
        order.setAddress(form.getCity().trim() + ", " + form.getStreet().trim());
        order.setPaymentMethod(form.getPaymentMethod());
        if ("CARD".equals(form.getPaymentMethod())) {
            String digits = form.getCardNumber().replaceAll("\\s", "");
            order.setCardLast4(digits.substring(12));
        }

        for (CartLine line : cart.getLines()) {
            // Atomic UPDATE ... WHERE quantity >= ?: two buyers can never take the same last unit.
            if (!productDao.decreaseStock(line.getProduct().getId(), line.getQuantity())) {
                throw new InsufficientStockException(line.getProduct().getName(), line.getProduct().getStock());
            }
            order.addItem(new OrderItem(line.getProduct().getId(), line.getProduct().getName(),
                    line.getProduct().getFinalPrice(), line.getQuantity()));
        }

        if (cart.getPromoCode() != null && totals.getPromoDiscount().signum() > 0) {
            Discount promo = discountService.requireValid(cart.getPromoCode());
            if (!discountService.registerUsage(promo)) {
                throw new ValidationException(Map.of("promo", "error.promo.used-up"));
            }
            order.setPromoCode(promo.getCode());
        }

        order.setSubtotal(totals.getListTotal());
        order.setDiscountTotal(totals.getTotalDiscount());
        order.setShipping(totals.getShipping());
        order.setTotal(totals.getTotal());

        orderDao.insert(order);
        orderDao.addHistory(order.getId(), OrderStatus.PENDING.name(), username);
        cartDao.clear(user.getId());
        return order;
    }

    public Order getForUser(String username, String orderNumber) {
        User user = userDao.findByUsername(username).orElseThrow(() -> new NotFoundException("Unknown user"));
        return orderDao.findByNumber(orderNumber)
                .filter(o -> o.getUserId() == user.getId())
                .orElseThrow(() -> new NotFoundException("Order not found"));
    }

    public List<Order> listForUser(String username) {
        User user = userDao.findByUsername(username).orElseThrow(() -> new NotFoundException("Unknown user"));
        return orderDao.findByUserId(user.getId());
    }

    // ---------------------------------------------------------------- status changes

    /** The customer cancels his own order. Allowed only while it is PENDING. */
    @Transactional
    public Order cancelByCustomer(String username, String orderNumber) {
        Order order = getForUser(username, orderNumber);
        if (!order.isCancellableByCustomer()) {
            throw new OperationNotAllowedException("error.order.cannot-cancel");
        }
        return applyStatus(order, OrderStatus.CANCELLED, username);
    }

    /** The administrator moves an order to the next status (see OrderStatus.next()). */
    @Transactional
    public Order changeStatus(long orderId, OrderStatus target, String adminName) {
        Order order = orderDao.findById(orderId).orElseThrow(() -> new NotFoundException("Order not found: " + orderId));
        return applyStatus(order, target, adminName);
    }

    /**
     * Saves the new status and writes the history line. When an order is CANCELLED its units go back to stock,
     * but only once: markStockRestored() flips stock_restored from FALSE to TRUE in one UPDATE, and only the call
     * that really flipped it returns the units. A second cancel (or a double click) changes nothing.
     */
    private Order applyStatus(Order order, OrderStatus target, String changedBy) {
        if (target == null || !order.getStatus().canChangeTo(target)) {
            throw new InvalidStatusTransitionException(order.getStatus(), target);
        }
        if (target == OrderStatus.CANCELLED) {
            restoreStockOnce(order);
        }
        orderDao.updateStatus(order.getId(), target.name());
        orderDao.addHistory(order.getId(), target.name(), changedBy);
        order.setStatus(target);
        return order;
    }

    /** Returns the units of the order to the warehouse. Returns false if they were already returned before. */
    @Transactional
    public boolean restoreStockOnce(Order order) {
        if (!orderDao.markStockRestored(order.getId())) {
            return false;
        }
        for (OrderItem item : order.getItems()) {
            productDao.increaseStock(item.getProductId(), item.getQuantity());
        }
        order.setStockRestored(true);
        return true;
    }

    // ---------------------------------------------------------------- admin queries

    public List<Order> listAll(String status, String query) {
        String clean = status == null || status.isBlank() ? null : OrderStatus.valueOf(status).name();
        return orderDao.findAll(clean, query);
    }

    public Order getById(long id) {
        return orderDao.findById(id).orElseThrow(() -> new NotFoundException("Order not found: " + id));
    }

    public User customerOf(Order order) {
        return userDao.findById(order.getUserId()).orElseThrow(() -> new NotFoundException("Unknown user"));
    }

    private Map<String, String> validate(CheckoutForm f) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (clean(f.getFullName()).length() < 2) errors.put("fullName", "error.name");
        if (!PHONE.matcher(clean(f.getPhone())).matches()) errors.put("phone", "error.phone");
        if (clean(f.getCity()).length() < 2) errors.put("city", "error.city");
        if (clean(f.getStreet()).length() < 3) errors.put("street", "error.street");
        if (!PAYMENT_METHODS.contains(f.getPaymentMethod())) {
            errors.put("paymentMethod", "error.payment");
            return errors;
        }
        if ("CARD".equals(f.getPaymentMethod())) {
            validateCard(f, errors);
        }
        return errors;
    }

    /** Demo payment: any 16 digits are accepted (no real bank check), but the format must be right. */
    private void validateCard(CheckoutForm f, Map<String, String> errors) {
        String digits = clean(f.getCardNumber()).replaceAll("\\s", "");
        if (!CARD_NUMBER.matcher(digits).matches()) errors.put("cardNumber", "error.card.number");
        if (clean(f.getCardName()).length() < 2) errors.put("cardName", "error.card.name");
        var matcher = CARD_EXPIRY.matcher(clean(f.getCardExpiry()));
        if (!matcher.matches()
                || YearMonth.of(2000 + Integer.parseInt(matcher.group(2)), Integer.parseInt(matcher.group(1)))
                .isBefore(YearMonth.now())) {
            errors.put("cardExpiry", "error.card.expiry");
        }
        if (!CARD_CVV.matcher(clean(f.getCardCvv())).matches()) errors.put("cardCvv", "error.card.cvv");
    }

    private static String clean(String s) {
        return s == null ? "" : s.trim();
    }
}
