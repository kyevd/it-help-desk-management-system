package manager;

import data.AppData;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import model.Ticket;

/**
 * Handles ticket CRUD operations, searching, and category management.
 */
public class TicketManager {

    private final AppData appData;

    public TicketManager(AppData appData) {
        this.appData = Objects.requireNonNull(appData, "AppData is required.");
    }

    public Ticket createTicket(String customerName, String issueTitle,
                               String description, String category,
                               Ticket.Priority priority) {
        String savedCategory = findCategory(category);
        if (savedCategory == null) {
            throw new IllegalArgumentException("Please select an existing category.");
        }

        Ticket ticket = new Ticket(
                appData.nextTicketId(), customerName, issueTitle,
                description, savedCategory, priority);
        appData.addTicket(ticket);
        return ticket;
    }

    public List<Ticket> getAllTickets() {
        return appData.getTickets();
    }

    public Ticket findTicketById(int ticketId) {
        return appData.findTicketById(ticketId);
    }

    /**
     * Searches ticket ID, customer name, issue title, and category.
     */
    public List<Ticket> searchTickets(String query) {
        String cleanQuery = query == null ? "" : query.trim().toLowerCase();
        List<Ticket> matches = new ArrayList<>();

        for (Ticket ticket : appData.getTickets()) {
            boolean matchesId = String.valueOf(ticket.getId()).contains(cleanQuery);
            boolean matchesCustomer = ticket.getCustomerName()
                    .toLowerCase().contains(cleanQuery);
            boolean matchesTitle = ticket.getIssueTitle()
                    .toLowerCase().contains(cleanQuery);
            boolean matchesCategory = ticket.getCategory()
                    .toLowerCase().contains(cleanQuery);

            if (matchesId || matchesCustomer || matchesTitle || matchesCategory) {
                matches.add(ticket);
            }
        }
        return matches;
    }

    /**
     * Updates editable ticket details. Workflow status and assignment are
     * intentionally handled by WorkflowManager.
     */
    public void updateTicket(int ticketId, String customerName,
                             String issueTitle, String description,
                             String category, Ticket.Priority priority) {
        Ticket ticket = requireTicket(ticketId);
        ensureEditable(ticket);
        String savedCategory = findCategory(category);
        if (savedCategory == null) {
            throw new IllegalArgumentException("Please select an existing category.");
        }

        try {
            ticket.setCustomerName(customerName);
            ticket.setIssueTitle(issueTitle);
            ticket.setDescription(description);
            ticket.setCategory(savedCategory);
            ticket.setPriority(priority);
            appData.updateTicket(ticket);
        } catch (RuntimeException e) {
            appData.reload(); // discard partial edits so memory matches the database
            throw e;
        }
    }

    /**
     * Deletes only a new, unassigned Open ticket. Tickets that have entered
     * the workflow should be cancelled so their records are preserved.
     */
    public void deleteTicket(int ticketId) {
        Ticket ticket = requireTicket(ticketId);
        if (ticket.getStatus() != Ticket.Status.OPEN || ticket.isAssigned()) {
            throw new IllegalStateException(
                    "Only an unassigned Open ticket can be deleted. Cancel it instead.");
        }
        appData.removeTicket(ticket);
    }

    public List<String> getCategories() {
        return appData.getCategories();
    }

    public void addCategory(String category) {
        String cleanCategory = requireText(category, "Category");
        if (findCategory(cleanCategory) != null) {
            throw new IllegalArgumentException("That category already exists.");
        }
        appData.addCategory(cleanCategory);
    }

    /**
     * A category cannot be removed while a ticket still uses it.
     */
    public void removeCategory(String category) {
        String savedCategory = findCategory(category);
        if (savedCategory == null) {
            throw new IllegalArgumentException("Category was not found.");
        }
        for (Ticket ticket : appData.getTickets()) {
            if (ticket.getCategory().equalsIgnoreCase(savedCategory)) {
                throw new IllegalStateException(
                        "This category is still used by an existing ticket.");
            }
        }
        appData.removeCategory(savedCategory);
    }

    private Ticket requireTicket(int ticketId) {
        Ticket ticket = appData.findTicketById(ticketId);
        if (ticket == null) {
            throw new IllegalArgumentException("Ticket was not found.");
        }
        return ticket;
    }

    private void ensureEditable(Ticket ticket) {
        if (ticket.getStatus() == Ticket.Status.RESOLVED
                || ticket.getStatus() == Ticket.Status.CANCELLED) {
            throw new IllegalStateException(
                    "Completed or cancelled tickets cannot be edited.");
        }
    }

    private String findCategory(String category) {
        if (category == null) {
            return null;
        }
        String cleanCategory = category.trim();
        for (String savedCategory : appData.getCategories()) {
            if (savedCategory.equalsIgnoreCase(cleanCategory)) {
                return savedCategory;
            }
        }
        return null;
    }

    private String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }
}
