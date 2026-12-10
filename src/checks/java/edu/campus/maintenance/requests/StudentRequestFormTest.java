package edu.campus.maintenance.requests;

import edu.campus.maintenance.accounts.*;
import edu.campus.maintenance.catalog.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("checks") @Transactional
@WithMockUser(username = "pages@example.com", roles = "STUDENT")
class StudentRequestFormTest {
    @Autowired MockMvc mvc;
    @Autowired UserStore users;
    @Autowired CategoryStore categories;
    @Autowired RequestStore requests;
    @Test void rejectsBlankTitle() throws Exception {
        mvc.perform(post("/student/requests/new").with(csrf()).param("title", " ")
            .param("description", "Broken equipment").param("location", "Room 3").param("categoryId", "1"))
            .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("form", "title"));
    }
    @Test void submitsAndListsOwnRequest() throws Exception {
        users.save(new CampusUser("Student", "pages@example.com", "hash", AccountRole.STUDENT));
        Category c = categories.save(new Category("Pages test", "Test"));
        mvc.perform(post("/student/requests/new").with(csrf()).param("title", "Broken desk")
            .param("description", "Desk is damaged").param("location", "Room 4").param("categoryId", c.getId().toString()))
            .andExpect(redirectedUrl("/student/requests"));
        assertThat(requests.findByUserEmailOrderByCreatedAtDesc("pages@example.com")).hasSize(1);
        mvc.perform(get("/student/requests")).andExpect(status().isOk()).andExpect(view().name("student/requests"));
    }
    @Test void rejectsEditingAnotherStudentsRequest() throws Exception {
        CampusUser other = users.save(new CampusUser("Other", "otherpages@example.com", "hash", AccountRole.STUDENT));
        Category c = categories.save(new Category("Ownership test", "Test"));
        MaintenanceRequest r = requests.save(new MaintenanceRequest(other, c, "Private request", "Details", "Room 5"));
        mvc.perform(get("/student/requests/{id}/edit", r.getId())).andExpect(status().isForbidden());
        mvc.perform(post("/student/requests/{id}/cancel", r.getId()).with(csrf())).andExpect(status().isForbidden());
    }
}
