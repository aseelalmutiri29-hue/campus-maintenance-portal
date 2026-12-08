package edu.campus.maintenance.accounts;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("checks")
class SignInAndRegistrationTest {
    @Autowired MockMvc mvc;
    @Autowired UserStore users;
    @Autowired PasswordEncoder encoder;

    @Test void registersStudentAndHashesPassword() throws Exception {
        mvc.perform(post("/register").with(csrf()).param("fullName", "Test Student")
            .param("email", "register@example.com").param("password", "Password123!").param("role", "ADMIN"))
            .andExpect(redirectedUrl("/login?registered"));
        CampusUser user = users.findByEmail("register@example.com").orElseThrow();
        assertThat(user.getRole()).isEqualTo(AccountRole.STUDENT);
        assertThat(user.getPassword()).isNotEqualTo("Password123!");
        assertThat(encoder.matches("Password123!", user.getPassword())).isTrue();
        mvc.perform(post("/register").with(csrf()).param("fullName", "Other")
            .param("email", "register@example.com").param("password", "Password123!"))
            .andExpect(model().hasErrors());
        mvc.perform(post("/login").with(csrf()).param("email", "register@example.com").param("password", "Password123!"))
            .andExpect(redirectedUrl("/"));
    }
    @Test void rejectsInvalidRegistration() throws Exception {
        mvc.perform(post("/register").with(csrf()).param("fullName", " ")
            .param("email", "invalid").param("password", "short"))
            .andExpect(model().attributeHasFieldErrors("form", "fullName", "email", "password"));
    }
    @Test void rejectsWrongPassword() throws Exception {
        users.save(new CampusUser("Login Test", "login@example.com", encoder.encode("Password123!"), AccountRole.STUDENT));
        mvc.perform(post("/login").with(csrf()).param("email", "login@example.com").param("password", "wrong"))
            .andExpect(redirectedUrl("/login?error"));
    }
    @Test @WithMockUser(roles = "STUDENT") void blocksAdminPage() throws Exception {
        mvc.perform(get("/admin/requests")).andExpect(status().isForbidden());
    }
    @Test @WithMockUser(roles = "ADMIN") void blocksStudentPage() throws Exception {
        mvc.perform(get("/student/requests")).andExpect(status().isForbidden());
    }
    @Test void anonymousUserMustLogin() throws Exception {
        mvc.perform(get("/student/requests")).andExpect(status().is3xxRedirection());
    }
    @Test void rejectsPostWithoutCsrf() throws Exception {
        mvc.perform(post("/register")).andExpect(status().isForbidden());
    }
}
