package com.smartzone.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Login first, role-based redirects and access rules, checked through the real security filter chain. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityAndPagesTest {

    @Autowired MockMvc mvc;

    @Test
    void guestIsSentToLoginFirst() throws Exception {
        mvc.perform(get("/")).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
        mvc.perform(get("/login")).andExpect(status().isOk());
        mvc.perform(get("/register")).andExpect(status().isOk());
    }

    @Test
    void customerRegistersAndLogsInWithEmail() throws Exception {
        mvc.perform(post("/register").with(csrf())
                        .param("fullName", "Web Customer")
                        .param("email", "web.customer@test.kg")
                        .param("phone", "+996 700 123 456")
                        .param("password", "Secret#123")
                        .param("passwordConfirm", "Secret#123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered"));

        mvc.perform(post("/login").with(csrf())
                        .param("email", "web.customer@test.kg").param("password", "Secret#123"))
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        mvc.perform(post("/login").with(csrf())
                        .param("email", "admin@smartzone.kg").param("password", "wrong"))
                .andExpect(redirectedUrl("/login?error=bad"));
    }

    @Test
    void adminGoesToAdminPanel() throws Exception {
        mvc.perform(post("/login").with(csrf())
                        .param("email", "admin@smartzone.kg").param("password", "Admin#2026").param("portal", "admin"))
                .andExpect(redirectedUrl("/admin"));
    }

    @Test
    void customerCannotUseTheAdminLogin() throws Exception {
        mvc.perform(post("/register").with(csrf())
                .param("fullName", "Not Admin").param("email", "not.admin@test.kg").param("phone", "+996 700 000 111")
                .param("password", "Secret#123").param("passwordConfirm", "Secret#123"));
        mvc.perform(post("/login").with(csrf())
                        .param("email", "not.admin@test.kg").param("password", "Secret#123").param("portal", "admin"))
                .andExpect(redirectedUrl("/login?portal=admin&error=role"));
    }

    @Test
    @WithMockUser(username = "someone", roles = "USER")
    void customerHasNoAccessToAdminPages() throws Exception {
        mvc.perform(get("/admin")).andExpect(status().isForbidden());
        mvc.perform(get("/admin/products")).andExpect(status().isForbidden());
        mvc.perform(get("/admin/analytics")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminPagesRenderFromTheDatabase() throws Exception {
        for (String url : new String[]{"/admin", "/admin/products", "/admin/products/new", "/admin/categories",
                "/admin/orders", "/admin/customers", "/admin/inventory", "/admin/discounts", "/admin/analytics",
                "/admin/analytics?days=7", "/admin/settings"}) {
            mvc.perform(get(url)).andExpect(status().isOk());
        }
        mvc.perform(get("/cart")).andExpect(status().isForbidden());
    }
}
