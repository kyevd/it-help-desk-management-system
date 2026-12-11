package manager;

import data.AppData;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import model.Technician;
import model.Ticket;

/**
 * Handles technician registration, editing, activation, and removal.
 */
public class TechnicianManager {

    private final AppData appData;

    public TechnicianManager(AppData appData) {
        this.appData = Objects.requireNonNull(appData, "AppData is required.");
    }

    public Technician registerTechnician(String fullName, String email,
                                         String specialization) {
        Technician technician = new Technician(
                appData.nextTechnicianId(), fullName, email, specialization);
        appData.addTechnician(technician);
        return technician;
    }

    public List<Technician> getAllTechnicians() {
        return appData.getTechnicians();
    }

    public List<Technician> getActiveTechnicians() {
        List<Technician> activeTechnicians = new ArrayList<>();
        for (Technician technician : appData.getTechnicians()) {
            if (technician.isActive()) {
                activeTechnicians.add(technician);
            }
        }
        return activeTechnicians;
    }

    public int getAssignedTicketCount(int technicianId) {
        int count = 0;
        for (Ticket ticket : appData.getTickets()) {
            if (Integer.valueOf(technicianId).equals(ticket.getTechnicianId())) {
                count++;
            }
        }
        return count;
    }

    public Technician findTechnicianById(int technicianId) {
        return appData.findTechnicianById(technicianId);
    }

    public void updateTechnician(int technicianId, String fullName,
                                 String email, String specialization) {
        Technician technician = requireTechnician(technicianId);
        technician.setFullName(fullName);
        technician.setEmail(email);
        technician.setSpecialization(specialization);
    }

    public void setTechnicianActive(int technicianId, boolean active) {
        requireTechnician(technicianId).setActive(active);
    }

    /**
     * Removes a technician only when no ticket currently refers to that ID.
     * Deactivation is safer when a technician needs to be kept for history.
     */
    public void removeTechnician(int technicianId) {
        Technician technician = requireTechnician(technicianId);
        for (Ticket ticket : appData.getTickets()) {
            if (Integer.valueOf(technicianId).equals(ticket.getTechnicianId())) {
                throw new IllegalStateException(
                        "This technician is assigned to a ticket. Deactivate instead.");
            }
        }
        appData.removeTechnician(technician);
    }

    private Technician requireTechnician(int technicianId) {
        Technician technician = appData.findTechnicianById(technicianId);
        if (technician == null) {
            throw new IllegalArgumentException("Technician was not found.");
        }
        return technician;
    }
}
