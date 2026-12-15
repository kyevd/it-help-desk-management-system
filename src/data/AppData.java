package data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import model.Technician;
import model.Ticket;

/**
 * Shared application data, stored in the SQLite file db/helpdesk.db.
 *
 * <p>All managers receive the same AppData instance. Data is loaded into
 * memory when the app starts, and every add, update, or remove is written to
 * the database before the in-memory lists change. The public methods are the
 * same as the earlier in-memory version, so the GUI does not need to change.</p>
 *
 * <p>Database failures are reported as IllegalStateException with a readable
 * message.</p>
 */
public class AppData {

    // SQLite's CURRENT_TIMESTAMP is UTC; the app works in local time.
    private static final DateTimeFormatter DB_TIME =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final List<Ticket> tickets = new ArrayList<>();
    private final List<Technician> technicians = new ArrayList<>();
    private final List<String> categories = new ArrayList<>();
    private int nextTicketId = 1;
    private int nextTechnicianId = 1;

    @FunctionalInterface
    private interface Binder {
        void bind(PreparedStatement ps) throws SQLException;
    }

    public AppData() {
        reload();
    }

    /**
     * Re-reads everything from the database. Managers call this to discard
     * in-memory changes when a save fails.
     */
    public final void reload() {
        List<String> newCategories = new ArrayList<>();
        List<Technician> newTechnicians = new ArrayList<>();
        List<Ticket> newTickets = new ArrayList<>();
        int newNextTicketId;
        int newNextTechnicianId;

        try (Connection c = DatabaseManager.connect();
             Statement st = c.createStatement()) {

            try (ResultSet rs = st.executeQuery(
                    "SELECT name FROM categories ORDER BY category_id")) {
                while (rs.next()) {
                    newCategories.add(rs.getString("name"));
                }
            }

            try (ResultSet rs = st.executeQuery(
                    "SELECT technician_id, full_name, email, specialization, is_active "
                    + "FROM technicians ORDER BY technician_id")) {
                while (rs.next()) {
                    newTechnicians.add(new Technician(
                            rs.getInt("technician_id"),
                            rs.getString("full_name"),
                            rs.getString("email"),
                            rs.getString("specialization"),
                            rs.getInt("is_active") != 0));
                }
            }

            try (ResultSet rs = st.executeQuery(
                    "SELECT t.ticket_id, t.customer_name, t.issue_title, t.description, "
                    + "c.name AS category, t.priority, t.status, t.technician_id, "
                    + "t.resolution_notes, t.created_at "
                    + "FROM tickets t JOIN categories c ON c.category_id = t.category_id "
                    + "ORDER BY t.ticket_id")) {
                while (rs.next()) {
                    int technicianValue = rs.getInt("technician_id");
                    Integer technicianId = rs.wasNull() ? null : technicianValue;
                    newTickets.add(new Ticket(
                            rs.getInt("ticket_id"),
                            fromDbTime(rs.getString("created_at")),
                            rs.getString("customer_name"),
                            rs.getString("issue_title"),
                            rs.getString("description"),
                            rs.getString("category"),
                            parsePriority(rs.getString("priority")),
                            parseStatus(rs.getString("status")),
                            technicianId,
                            rs.getString("resolution_notes")));
                }
            }

            newNextTicketId = nextId(st, "tickets", "ticket_id");
            newNextTechnicianId = nextId(st, "technicians", "technician_id");
        } catch (SQLException e) {
            throw dbError("load data", e);
        }

        categories.clear();
        categories.addAll(newCategories);
        technicians.clear();
        technicians.addAll(newTechnicians);
        tickets.clear();
        tickets.addAll(newTickets);
        nextTicketId = newNextTicketId;
        nextTechnicianId = newNextTechnicianId;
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

    // ---------------------------------------------------------------- tickets

    public void addTicket(Ticket ticket) {
        Ticket newTicket = Objects.requireNonNull(ticket, "Ticket is required.");
        if (findTicketById(newTicket.getId()) != null) {
            throw new IllegalArgumentException("A ticket with this ID already exists.");
        }

        String sql = "INSERT INTO tickets (ticket_id, customer_name, issue_title, "
                + "description, category_id, priority, status, technician_id, "
                + "resolution_notes, created_at, updated_at) "
                + "VALUES (?, ?, ?, ?, (SELECT category_id FROM categories WHERE name = ?), "
                + "?, ?, ?, ?, ?, ?)";
        execute("save the ticket", sql, ps -> {
            String created = toDbTime(newTicket.getCreatedAt());
            ps.setInt(1, newTicket.getId());
            ps.setString(2, newTicket.getCustomerName());
            ps.setString(3, newTicket.getIssueTitle());
            ps.setString(4, newTicket.getDescription());
            ps.setString(5, newTicket.getCategory());
            ps.setString(6, newTicket.getPriority().toString());
            ps.setString(7, newTicket.getStatus().toString());
            setNullableInt(ps, 8, newTicket.getTechnicianId());
            ps.setString(9, newTicket.getResolutionNotes());
            ps.setString(10, created);
            ps.setString(11, created);
        });

        tickets.add(newTicket);
        if (newTicket.getId() >= nextTicketId) {
            nextTicketId = newTicket.getId() + 1;
        }
    }

    /**
     * Writes the current state of an existing ticket to the database. Call this
     * after changing the ticket's fields.
     */
    public void updateTicket(Ticket ticket) {
        Ticket saved = Objects.requireNonNull(ticket, "Ticket is required.");
        String sql = "UPDATE tickets SET customer_name = ?, issue_title = ?, "
                + "description = ?, "
                + "category_id = (SELECT category_id FROM categories WHERE name = ?), "
                + "priority = ?, status = ?, technician_id = ?, resolution_notes = ?, "
                + "updated_at = CURRENT_TIMESTAMP WHERE ticket_id = ?";
        int changed = execute("update the ticket", sql, ps -> {
            ps.setString(1, saved.getCustomerName());
            ps.setString(2, saved.getIssueTitle());
            ps.setString(3, saved.getDescription());
            ps.setString(4, saved.getCategory());
            ps.setString(5, saved.getPriority().toString());
            ps.setString(6, saved.getStatus().toString());
            setNullableInt(ps, 7, saved.getTechnicianId());
            ps.setString(8, saved.getResolutionNotes());
            ps.setInt(9, saved.getId());
        });
        if (changed == 0) {
            throw new IllegalStateException("Ticket was not found in the database.");
        }
    }

    public void removeTicket(Ticket ticket) {
        Ticket removed = Objects.requireNonNull(ticket, "Ticket is required.");
        execute("delete the ticket", "DELETE FROM tickets WHERE ticket_id = ?",
                ps -> ps.setInt(1, removed.getId()));
        tickets.remove(removed);
    }

    public Ticket findTicketById(int ticketId) {
        for (Ticket ticket : tickets) {
            if (ticket.getId() == ticketId) {
                return ticket;
            }
        }
        return null;
    }

    // ------------------------------------------------------------ technicians

    public void addTechnician(Technician technician) {
        Technician newTechnician = Objects.requireNonNull(
                technician, "Technician is required.");
        if (findTechnicianById(newTechnician.getId()) != null) {
            throw new IllegalArgumentException(
                    "A technician with this ID already exists.");
        }

        String sql = "INSERT INTO technicians "
                + "(technician_id, full_name, email, specialization, is_active) "
                + "VALUES (?, ?, ?, ?, ?)";
        execute("save the technician", sql, ps -> {
            ps.setInt(1, newTechnician.getId());
            ps.setString(2, newTechnician.getFullName());
            ps.setString(3, newTechnician.getEmail());
            ps.setString(4, newTechnician.getSpecialization());
            ps.setInt(5, newTechnician.isActive() ? 1 : 0);
        });

        technicians.add(newTechnician);
        if (newTechnician.getId() >= nextTechnicianId) {
            nextTechnicianId = newTechnician.getId() + 1;
        }
    }

    /**
     * Writes the current state of an existing technician to the database.
     */
    public void updateTechnician(Technician technician) {
        Technician saved = Objects.requireNonNull(technician, "Technician is required.");
        String sql = "UPDATE technicians SET full_name = ?, email = ?, "
                + "specialization = ?, is_active = ? WHERE technician_id = ?";
        int changed = execute("update the technician", sql, ps -> {
            ps.setString(1, saved.getFullName());
            ps.setString(2, saved.getEmail());
            ps.setString(3, saved.getSpecialization());
            ps.setInt(4, saved.isActive() ? 1 : 0);
            ps.setInt(5, saved.getId());
        });
        if (changed == 0) {
            throw new IllegalStateException("Technician was not found in the database.");
        }
    }

    public void removeTechnician(Technician technician) {
        Technician removed = Objects.requireNonNull(
                technician, "Technician is required.");
        execute("delete the technician",
                "DELETE FROM technicians WHERE technician_id = ?",
                ps -> ps.setInt(1, removed.getId()));
        technicians.remove(removed);
    }

    public Technician findTechnicianById(int technicianId) {
        for (Technician technician : technicians) {
            if (technician.getId() == technicianId) {
                return technician;
            }
        }
        return null;
    }

    // ------------------------------------------------------------- categories

    public void addCategory(String category) {
        String newCategory = Objects.requireNonNull(category, "Category is required.");
        execute("save the category", "INSERT INTO categories (name) VALUES (?)",
                ps -> ps.setString(1, newCategory));
        categories.add(newCategory);
    }

    public void removeCategory(String category) {
        execute("delete the category", "DELETE FROM categories WHERE name = ?",
                ps -> ps.setString(1, category));
        categories.remove(category);
    }

    // ---------------------------------------------------------------- helpers

    private int execute(String action, String sql, Binder binder) {
        try (Connection c = DatabaseManager.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            binder.bind(ps);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw dbError(action, e);
        }
    }

    private static void setNullableInt(PreparedStatement ps, int index, Integer value)
            throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.INTEGER);
        } else {
            ps.setInt(index, value);
        }
    }

    /**
     * Next ID = highest ID ever used + 1. AUTOINCREMENT tracks IDs of deleted
     * rows in sqlite_sequence, so those IDs are not reused.
     */
    private static int nextId(Statement st, String table, String idColumn)
            throws SQLException {
        int highest = 0;
        try (ResultSet rs = st.executeQuery(
                "SELECT MAX(" + idColumn + ") FROM " + table)) {
            if (rs.next()) {
                highest = rs.getInt(1);
            }
        }
        try (ResultSet rs = st.executeQuery(
                "SELECT seq FROM sqlite_sequence WHERE name = '" + table + "'")) {
            if (rs.next()) {
                highest = Math.max(highest, rs.getInt(1));
            }
        }
        return highest + 1;
    }

    private static String toDbTime(LocalDateTime local) {
        return local.atZone(ZoneId.systemDefault())
                .withZoneSameInstant(ZoneOffset.UTC)
                .toLocalDateTime()
                .format(DB_TIME);
    }

    private static LocalDateTime fromDbTime(String text) {
        if (text == null || text.length() < 19) {
            return LocalDateTime.now();
        }
        return LocalDateTime.parse(text.substring(0, 19), DB_TIME)
                .atZone(ZoneOffset.UTC)
                .withZoneSameInstant(ZoneId.systemDefault())
                .toLocalDateTime();
    }

    private static Ticket.Priority parsePriority(String text) {
        for (Ticket.Priority priority : Ticket.Priority.values()) {
            if (priority.toString().equals(text)) {
                return priority;
            }
        }
        throw new IllegalStateException("Unknown priority in database: " + text);
    }

    private static Ticket.Status parseStatus(String text) {
        for (Ticket.Status status : Ticket.Status.values()) {
            if (status.toString().equals(text)) {
                return status;
            }
        }
        throw new IllegalStateException("Unknown status in database: " + text);
    }

    private static IllegalStateException dbError(String action, SQLException e) {
        return new IllegalStateException(
                "Database error while trying to " + action + ": " + e.getMessage(), e);
    }
}
