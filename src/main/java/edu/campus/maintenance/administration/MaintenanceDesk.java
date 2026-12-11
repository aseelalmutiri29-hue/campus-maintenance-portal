package edu.campus.maintenance.administration;

import edu.campus.maintenance.requests.*;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MaintenanceDesk {
    private final RequestStore requests;
    public MaintenanceDesk(RequestStore requests) { this.requests = requests; }
    public List<MaintenanceRequest> search(String query, RequestStatus status) {
        String text = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        return requests.findAllByOrderByCreatedAtDesc().stream()
            .filter(r -> status == null || r.getStatus() == status)
            .filter(r -> text.isEmpty() || r.getTitle().toLowerCase(Locale.ROOT).contains(text)
                || r.getLocation().toLowerCase(Locale.ROOT).contains(text)
                || r.getUser().getFullName().toLowerCase(Locale.ROOT).contains(text)
                || r.getCategory().getName().toLowerCase(Locale.ROOT).contains(text))
            .toList();
    }
    @Transactional
    public void update(Long id, RequestStatus next, String note) {
        MaintenanceRequest request = requests.findForUpdate(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        RequestStatus current = request.getStatus();
        if (note != null && note.length() > 1000) throw new IllegalArgumentException("Maintenance note must not exceed 1000 characters.");
        if (current == RequestStatus.CANCELLED || current == RequestStatus.COMPLETED)
            throw new IllegalArgumentException("Closed requests cannot be changed.");
        boolean allowed = next == current
            || (current == RequestStatus.PENDING && next == RequestStatus.IN_PROGRESS)
            || (current == RequestStatus.IN_PROGRESS && next == RequestStatus.COMPLETED);
        if (!allowed) throw new IllegalArgumentException("Choose the next valid status.");
        request.setStatus(next);
        request.setAdminNote(note == null || note.isBlank() ? null : note.trim());
    }
}
