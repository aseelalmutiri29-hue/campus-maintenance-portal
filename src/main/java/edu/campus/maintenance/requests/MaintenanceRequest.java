package edu.campus.maintenance.requests;

import edu.campus.maintenance.accounts.CampusUser;
import edu.campus.maintenance.catalog.Category;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "maintenance_requests")
public class MaintenanceRequest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "request_id")
    private Long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private CampusUser user;
    @ManyToOne(optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;
    @Column(nullable = false, length = 120)
    private String title;
    @Column(nullable = false, length = 1000)
    private String description;
    @Column(nullable = false, length = 150)
    private String location;
    @Enumerated(EnumType.STRING) @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private RequestStatus status = RequestStatus.PENDING;
    @Column(name = "admin_note", length = 1000)
    private String adminNote;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected MaintenanceRequest() {}
    public MaintenanceRequest(CampusUser user, Category category, String title, String description, String location) {
        this.user = user;
        updateDetails(category, title, description, location);
        this.createdAt = LocalDateTime.now(java.time.Clock.systemUTC());
    }
    public void updateDetails(Category category, String title, String description, String location) {
        this.category = category;
        this.title = title;
        this.description = description;
        this.location = location;
    }
    public Long getId() { return id; }
    public CampusUser getUser() { return user; }
    public Category getCategory() { return category; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public RequestStatus getStatus() { return status; }
    public String getAdminNote() { return adminNote; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setStatus(RequestStatus status) { this.status = status; }
    public void setAdminNote(String adminNote) { this.adminNote = adminNote; }
}
