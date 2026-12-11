package edu.campus.maintenance.requests;

import jakarta.validation.constraints.*;

public class RequestForm {
    @NotBlank @Size(max = 120)
    private String title;
    @NotBlank @Size(max = 1000)
    private String description;
    @NotBlank @Size(max = 150)
    private String location;
    @NotNull
    private Long categoryId;
    public RequestForm() {}
    public RequestForm(MaintenanceRequest request) {
        title = request.getTitle();
        description = request.getDescription();
        location = request.getLocation();
        categoryId = request.getCategory().getId();
    }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
}
