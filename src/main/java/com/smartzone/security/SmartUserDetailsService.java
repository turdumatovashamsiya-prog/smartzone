package com.smartzone.security;

import com.smartzone.dao.UserDao;
import com.smartzone.model.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Locale;

/**
 * Loads the account by e-mail (the login of the site) from our own users table, so Spring Security can check
 * the BCrypt password. The principal name is the internal username, which the services use to find the user.
 */
@Service
public class SmartUserDetailsService implements UserDetailsService {
    private final UserDao userDao;

    public SmartUserDetailsService(UserDao userDao) {
        this.userDao = userDao;
    }

    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        String clean = login == null ? "" : login.trim().toLowerCase(Locale.ROOT);
        User user = userDao.findByEmail(clean)
                .or(() -> userDao.findByUsername(clean))
                .orElseThrow(() -> new UsernameNotFoundException("Unknown login"));
        return org.springframework.security.core.userdetails.User.withUsername(user.getUsername())
                .password(user.getPasswordHash())
                .roles(user.getRole().name())
                .disabled(!user.isEnabled())
                .build();
    }
}
