package edu.campus.maintenance.administration;

import edu.campus.maintenance.accounts.*;
import edu.campus.maintenance.catalog.Category;
import edu.campus.maintenance.requests.*;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StatusUpdateTest {
    RequestStore store = mock(RequestStore.class);
    MaintenanceDesk desk = new MaintenanceDesk(store);
    MaintenanceRequest r = new MaintenanceRequest(new CampusUser("Test", "test@example.com", "hash", AccountRole.STUDENT),
        new Category("Electrical", "Lights"), "Light", "Not working", "Room 1");
    @BeforeEach void setup() { when(store.findForUpdate(1L)).thenReturn(Optional.of(r)); }
    @Test void advancesStatusAndStoresNote() {
        desk.update(1L, RequestStatus.IN_PROGRESS, "Work started");
        desk.update(1L, RequestStatus.COMPLETED, "Repaired");
        assertEquals(RequestStatus.COMPLETED, r.getStatus());
        assertEquals("Repaired", r.getAdminNote());
    }
    @Test void rejectsSkippingInProgress() {
        assertThrows(IllegalArgumentException.class, () -> desk.update(1L, RequestStatus.COMPLETED, "Done"));
        assertEquals(RequestStatus.PENDING, r.getStatus());
    }
    @Test void rejectsChangingCancelledRequest() {
        r.setStatus(RequestStatus.CANCELLED);
        assertThrows(IllegalArgumentException.class, () -> desk.update(1L, RequestStatus.IN_PROGRESS, "Start"));
    }
    @Test void rejectsLongNote() {
        assertThrows(IllegalArgumentException.class, () -> desk.update(1L, RequestStatus.IN_PROGRESS, "x".repeat(1001)));
    }
}
