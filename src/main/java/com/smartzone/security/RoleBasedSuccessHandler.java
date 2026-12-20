package com.smartzone.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * After a correct password: administrators go to the admin panel, customers go to the store.
 * The login page has two tabs. If a customer signs in on the "Administrator" tab, the login is cancelled
 * (session invalidated) and he sees "this account has no administrator rights".
 */
@Component
public class RoleBasedSuccessHandler implements AuthenticationSuccessHandler {
    public static final String PORTAL_PARAM = "portal";
    public static final String ADMIN_PORTAL = "admin";

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        boolean adminPortal = ADMIN_PORTAL.equals(request.getParameter(PORTAL_PARAM));
        if (adminPortal && !admin) {
            SecurityContextHolder.clearContext();
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            response.sendRedirect(request.getContextPath() + "/login?portal=admin&error=role");
            return;
        }
        response.sendRedirect(request.getContextPath() + (admin ? "/admin" : "/"));
    }
}
