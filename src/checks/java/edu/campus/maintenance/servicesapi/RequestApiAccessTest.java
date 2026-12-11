package edu.campus.maintenance.servicesapi;

import edu.campus.maintenance.accounts.*;
import edu.campus.maintenance.catalog.*;
import edu.campus.maintenance.requests.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("checks") @Transactional
class RequestApiAccessTest {
    @Autowired MockMvc mvc;
    @Autowired UserStore users;
    @Autowired CategoryStore categories;
    @Autowired RequestStore requests;
    MaintenanceRequest own;
    MaintenanceRequest other;
    @BeforeEach void setup() {
        CampusUser a = users.save(new CampusUser("API Student", "api@example.com", "hash", AccountRole.STUDENT));
        CampusUser b = users.save(new CampusUser("Other Student", "otherapi@example.com", "hash", AccountRole.STUDENT));
        Category c = categories.save(new Category("API Test", "Test"));
        own = requests.saveAndFlush(new MaintenanceRequest(a, c, "Broken socket", "No power", "Lab 4"));
        other = requests.saveAndFlush(new MaintenanceRequest(b, c, "Private chair", "Damaged", "Room 1"));
    }
    @Test @WithMockUser(username = "api@example.com", roles = "STUDENT") void apiShowsOnlyOwnedRequests() throws Exception {
        mvc.perform(get("/api/requests")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].title").value("Broken socket")).andExpect(jsonPath("$[0].password").doesNotExist());
        mvc.perform(get("/api/requests/{id}", own.getId())).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("PENDING"));
        mvc.perform(get("/api/requests/{id}", other.getId())).andExpect(status().isForbidden());
    }
    @Test void apiRequiresAuthentication() throws Exception {
        mvc.perform(get("/api/requests")).andExpect(status().isUnauthorized());
    }
    @Test @WithMockUser(roles = "ADMIN") void adminSearchesAndCompletesRequest() throws Exception {
        mvc.perform(get("/admin/requests").param("q", "socket").param("status", "PENDING"))
            .andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("Broken socket")))
            .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("Private chair"))));
        mvc.perform(post("/admin/requests/{id}/update", own.getId()).with(csrf()).param("status", "IN_PROGRESS").param("note", "Checking"))
            .andExpect(redirectedUrl("/admin/requests"));
        mvc.perform(post("/admin/requests/{id}/update", own.getId()).with(csrf()).param("status", "COMPLETED").param("note", "Fixed"))
            .andExpect(redirectedUrl("/admin/requests"));
        assertThat(requests.findById(own.getId()).orElseThrow().getAdminNote()).isEqualTo("Fixed");
        mvc.perform(get("/api/requests/{id}", own.getId())).andExpect(jsonPath("$.status").value("COMPLETED"));
        mvc.perform(get("/api/requests/99999999")).andExpect(status().isNotFound());
    }
    @Test @WithMockUser(username = "api@example.com", roles = "STUDENT") void studentCannotUpdateAdminStatus() throws Exception {
        mvc.perform(post("/admin/requests/{id}/update", own.getId()).with(csrf()).param("status", "IN_PROGRESS"))
            .andExpect(status().isForbidden());
    }
}
