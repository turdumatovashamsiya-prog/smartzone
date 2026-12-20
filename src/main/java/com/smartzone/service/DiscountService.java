package com.smartzone.service;

import com.smartzone.dao.DiscountDao;
import com.smartzone.dto.DiscountForm;
import com.smartzone.exception.NotFoundException;
import com.smartzone.exception.ValidationException;
import com.smartzone.model.Discount;
import com.smartzone.model.DiscountType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class DiscountService {
    private static final Pattern CODE = Pattern.compile("^[A-Z0-9_-]{3,40}$");

    private final DiscountDao discountDao;

    public DiscountService(DiscountDao discountDao) {
        this.discountDao = discountDao;
    }

    /** Returns the promo code if it can be used right now, otherwise throws ValidationException("promo" -> key). */
    public Discount requireValid(String code) {
        String clean = code == null ? "" : code.trim().toUpperCase(Locale.ROOT);
        Discount d = discountDao.findByCode(clean)
                .orElseThrow(() -> new ValidationException(Map.of("promo", "error.promo.unknown")));
        LocalDateTime now = LocalDateTime.now();
        boolean outOfDates = (d.getStartsAt() != null && now.isBefore(d.getStartsAt()))
                || (d.getEndsAt() != null && now.isAfter(d.getEndsAt()));
        if (!d.isActive() || outOfDates) {
            throw new ValidationException(Map.of("promo", "error.promo.expired"));
        }
        if (d.getUsageLimit() != null && d.getUsedCount() >= d.getUsageLimit()) {
            throw new ValidationException(Map.of("promo", "error.promo.used-up"));
        }
        return d;
    }

    public Optional<Discount> findValid(String code) {
        if (code == null || code.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(requireValid(code));
        } catch (ValidationException e) {
            return Optional.empty();
        }
    }

    public boolean registerUsage(Discount d) {
        return discountDao.incrementUsage(d.getId());
    }

    // ---------------------------------------------------------------- admin: promo codes CRUD

    public List<Discount> listAll() {
        return discountDao.findAll();
    }

    public Discount getById(long id) {
        return discountDao.findById(id).orElseThrow(() -> new NotFoundException("Promo code not found: " + id));
    }

    public DiscountForm formOf(long id) {
        Discount d = getById(id);
        DiscountForm f = new DiscountForm();
        f.setId(d.getId());
        f.setCode(d.getCode());
        f.setType(d.getType().name());
        f.setValue(d.getValue());
        f.setStartsOn(d.getStartsAt() == null ? null : d.getStartsAt().toLocalDate());
        f.setEndsOn(d.getEndsAt() == null ? null : d.getEndsAt().toLocalDate());
        f.setUsageLimit(d.getUsageLimit());
        f.setActive(d.isActive());
        f.setCategoryId(d.getCategoryId());
        return f;
    }

    @Transactional
    public Discount save(DiscountForm form) {
        Map<String, String> errors = new LinkedHashMap<>();
        String code = form.getCode() == null ? "" : form.getCode().trim().toUpperCase(Locale.ROOT);
        if (!CODE.matcher(code).matches()) {
            errors.put("code", "error.discount.code");
        } else {
            discountDao.findByCode(code).filter(other -> !other.getId().equals(form.getId()))
                    .ifPresent(other -> errors.put("code", "error.discount.code-taken"));
        }
        DiscountType type = "FIXED".equals(form.getType()) ? DiscountType.FIXED : DiscountType.PERCENT;
        BigDecimal value = form.getValue();
        if (value == null || value.signum() <= 0
                || (type == DiscountType.PERCENT && value.compareTo(BigDecimal.valueOf(90)) > 0)
                || value.compareTo(BigDecimal.valueOf(1_000_000)) > 0) {
            errors.put("value", "error.discount.value");
        }
        if (form.getStartsOn() != null && form.getEndsOn() != null && form.getEndsOn().isBefore(form.getStartsOn())) {
            errors.put("endsOn", "error.discount.dates");
        }
        if (form.getUsageLimit() != null && form.getUsageLimit() <= 0) {
            errors.put("usageLimit", "error.discount.limit");
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        Discount d = form.getId() == null ? new Discount() : getById(form.getId());
        d.setCode(code);
        d.setType(type);
        d.setValue(value);
        d.setStartsAt(form.getStartsOn() == null ? null : form.getStartsOn().atStartOfDay());
        d.setEndsAt(form.getEndsOn() == null ? null : form.getEndsOn().atTime(LocalTime.of(23, 59, 59)));
        d.setUsageLimit(form.getUsageLimit());
        d.setActive(form.isActive());
        d.setCategoryId(form.getCategoryId());
        return discountDao.save(d);
    }

    @Transactional
    public void delete(long id) {
        getById(id);
        discountDao.deleteById(id);
    }
}
