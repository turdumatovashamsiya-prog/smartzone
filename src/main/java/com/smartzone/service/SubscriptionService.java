package com.smartzone.service;

import com.smartzone.dao.SubscriberDao;
import com.smartzone.exception.ValidationException;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

@Service
public class SubscriptionService {
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private final SubscriberDao subscriberDao;

    public SubscriptionService(SubscriberDao subscriberDao) {
        this.subscriberDao = subscriberDao;
    }

    public void subscribe(String email) {
        String clean = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        if (!EMAIL.matcher(clean).matches() || clean.length() > 120) {
            throw new ValidationException(Map.of("email", "error.email"));
        }
        subscriberDao.saveIfAbsent(clean);
    }
}
