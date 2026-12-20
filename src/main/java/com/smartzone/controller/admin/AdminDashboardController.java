package com.smartzone.controller.admin;

import com.smartzone.dto.PasswordForm;
import com.smartzone.exception.ValidationException;
import com.smartzone.service.AdminStatsService;
import com.smartzone.service.AnalyticsService;
import com.smartzone.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.Map;

/** Everything under /admin is protected by SecurityConfig: only ROLE_ADMIN can open it. */
@Controller
@RequestMapping("/admin")
public class AdminDashboardController {
    private final AdminStatsService statsService;
    private final AnalyticsService analyticsService;
    private final UserService userService;

    public AdminDashboardController(AdminStatsService statsService, AnalyticsService analyticsService,
                                    UserService userService) {
        this.statsService = statsService;
        this.analyticsService = analyticsService;
        this.userService = userService;
    }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("stats", statsService.dashboard());
        return "admin/dashboard";
    }

    @GetMapping("/analytics")
    public String analytics(@RequestParam(defaultValue = "30") int days, Model model) {
        model.addAttribute("report", analyticsService.report(days));
        return "admin/analytics";
    }

    @GetMapping("/settings")
    public String settings(Principal principal, Model model) {
        model.addAttribute("admin", userService.getByUsername(principal.getName()));
        model.addAttribute("passwordErrors", Map.of());
        return "admin/settings";
    }

    @PostMapping("/settings/password")
    public String changePassword(@ModelAttribute PasswordForm form, Principal principal, Model model,
                                 RedirectAttributes redirect) {
        try {
            userService.changePassword(principal.getName(), form);
            redirect.addFlashAttribute("flash", "flash.password-changed");
            return "redirect:/admin/settings";
        } catch (ValidationException e) {
            model.addAttribute("admin", userService.getByUsername(principal.getName()));
            model.addAttribute("passwordErrors", e.getErrors());
            return "admin/settings";
        }
    }
}
