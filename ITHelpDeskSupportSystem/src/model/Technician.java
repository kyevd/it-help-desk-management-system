package model;

/**
 * Represents a technician who can be assigned to support tickets.
 */
public class Technician {

    private final int id;
    private String fullName;
    private String email;
    private String specialization;
    private boolean active;

    /**
     * Creates an active technician record.
     */
    public Technician(int id, String fullName, String email,
                     String specialization) {
        this(id, fullName, email, specialization, true);
    }

    /**
     * Creates a technician record with an explicit active state.
     */
    public Technician(int id, String fullName, String email,
                     String specialization, boolean active) {
        if (id <= 0) {
            throw new IllegalArgumentException("Technician ID must be greater than zero.");
        }

        this.id = id;
        this.active = active;
        setFullName(fullName);
        setEmail(email);
        setSpecialization(specialization);
    }

    public int getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = requireText(fullName, "Technician name");
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        String cleanEmail = requireText(email, "Email");
        if (!cleanEmail.contains("@") || cleanEmail.startsWith("@")
                || cleanEmail.endsWith("@")) {
            throw new IllegalArgumentException("Email must contain a valid @ address marker.");
        }
        this.email = cleanEmail;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = requireText(specialization, "Specialization");
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    private String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    @Override
    public String toString() {
        return id + " - " + fullName;
    }
}
