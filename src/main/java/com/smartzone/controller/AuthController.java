package com.smartzone.controller;

import com.smartzone.dto.RegistrationForm;
import com.smartzone.exception.ValidationException;
import com.smartzone.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

@Controller
public class AuthController {
    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    /** One page, two tabs: customer (default) and administrator (?portal=admin). */
    @GetMapping("/login")
    public String login(@RequestParam(required = false) String portal, Authentication auth, HttpSession session,
                        Model model) {
        // HttpSession parameter: the session (and the CSRF token stored in it) exists before the page is rendered
        if (auth != null && !(auth instanceof AnonymousAuthenticationToken) && auth.isAuthenticated()) {
            return "redirect:/";
        }
        model.addAttribute("adminPortal", "admin".equals(portal));
        return "login";
    }

    @GetMapping("/register")
    public String registerForm(HttpSession session, Model model) {
        model.addAttribute("form", new RegistrationForm());
        model.addAttribute("errors", Map.of());
        return "register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute("form") RegistrationForm form, Model model) {
        try {
            userService.register(form);
            return "redirect:/login?registered";
        } catch (ValidationException e) {
            model.addAttribute("errors", e.getErrors());
            return "register";
        }
    }

    @GetMapping("/access-denied")
    public String accessDenied(Model model) {
        model.addAttribute("status", 403);
        return "error";
    }
}
