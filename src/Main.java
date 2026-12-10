import data.AppData;
import gui.MainFrame;
import javax.swing.SwingUtilities;
import manager.TechnicianManager;
import manager.TicketManager;
import manager.WorkflowManager;
import model.Technician;
import model.Ticket;

/**
 * Entry point of the IT Help Desk and Support Ticket Management System.
 *
 * <p>Run this class to start the application. To fill the system with sample
 * tickets for testing or the demo, either pass the argument --demo or change
 * LOAD_DEMO_DATA to true.</p>
 */
public class Main {

    private static final boolean LOAD_DEMO_DATA = false;

    public static void main(String[] args) {
        boolean demo = LOAD_DEMO_DATA || hasDemoFlag(args);

        SwingUtilities.invokeLater(() -> {
            AppData appData = new AppData();
            if (demo) {
                loadDemoData(appData);
            }
            MainFrame frame = new MainFrame(appData);
            frame.setVisible(true);
        });
    }

    private static boolean hasDemoFlag(String[] args) {
        for (String argument : args) {
            if ("--demo".equalsIgnoreCase(argument)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Adds sample technicians and tickets through the real managers, so every
     * workflow rule is respected.
     */
    static void loadDemoData(AppData appData) {
        TicketManager tickets = new TicketManager(appData);
        TechnicianManager technicians = new TechnicianManager(appData);
        WorkflowManager workflow = new WorkflowManager(appData);

        Technician juan = technicians.registerTechnician(
                "Juan Dela Cruz", "juan@helpdesk.local", "Network");
        Technician maria = technicians.registerTechnician(
                "Maria Santos", "maria@helpdesk.local", "Hardware");
        Technician paolo = technicians.registerTechnician(
                "Paolo Reyes", "paolo@helpdesk.local", "Software");

        // Open
        tickets.createTicket("Ana Lopez", "Wi-Fi keeps disconnecting",
                "Connection drops every hour in Room 204.", "Network",
                Ticket.Priority.HIGH);
        tickets.createTicket("Ben Cruz", "Cannot log in to email",
                "Password is rejected after the weekend.", "Account",
                Ticket.Priority.URGENT);

        // Assigned
        Ticket printer = tickets.createTicket("Carla Diaz", "Printer offline",
                "Office printer shows offline on every PC.", "Hardware",
                Ticket.Priority.MEDIUM);
        workflow.assignTechnician(printer.getId(), maria.getId());

        // In Progress
        Ticket office = tickets.createTicket("Dan Torres",
                "Office will not activate",
                "Activation error after the latest update.", "Software",
                Ticket.Priority.HIGH);
        workflow.assignTechnician(office.getId(), paolo.getId());
        workflow.updateStatus(office.getId(), Ticket.Status.IN_PROGRESS);

        Ticket vpn = tickets.createTicket("Ella Ramos", "VPN error 691",
                "Cannot connect to the company VPN from home.", "Network",
                Ticket.Priority.MEDIUM);
        workflow.assignTechnician(vpn.getId(), juan.getId());
        workflow.updateStatus(vpn.getId(), Ticket.Status.IN_PROGRESS);

        // Pending
        Ticket monitor = tickets.createTicket("Femi Santos",
                "Request second monitor",
                "Needs a second monitor for the accounting desk.", "Hardware",
                Ticket.Priority.LOW);
        workflow.assignTechnician(monitor.getId(), maria.getId());
        workflow.updateStatus(monitor.getId(), Ticket.Status.PENDING);

        Ticket design = tickets.createTicket("Gina Flores",
                "Install design software",
                "Waiting for the license key from the vendor.", "Software",
                Ticket.Priority.MEDIUM);
        workflow.assignTechnician(design.getId(), paolo.getId());
        workflow.updateStatus(design.getId(), Ticket.Status.PENDING);

        // Resolved
        Ticket password = tickets.createTicket("Hans Lim", "Password reset",
                "Locked out of the HR portal.", "Account",
                Ticket.Priority.LOW);
        workflow.assignTechnician(password.getId(), juan.getId());
        workflow.updateStatus(password.getId(), Ticket.Status.IN_PROGRESS);
        workflow.resolveTicket(password.getId(),
                "Password reset and the user logged in successfully.");

        Ticket keyboard = tickets.createTicket("Iris Tan",
                "Keyboard keys not working",
                "Several keys do not respond.", "Hardware",
                Ticket.Priority.MEDIUM);
        workflow.assignTechnician(keyboard.getId(), maria.getId());
        workflow.updateStatus(keyboard.getId(), Ticket.Status.IN_PROGRESS);
        workflow.resolveTicket(keyboard.getId(),
                "Replaced the keyboard with a spare unit.");

        Ticket switchPort = tickets.createTicket("Jon Uy", "Dead network port",
                "Wall port in the finance office has no link.", "Network",
                Ticket.Priority.HIGH);
        workflow.assignTechnician(switchPort.getId(), juan.getId());
        workflow.updateStatus(switchPort.getId(), Ticket.Status.IN_PROGRESS);
        workflow.resolveTicket(switchPort.getId(),
                "Moved the cable to a working switch port.");

        // Cancelled
        Ticket duplicate = tickets.createTicket("Kim Go", "Duplicate request",
                "Same issue as an earlier ticket.", "Other",
                Ticket.Priority.LOW);
        workflow.cancelTicket(duplicate.getId());
    }
}
