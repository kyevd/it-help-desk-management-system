package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import model.Ticket;
import manager.TicketManager;

/**
 * Form used to create a new ticket or edit an existing ticket.
 *
 * <p>The form only collects input and delegates business rules to
 * TicketManager. This keeps Swing event handling separate from application
 * data operations.</p>
 */
public class TicketForm extends JPanel {

    private static final Color PANEL_BACKGROUND = new Color(255, 255, 255);
    private static final Color TEXT_COLOR = new Color(35, 45, 60);
    private static final Color PRIMARY_COLOR = new Color(38, 105, 170);

    private final TicketManager ticketManager;
    private final TicketFormListener listener;
    private final JTextField customerNameField;
    private final JTextField issueTitleField;
    private final JTextArea descriptionArea;
    private final JComboBox<String> categoryComboBox;
    private final JComboBox<Ticket.Priority> priorityComboBox;
    private final JButton saveButton;
    private final JButton clearButton;
    private Integer editingTicketId;

    /**
     * Receives the saved ticket so the parent panel can refresh its table.
     */
    public interface TicketFormListener {

        void onTicketSaved(Ticket ticket);
    }

    public TicketForm(TicketManager ticketManager,
                      TicketFormListener listener) {
        if (ticketManager == null || listener == null) {
            throw new IllegalArgumentException(
                    "Ticket manager and form listener are required.");
        }

        this.ticketManager = ticketManager;
        this.listener = listener;
        this.editingTicketId = null;

        customerNameField = new JTextField(18);
        issueTitleField = new JTextField(18);
        descriptionArea = new JTextArea(5, 18);
        categoryComboBox = new JComboBox<>();
        priorityComboBox = new JComboBox<>(Ticket.Priority.values());
        saveButton = createButton("Create Ticket", PRIMARY_COLOR, Color.WHITE);
        clearButton = createButton("Clear", new Color(232, 237, 243), TEXT_COLOR);

        buildForm();
        bindActions();
    }

    private void buildForm() {
        setLayout(new BorderLayout(0, 12));
        setBackground(PANEL_BACKGROUND);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 226, 234)),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        setPreferredSize(new Dimension(360, 430));

        JLabel heading = new JLabel("Ticket Details");
        heading.setFont(new Font("SansSerif", Font.BOLD, 18));
        heading.setForeground(TEXT_COLOR);
        add(heading, BorderLayout.NORTH);

        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setBorder(BorderFactory.createLineBorder(
                new Color(200, 208, 218)));

        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setBackground(PANEL_BACKGROUND);
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(5, 0, 5, 0);
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = 1.0;
        constraints.gridx = 0;
        constraints.gridy = 0;

        addField(fieldsPanel, constraints, "Customer Name", customerNameField);
        addField(fieldsPanel, constraints, "Issue Title", issueTitleField);
        addField(fieldsPanel, constraints, "Category", categoryComboBox);
        addField(fieldsPanel, constraints, "Priority", priorityComboBox);

        JLabel descriptionLabel = new JLabel("Description");
        descriptionLabel.setForeground(TEXT_COLOR);
        constraints.gridy++;
        fieldsPanel.add(descriptionLabel, constraints);
        constraints.gridy++;
        constraints.weighty = 1.0;
        constraints.fill = GridBagConstraints.BOTH;
        fieldsPanel.add(new JScrollPane(descriptionArea), constraints);

        add(fieldsPanel, BorderLayout.CENTER);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonsPanel.setBackground(PANEL_BACKGROUND);
        buttonsPanel.add(clearButton);
        buttonsPanel.add(saveButton);
        add(buttonsPanel, BorderLayout.SOUTH);
    }

    private void addField(JPanel panel, GridBagConstraints constraints,
                          String labelText, java.awt.Component field) {
        JLabel label = new JLabel(labelText);
        label.setForeground(TEXT_COLOR);
        constraints.gridy++;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weighty = 0.0;
        panel.add(label, constraints);
        constraints.gridy++;
        panel.add(field, constraints);
    }

    private void bindActions() {
        saveButton.addActionListener(event -> saveTicket());
        clearButton.addActionListener(event -> resetForm());
    }

    private void saveTicket() {
        try {
            String customerName = customerNameField.getText();
            String issueTitle = issueTitleField.getText();
            String description = descriptionArea.getText();
            String category = (String) categoryComboBox.getSelectedItem();
            Ticket.Priority priority = (Ticket.Priority) priorityComboBox
                    .getSelectedItem();

            Ticket savedTicket;
            if (editingTicketId == null) {
                savedTicket = ticketManager.createTicket(
                        customerName, issueTitle, description, category, priority);
                JOptionPane.showMessageDialog(this,
                        "Ticket created successfully.", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                ticketManager.updateTicket(editingTicketId, customerName,
                        issueTitle, description, category, priority);
                savedTicket = ticketManager.findTicketById(editingTicketId);
                JOptionPane.showMessageDialog(this,
                        "Ticket updated successfully.", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
            }

            listener.onTicketSaved(savedTicket);
            resetForm();
        } catch (RuntimeException exception) {
            JOptionPane.showMessageDialog(this, exception.getMessage(),
                    "Unable to save ticket", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Loads a ticket into the form for editing.
     */
    public void loadTicket(Ticket ticket) {
        if (ticket == null) {
            resetForm();
            return;
        }

        editingTicketId = ticket.getId();
        customerNameField.setText(ticket.getCustomerName());
        issueTitleField.setText(ticket.getIssueTitle());
        descriptionArea.setText(ticket.getDescription());
        categoryComboBox.setSelectedItem(ticket.getCategory());
        priorityComboBox.setSelectedItem(ticket.getPriority());
        saveButton.setText("Update Ticket");
        customerNameField.requestFocusInWindow();
    }

    /**
     * Clears the form and returns it to create mode.
     */
    public void resetForm() {
        editingTicketId = null;
        customerNameField.setText("");
        issueTitleField.setText("");
        descriptionArea.setText("");
        if (categoryComboBox.getItemCount() > 0) {
            categoryComboBox.setSelectedIndex(0);
        }
        priorityComboBox.setSelectedItem(Ticket.Priority.MEDIUM);
        saveButton.setText("Create Ticket");
    }

    /**
     * Refreshes category choices after categories are added or removed.
     */
    public void refreshCategories(List<String> categories) {
        String selectedCategory = (String) categoryComboBox.getSelectedItem();
        categoryComboBox.removeAllItems();
        if (categories != null) {
            for (String category : categories) {
                categoryComboBox.addItem(category);
            }
        }
        if (selectedCategory != null) {
            categoryComboBox.setSelectedItem(selectedCategory);
        }
        if (categoryComboBox.getSelectedItem() == null
                && categoryComboBox.getItemCount() > 0) {
            categoryComboBox.setSelectedIndex(0);
        }
    }

    private JButton createButton(String text, Color background,
                                 Color foreground) {
        JButton button = new JButton(text);
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        return button;
    }
}
