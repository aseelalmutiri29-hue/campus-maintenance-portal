package edu.campus.maintenance.requests;

import edu.campus.maintenance.accounts.*;
import edu.campus.maintenance.catalog.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("checks")
class RequestStorageTest {
    @Autowired UserStore users;
    @Autowired CategoryStore categories;
    @Autowired RequestStore requests;
    @Autowired jakarta.persistence.EntityManager entityManager;

    @Test void savesRequestWithOwnerAndCategory() {
        CampusUser user = users.save(new CampusUser("Test Student", "db@example.com", "test-hash", AccountRole.STUDENT));
        Category category = categories.save(new Category("Electrical", "Lights"));
        MaintenanceRequest saved = requests.saveAndFlush(new MaintenanceRequest(user, category, "Light broken", "No light", "Room 5"));
        Long id = saved.getId();
        entityManager.clear();
        MaintenanceRequest found = requests.findById(id).orElseThrow();
        assertThat(found.getStatus()).isEqualTo(RequestStatus.PENDING);
        assertThat(found.getUser().getEmail()).isEqualTo("db@example.com");
        assertThat(found.getCategory().getName()).isEqualTo("Electrical");
        assertThat(requests.findByUserEmailOrderByCreatedAtDesc("db@example.com")).hasSize(1);
    }
}
