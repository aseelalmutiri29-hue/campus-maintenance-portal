package edu.campus.maintenance.servicesapi;

import edu.campus.maintenance.requests.MaintenanceRequest;
import java.time.LocalDateTime;

public record RequestSummary(Long id, String title, String description, String category,
                             String location, String status, String adminNote, LocalDateTime createdAt) {
    public static RequestSummary from(MaintenanceRequest r) {
        return new RequestSummary(r.getId(), r.getTitle(), r.getDescription(), r.getCategory().getName(),
            r.getLocation(), r.getStatus().name(), r.getAdminNote(), r.getCreatedAt());
    }
}
