package model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents one support ticket submitted to the IT help desk.
 *
 * <p>The class stores ticket data and protects its fields through getters and
 * validated setters. Rules that depend on other objects, such as whether a
 * technician exists or whether a status transition is allowed, belong in the
 * manager classes.</p>
 */
public class Ticket {

    public enum Priority {
        LOW("Low"),
        MEDIUM("Medium"),
        HIGH("High"),
        URGENT("Urgent");

        private final String displayName;

        Priority(String displayName) {
            this.displayName = displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    public enum Status {
        OPEN("Open"),
        ASSIGNED("Assigned"),
        IN_PROGRESS("In Progress"),
        PENDING("Pending"),
        RESOLVED("Resolved"),
        CANCELLED("Cancelled");

        private final String displayName;

        Status(String displayName) {
            this.displayName = displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    private final int id;
    private final LocalDateTime createdAt;
    private String customerName;
    private String issueTitle;
    private String description;
    private String category;
    private Priority priority;
    private Status status;
    private Integer technicianId;
    private String resolutionNotes;

    /**
     * Creates a new ticket. New tickets always begin with Open status.
     */
    public Ticket(int id, String customerName, String issueTitle,
                  String description, String category, Priority priority) {
        if (id <= 0) {
            throw new IllegalArgumentException("Ticket ID must be greater than zero.");
        }

        this.id = id;
        this.createdAt = LocalDateTime.now();
        this.status = Status.OPEN;
        this.technicianId = null;
        this.resolutionNotes = "";

        setCustomerName(customerName);
        setIssueTitle(issueTitle);
        setDescription(description);
        setCategory(category);
        setPriority(priority);
    }

    /**
     * Rebuilds a ticket that was loaded from the database, keeping its saved
     * status, technician, resolution notes, and creation time.
     */
    public Ticket(int id, LocalDateTime createdAt, String customerName,
                  String issueTitle, String description, String category,
                  Priority priority, Status status, Integer technicianId,
                  String resolutionNotes) {
        if (id <= 0) {
            throw new IllegalArgumentException("Ticket ID must be greater than zero.");
        }

        this.id = id;
        this.createdAt = Objects.requireNonNull(createdAt, "Created time is required.");
        this.status = Status.OPEN;
        this.technicianId = null;
        this.resolutionNotes = "";

        setCustomerName(customerName);
        setIssueTitle(issueTitle);
        setDescription(description);
        setCategory(category);
        setPriority(priority);
        setTechnicianId(technicianId);
        // Notes must be set before status so a Resolved ticket passes its check.
        setResolutionNotes(resolutionNotes == null ? "" : resolutionNotes);
        setStatus(status);
    }

    public int getId() {
        return id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = requireText(customerName, "Customer name");
    }

    public String getIssueTitle() {
        return issueTitle;
    }

    public void setIssueTitle(String issueTitle) {
        this.issueTitle = requireText(issueTitle, "Issue title");
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = requireText(description, "Description");
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = requireText(category, "Category");
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = Objects.requireNonNull(priority, "Priority is required.");
    }

    public Status getStatus() {
        return status;
    }

    /**
     * Status changes should normally be made by WorkflowManager after it has
     * validated the requested transition.
     */
    public void setStatus(Status status) {
        Status requestedStatus = Objects.requireNonNull(status, "Status is required.");
        if (requestedStatus == Status.RESOLVED && !hasResolutionNotes()) {
            throw new IllegalStateException(
                    "A ticket cannot be marked Resolved without resolution notes.");
        }
        this.status = requestedStatus;
    }

    public Integer getTechnicianId() {
        return technicianId;
    }

    public boolean isAssigned() {
        return technicianId != null;
    }

    public void setTechnicianId(Integer technicianId) {
        if (technicianId != null && technicianId <= 0) {
            throw new IllegalArgumentException("Technician ID must be greater than zero.");
        }
        this.technicianId = technicianId;
    }

    public String getResolutionNotes() {
        return resolutionNotes;
    }

    public void setResolutionNotes(String resolutionNotes) {
        if (resolutionNotes == null) {
            throw new IllegalArgumentException("Resolution notes cannot be null.");
        }
        this.resolutionNotes = resolutionNotes.trim();
    }

    public boolean hasResolutionNotes() {
        return !resolutionNotes.isEmpty();
    }

    private String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }
}
