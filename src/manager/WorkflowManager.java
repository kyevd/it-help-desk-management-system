package manager;

import data.AppData;
import java.util.Objects;
import model.Technician;
import model.Ticket;

/**
 * Applies technician assignment and ticket status workflow rules.
 */
public class WorkflowManager {

    private final AppData appData;

    public WorkflowManager(AppData appData) {
        this.appData = Objects.requireNonNull(appData, "AppData is required.");
    }

    /**
     * Assigns an active, existing technician to a ticket. An Open ticket moves
     * to Assigned automatically.
     */
    public void assignTechnician(int ticketId, int technicianId) {
        Ticket ticket = requireTicket(ticketId);
        Technician technician = appData.findTechnicianById(technicianId);
        if (technician == null) {
            throw new IllegalArgumentException("Technician was not found.");
        }
        if (!technician.isActive()) {
            throw new IllegalStateException("An inactive technician cannot be assigned.");
        }
        if (isTerminal(ticket)) {
            throw new IllegalStateException(
                    "Resolved or cancelled tickets cannot be assigned.");
        }

        ticket.setTechnicianId(technicianId);
        if (ticket.getStatus() == Ticket.Status.OPEN) {
            ticket.setStatus(Ticket.Status.ASSIGNED);
        }
        save(ticket);
    }

    /**
     * Removes an assignment only while the ticket is Open or Assigned.
     */
    public void unassignTechnician(int ticketId) {
        Ticket ticket = requireTicket(ticketId);
        if (!ticket.isAssigned()) {
            return;
        }
        if (ticket.getStatus() != Ticket.Status.ASSIGNED) {
            throw new IllegalStateException(
                    "Only an Assigned ticket can be unassigned.");
        }

        ticket.setTechnicianId(null);
        ticket.setStatus(Ticket.Status.OPEN);
        save(ticket);
    }

    /**
     * Updates status only when the requested transition is allowed.
     */
    public void updateStatus(int ticketId, Ticket.Status requestedStatus) {
        Ticket ticket = requireTicket(ticketId);
        validateStatusChange(ticket, requestedStatus);
        ticket.setStatus(requestedStatus);
        save(ticket);
    }

    public void recordResolutionNotes(int ticketId, String resolutionNotes) {
        Ticket ticket = requireTicket(ticketId);
        if (ticket.getStatus() == Ticket.Status.CANCELLED) {
            throw new IllegalStateException(
                    "Cancelled tickets cannot receive resolution notes.");
        }
        ticket.setResolutionNotes(resolutionNotes);
        save(ticket);
    }

    /**
     * Records notes and resolves a ticket as one workflow operation.
     */
    public void resolveTicket(int ticketId, String resolutionNotes) {
        Ticket ticket = requireTicket(ticketId);
        validateStatusChange(ticket, Ticket.Status.RESOLVED, false);
        if (resolutionNotes == null || resolutionNotes.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Resolution notes are required before resolving a ticket.");
        }

        ticket.setResolutionNotes(resolutionNotes);
        ticket.setStatus(Ticket.Status.RESOLVED);
        save(ticket);
    }

    public void cancelTicket(int ticketId) {
        updateStatus(ticketId, Ticket.Status.CANCELLED);
    }

    private void validateStatusChange(Ticket ticket,
                                      Ticket.Status requestedStatus) {
        validateStatusChange(ticket, requestedStatus, true);
    }

    private void validateStatusChange(Ticket ticket,
                                      Ticket.Status requestedStatus,
                                      boolean requireExistingResolutionNotes) {
        if (requestedStatus == null) {
            throw new IllegalArgumentException("A status is required.");
        }
        if (ticket.getStatus() == requestedStatus) {
            if (requestedStatus == Ticket.Status.RESOLVED
                    && requireExistingResolutionNotes
                    && !ticket.hasResolutionNotes()) {
                throw new IllegalStateException(
                        "A ticket cannot be marked Resolved without resolution notes.");
            }
            return;
        }
        if (isTerminal(ticket)) {
            throw new IllegalStateException(
                    "Resolved or cancelled tickets cannot change status.");
        }
        if (requestedStatus == Ticket.Status.ASSIGNED
                && !ticket.isAssigned()) {
            throw new IllegalStateException(
                    "A ticket must have a technician before it is Assigned.");
        }
        if (requestedStatus == Ticket.Status.IN_PROGRESS
                && !ticket.isAssigned()) {
            throw new IllegalStateException(
                    "A ticket must have a technician before work can begin.");
        }
        if (!isAllowedTransition(ticket.getStatus(), requestedStatus)) {
            throw new IllegalStateException(
                    "That status transition is not allowed from "
                            + ticket.getStatus() + ".");
        }
        if (requestedStatus == Ticket.Status.RESOLVED
                && requireExistingResolutionNotes
                && !ticket.hasResolutionNotes()) {
            throw new IllegalStateException(
                    "A ticket cannot be marked Resolved without resolution notes.");
        }
    }

    private boolean isAllowedTransition(Ticket.Status currentStatus,
                                        Ticket.Status requestedStatus) {
        switch (currentStatus) {
            case OPEN:
                return requestedStatus == Ticket.Status.ASSIGNED
                        || requestedStatus == Ticket.Status.CANCELLED;
            case ASSIGNED:
                return requestedStatus == Ticket.Status.IN_PROGRESS
                        || requestedStatus == Ticket.Status.PENDING
                        || requestedStatus == Ticket.Status.CANCELLED;
            case IN_PROGRESS:
                return requestedStatus == Ticket.Status.PENDING
                        || requestedStatus == Ticket.Status.RESOLVED
                        || requestedStatus == Ticket.Status.CANCELLED;
            case PENDING:
                return requestedStatus == Ticket.Status.IN_PROGRESS
                        || requestedStatus == Ticket.Status.RESOLVED
                        || requestedStatus == Ticket.Status.CANCELLED;
            case RESOLVED:
            case CANCELLED:
                return false;
            default:
                return false;
        }
    }

    private boolean isTerminal(Ticket ticket) {
        return ticket.getStatus() == Ticket.Status.RESOLVED
                || ticket.getStatus() == Ticket.Status.CANCELLED;
    }

    /**
     * Saves the ticket. If the save fails, the in-memory change is discarded by
     * reloading from the database, so the screen never shows unsaved data.
     */
    private void save(Ticket ticket) {
        try {
            appData.updateTicket(ticket);
        } catch (RuntimeException e) {
            appData.reload();
            throw e;
        }
    }

    private Ticket requireTicket(int ticketId) {
        Ticket ticket = appData.findTicketById(ticketId);
        if (ticket == null) {
            throw new IllegalArgumentException("Ticket was not found.");
        }
        return ticket;
    }
}
