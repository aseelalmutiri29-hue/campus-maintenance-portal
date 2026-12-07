package edu.campus.maintenance.requests;

public enum RequestStatus {
    PENDING("Pending"), IN_PROGRESS("In Progress"), COMPLETED("Completed"), CANCELLED("Cancelled");
    private final String label;
    RequestStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
}
