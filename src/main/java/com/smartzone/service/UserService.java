package com.smartzone.service;

import com.smartzone.dao.AnalyticsDao;
import com.smartzone.dao.UserDao;
import com.smartzone.dto.CustomerSummary;
import com.smartzone.dto.PasswordForm;
import com.smartzone.dto.ProfileForm;
import com.smartzone.dto.RegistrationForm;
import com.smartzone.exception.NotFoundException;
import com.smartzone.exception.OperationNotAllowedException;
import com.smartzone.exception.ValidationException;
import com.smartzone.model.Role;
import com.smartzone.model.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/** Accounts: registration, profile, password and (for the admin) blocking customers. */
@Service
public class UserService {
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9 ()\\-]{7,20}$");
    private static final int MIN_PASSWORD = 8;

    private final UserDao userDao;
    private final AnalyticsDao analyticsDao;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserDao userDao, AnalyticsDao analyticsDao, PasswordEncoder passwordEncoder) {
        this.userDao = userDao;
        this.analyticsDao = analyticsDao;
        this.passwordEncoder = passwordEncoder;
    }

    /** Public registration. The role is ALWAYS USER: the form has no role field. The e-mail is the login. */
    @Transactional
    public User register(RegistrationForm form) {
        Map<String, String> errors = validate(form);
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        String email = clean(form.getEmail()).toLowerCase(Locale.ROOT);
        return create(uniqueUsername(email), clean(form.getFullName()), email, clean(form.getPhone()),
                form.getPassword(), Role.USER);
    }

    /** Creates the first administrator only if no administrator exists yet. */
    @Transactional
    public void createAdminIfMissing(String username, String password, String email) {
        if (userDao.countByRole(Role.ADMIN) > 0) {
            return;
        }
        if (password == null || password.length() < MIN_PASSWORD) {
            throw new IllegalStateException("smartzone.admin.password must have at least 8 characters.");
        }
        create(username.toLowerCase(Locale.ROOT), "Store Administrator", email, null, password, Role.ADMIN);
    }

    /** Creates a demo customer if the e-mail is free. Used only when demo mode is on. */
    @Transactional
    public User createDemoCustomerIfMissing(String username, String email, String fullName, String phone, String password) {
        return userDao.findByEmail(email).orElseGet(() ->
                create(username, fullName, email, phone, password, Role.USER));
    }

    public User getByUsername(String username) {
        return userDao.findByUsername(username).orElseThrow(() -> new NotFoundException("Unknown user: " + username));
    }

    public User getById(long id) {
        return userDao.findById(id).orElseThrow(() -> new NotFoundException("Unknown user: " + id));
    }

    public ProfileForm profileOf(String username) {
        User u = getByUsername(username);
        ProfileForm form = new ProfileForm();
        form.setFullName(u.getFullName());
        form.setEmail(u.getEmail());
        form.setPhone(u.getPhone());
        return form;
    }

    @Transactional
    public User updateProfile(String username, ProfileForm form) {
        User user = getByUsername(username);
        Map<String, String> errors = new LinkedHashMap<>();
        if (clean(form.getFullName()).length() < 2) {
            errors.put("fullName", "error.name");
        }
        String email = clean(form.getEmail()).toLowerCase(Locale.ROOT);
        if (!EMAIL.matcher(email).matches() || email.length() > 120) {
            errors.put("email", "error.email");
        } else if (userDao.findByEmail(email).filter(other -> !other.getId().equals(user.getId())).isPresent()) {
            errors.put("email", "error.email.taken");
        }
        if (!clean(form.getPhone()).isEmpty() && !PHONE.matcher(clean(form.getPhone())).matches()) {
            errors.put("phone", "error.phone");
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        user.setFullName(clean(form.getFullName()));
        user.setEmail(email);
        user.setPhone(clean(form.getPhone()).isEmpty() ? null : clean(form.getPhone()));
        return userDao.save(user);
    }

    /** The current password must be right; the new one must be long enough, typed twice and different. */
    @Transactional
    public void changePassword(String username, PasswordForm form) {
        User user = getByUsername(username);
        Map<String, String> errors = new LinkedHashMap<>();
        if (form.getCurrentPassword() == null || !passwordEncoder.matches(form.getCurrentPassword(), user.getPasswordHash())) {
            errors.put("currentPassword", "error.password.current");
        }
        String next = form.getNewPassword() == null ? "" : form.getNewPassword();
        if (next.length() < MIN_PASSWORD) {
            errors.put("newPassword", "error.password.short");
        } else if (!next.equals(form.getNewPasswordConfirm())) {
            errors.put("newPasswordConfirm", "error.password.mismatch");
        } else if (next.equals(form.getCurrentPassword())) {
            errors.put("newPassword", "error.password.same");
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        user.setPasswordHash(passwordEncoder.encode(next));
        userDao.save(user);
    }

    public List<CustomerSummary> customers(String query) {
        return analyticsDao.customers(query);
    }

    /** Blocks or unblocks a customer. A blocked customer cannot log in. Administrators cannot be blocked here. */
    @Transactional
    public void setEnabled(long userId, boolean enabled) {
        User user = getById(userId);
        if (user.getRole() == Role.ADMIN) {
            throw new OperationNotAllowedException("error.customer.admin");
        }
        user.setEnabled(enabled);
        userDao.save(user);
    }

    public long countCustomers() {
        return userDao.countByRole(Role.USER);
    }

    private User create(String username, String fullName, String email, String phone, String password, Role role) {
        User user = new User();
        user.setUsername(username);
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone == null || phone.isEmpty() ? null : phone);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(role);
        return userDao.save(user);
    }

    /** Internal login name made from the e-mail: "aida.k@mail.kg" -> "aida.k", "aida.k2" if taken. */
    private String uniqueUsername(String email) {
        String base = email.substring(0, email.indexOf('@')).replaceAll("[^a-z0-9_.]", "");
        if (base.length() < 3) base = (base + "user").substring(0, Math.max(3, base.length()));
        if (base.length() > 26) base = base.substring(0, 26);
        String candidate = base;
        int n = 2;
        while (userDao.existsByUsername(candidate)) {
            candidate = base + n++;
        }
        return candidate;
    }

    private Map<String, String> validate(RegistrationForm f) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (clean(f.getFullName()).length() < 2) {
            errors.put("fullName", "error.name");
        }
        String email = clean(f.getEmail());
        if (!EMAIL.matcher(email).matches() || email.length() > 120) {
            errors.put("email", "error.email");
        } else if (userDao.existsByEmail(email)) {
            errors.put("email", "error.email.taken");
        }
        if (!PHONE.matcher(clean(f.getPhone())).matches()) {
            errors.put("phone", "error.phone");
        }
        String password = f.getPassword() == null ? "" : f.getPassword();
        if (password.length() < MIN_PASSWORD) {
            errors.put("password", "error.password.short");
        } else if (!password.equals(f.getPasswordConfirm())) {
            errors.put("passwordConfirm", "error.password.mismatch");
        }
        return errors;
    }

    private static String clean(String s) {
        return s == null ? "" : s.trim();
    }
}
