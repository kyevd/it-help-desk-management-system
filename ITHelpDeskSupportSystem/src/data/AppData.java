package data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import model.Technician;
import model.Ticket;

/**
 * Shared in-memory application data.
 *
 * <p>All managers receive the same AppData instance. This keeps the project
 * simple while making sure that the ticket, technician, and category screens
 * see the same collections.</p>
 */
public class AppData {

    private final List<Ticket> tickets;
    private final List<Technician> technicians;
    private final List<String> categories;
    private int nextTicketId;
    private int nextTechnicianId;

    public AppData() {
        tickets = new ArrayList<>();
        technicians = new ArrayList<>();
        categories = new ArrayList<>();
        nextTicketId = 1;
        nextTechnicianId = 1;

        categories.add("Hardware");
        categories.add("Software");
        categories.add("Network");
        categories.add("Account");
        categories.add("Other");
    }

    public List<Ticket> getTickets() {
        return Collections.unmodifiableList(tickets);
    }

    public List<Technician> getTechnicians() {
        return Collections.unmodifiableList(technicians);
    }

    public List<String> getCategories() {
        return Collections.unmodifiableList(categories);
    }

    /**
     * Returns the next available ticket ID and reserves it.
     */
    public int nextTicketId() {
        return nextTicketId++;
    }

    /**
     * Returns the next available technician ID and reserves it.
     */
    public int nextTechnicianId() {
        return nextTechnicianId++;
    }

    public void addTicket(Ticket ticket) {
        Ticket newTicket = Objects.requireNonNull(ticket, "Ticket is required.");
        if (findTicketById(newTicket.getId()) != null) {
            throw new IllegalArgumentException("A ticket with this ID already exists.");
        }
        tickets.add(newTicket);
        if (newTicket.getId() >= nextTicketId) {
            nextTicketId = newTicket.getId() + 1;
        }
    }

    public void removeTicket(Ticket ticket) {
        tickets.remove(Objects.requireNonNull(ticket, "Ticket is required."));
    }

    public void addTechnician(Technician technician) {
        Technician newTechnician = Objects.requireNonNull(
                technician, "Technician is required.");
        if (findTechnicianById(newTechnician.getId()) != null) {
            throw new IllegalArgumentException(
                    "A technician with this ID already exists.");
        }
        technicians.add(newTechnician);
        if (newTechnician.getId() >= nextTechnicianId) {
            nextTechnicianId = newTechnician.getId() + 1;
        }
    }

    public void removeTechnician(Technician technician) {
        technicians.remove(Objects.requireNonNull(
                technician, "Technician is required."));
    }

    public void addCategory(String category) {
        categories.add(Objects.requireNonNull(category, "Category is required."));
    }

    public void removeCategory(String category) {
        categories.remove(category);
    }

    public Ticket findTicketById(int ticketId) {
        for (Ticket ticket : tickets) {
            if (ticket.getId() == ticketId) {
                return ticket;
            }
        }
        return null;
    }

    public Technician findTechnicianById(int technicianId) {
        for (Technician technician : technicians) {
            if (technician.getId() == technicianId) {
                return technician;
            }
        }
        return null;
    }
}
