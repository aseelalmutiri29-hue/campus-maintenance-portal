package edu.campus.maintenance.requests;

import edu.campus.maintenance.accounts.*;
import edu.campus.maintenance.catalog.*;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.ArgumentCaptor;

class StudentRequestRulesTest {
    RequestStore requests = mock(RequestStore.class);
    UserStore users = mock(UserStore.class);
    CategoryStore categories = mock(CategoryStore.class);
    StudentRequests service = new StudentRequests(requests, users, categories);
    CampusUser owner = new CampusUser("Student", "student@example.com", "hash", AccountRole.STUDENT);
    Category category = new Category("Furniture", "Chairs");
    MaintenanceRequest request = new MaintenanceRequest(owner, category, "Broken chair", "Needs repair", "Room 1");
    RequestForm form = new RequestForm();
    @BeforeEach void setup() {
        when(requests.findForUpdate(1L)).thenReturn(Optional.of(request));
        when(users.findByEmail(owner.getEmail())).thenReturn(Optional.of(owner));
        when(categories.findById(2L)).thenReturn(Optional.of(category));
        form.setTitle("New title"); form.setDescription("New description"); form.setLocation("Room 2"); form.setCategoryId(2L);
    }
    @Test void createsPendingRequest() {
        service.create(owner.getEmail(), form);
        ArgumentCaptor<MaintenanceRequest> saved = ArgumentCaptor.forClass(MaintenanceRequest.class);
        verify(requests).save(saved.capture());
        assertEquals(RequestStatus.PENDING, saved.getValue().getStatus());
        assertEquals(owner, saved.getValue().getUser());
    }
    @Test void editsPendingRequest() {
        service.edit(1L, owner.getEmail(), form);
        assertEquals("New title", request.getTitle());
    }
    @Test void cancelsPendingRequest() {
        service.cancel(1L, owner.getEmail());
        assertEquals(RequestStatus.CANCELLED, request.getStatus());
    }
    @Test void rejectsCompletedRequestEdit() {
        request.setStatus(RequestStatus.COMPLETED);
        assertThrows(IllegalStateException.class, () -> service.edit(1L, owner.getEmail(), form));
    }
    @Test void rejectsInProgressCancellation() {
        request.setStatus(RequestStatus.IN_PROGRESS);
        assertThrows(IllegalStateException.class, () -> service.cancel(1L, owner.getEmail()));
    }
    @Test void blocksAnotherStudent() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
            () -> service.cancel(1L, "other@example.com"));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }
    @Test void rejectsUnknownCategory() {
        form.setCategoryId(999L);
        assertThrows(IllegalArgumentException.class, () -> service.create(owner.getEmail(), form));
    }
}
