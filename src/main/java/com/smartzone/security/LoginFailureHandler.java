package com.smartzone.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/** Wrong password -> ?error, blocked account -> ?error=blocked. The chosen tab (customer / admin) is kept. */
@Component
public class LoginFailureHandler implements AuthenticationFailureHandler {
    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException exception) throws IOException {
        String error = exception instanceof DisabledException ? "blocked" : "bad";
        String portal = RoleBasedSuccessHandler.ADMIN_PORTAL.equals(request.getParameter(RoleBasedSuccessHandler.PORTAL_PARAM))
                ? "&portal=admin" : "";
        response.sendRedirect(request.getContextPath() + "/login?error=" + error + portal);
    }
}
