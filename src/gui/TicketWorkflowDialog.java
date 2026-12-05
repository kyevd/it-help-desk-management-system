package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import manager.TechnicianManager;
import manager.WorkflowManager;
import model.Technician;
import model.Ticket;

/**
 * Modal workflow controls for one ticket: assignment, status, and resolution
 * notes.
 */
public class TicketWorkflowDialog extends JDialog {

    private static final Color TEXT_COLOR = new Color(35, 45, 60);
    private static final Color PRIMARY_COLOR = new Color(38, 105, 170);

    private final Ticket ticket;
    private final TechnicianManager technicianManager;
    private final WorkflowManager workflowManager;
    private final Runnable changeListener;
    private final JLabel ticketSummaryLabel;
    private final JLabel currentStatusLabel;
    private final JComboBox<TechnicianOption> technicianComboBox;
    private final JComboBox<Ticket.Status> statusComboBox;
    private final JTextArea resolutionNotesArea;

    public TicketWorkflowDialog(Window owner, Ticket ticket,
                                TechnicianManager technicianManager,
                                WorkflowManager workflowManager,
                                Runnable changeListener) {
        super(owner, "Ticket Workflow", Dialog.ModalityType.APPLICATION_MODAL);
        this.ticket = Objects.requireNonNull(ticket, "Ticket is required.");
        this.technicianManager = Objects.requireNonNull(
                technicianManager, "Technician manager is required.");
        this.workflowManager = Objects.requireNonNull(
                workflowManager, "Workflow manager is required.");
        this.changeListener = changeListener;
        this.ticketSummaryLabel = new JLabel();
        this.currentStatusLabel = new JLabel();
        this.technicianComboBox = new JComboBox<>();
        this.statusComboBox = new JComboBox<>(Ticket.Status.values());
        this.resolutionNotesArea = new JTextArea(5, 30);

        buildDialog();
        refreshFields();
    }

    private void buildDialog() {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getRootPane().setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        ticketSummaryLabel.setForeground(TEXT_COLOR);
        currentStatusLabel.setForeground(TEXT_COLOR);
        JPanel headerPanel = new JPanel(new GridBagLayout());
        GridBagConstraints headerConstraints = new GridBagConstraints();
        headerConstraints.gridx = 0;
        headerConstraints.gridy = 0;
        headerConstraints.anchor = GridBagConstraints.WEST;
        headerConstraints.insets = new Insets(2, 2, 5, 2);
        headerPanel.add(ticketSummaryLabel, headerConstraints);
        headerConstraints.gridy++;
        headerPanel.add(currentStatusLabel, headerConstraints);
        add(headerPanel, BorderLayout.NORTH);

        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(5, 3, 5, 3);
        constraints.anchor = GridBagConstraints.WEST;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = 1.0;
        constraints.gridx = 0;
        constraints.gridy = 0;
        fieldsPanel.add(new JLabel("Technician:"), constraints);
        constraints.gridx = 1;
        fieldsPanel.add(technicianComboBox, constraints);
        constraints.gridx = 2;
        JButton assignmentButton = createButton("Apply Assignment",
                PRIMARY_COLOR, Color.WHITE);
        fieldsPanel.add(assignmentButton, constraints);

        constraints.gridx = 0;
        constraints.gridy++;
        fieldsPanel.add(new JLabel("Status:"), constraints);
        constraints.gridx = 1;
        fieldsPanel.add(statusComboBox, constraints);
        constraints.gridx = 2;
        JButton statusButton = createButton("Apply Status",
                new Color(232, 237, 243), TEXT_COLOR);
        fieldsPanel.add(statusButton, constraints);

        constraints.gridx = 0;
        constraints.gridy++;
        constraints.gridwidth = 3;
        fieldsPanel.add(new JLabel("Resolution Notes:"), constraints);
        constraints.gridy++;
        constraints.fill = GridBagConstraints.BOTH;
        constraints.weighty = 1.0;
        fieldsPanel.add(new JScrollPane(resolutionNotesArea), constraints);
        add(fieldsPanel, BorderLayout.CENTER);

        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton saveNotesButton = createButton("Save Notes",
                new Color(232, 237, 243), TEXT_COLOR);
        JButton resolveButton = createButton("Resolve Ticket",
                PRIMARY_COLOR, Color.WHITE);
        JButton closeButton = createButton("Close",
                new Color(232, 237, 243), TEXT_COLOR);
        actionsPanel.add(saveNotesButton);
        actionsPanel.add(resolveButton);
        actionsPanel.add(closeButton);
        add(actionsPanel, BorderLayout.SOUTH);

        assignmentButton.addActionListener(event -> applyAssignment());
        statusButton.addActionListener(event -> applyStatus());
        saveNotesButton.addActionListener(event -> saveResolutionNotes());
        resolveButton.addActionListener(event -> resolveTicket());
        closeButton.addActionListener(event -> dispose());

        setPreferredSize(new Dimension(610, 360));
        pack();
        setSize(610, 360);
    }

    private void refreshFields() {
        ticketSummaryLabel.setText("Ticket #" + ticket.getId() + " - "
                + ticket.getIssueTitle() + " / " + ticket.getCustomerName());
        currentStatusLabel.setText("Current status: " + ticket.getStatus());
        statusComboBox.setSelectedItem(ticket.getStatus());
        resolutionNotesArea.setText(ticket.getResolutionNotes());
        refreshTechnicianOptions();
    }

    private void refreshTechnicianOptions() {
        Integer currentTechnicianId = ticket.getTechnicianId();
        technicianComboBox.removeAllItems();
        technicianComboBox.addItem(new TechnicianOption(null, "Unassigned"));
        for (Technician technician : technicianManager.getActiveTechnicians()) {
            technicianComboBox.addItem(new TechnicianOption(
                    technician.getId(), technician.toString()));
        }

        if (currentTechnicianId != null
                && technicianManager.findTechnicianById(currentTechnicianId) != null
                && !containsTechnician(currentTechnicianId)) {
            Technician currentTechnician = technicianManager
                    .findTechnicianById(currentTechnicianId);
            technicianComboBox.addItem(new TechnicianOption(
                    currentTechnician.getId(),
                    currentTechnician.toString() + " (Inactive)"));
        }
        selectTechnician(currentTechnicianId);
    }

    private boolean containsTechnician(int technicianId) {
        for (int index = 0; index < technicianComboBox.getItemCount(); index++) {
            TechnicianOption option = technicianComboBox.getItemAt(index);
            if (Integer.valueOf(technicianId).equals(option.getTechnicianId())) {
                return true;
            }
        }
        return false;
    }

    private void selectTechnician(Integer technicianId) {
        for (int index = 0; index < technicianComboBox.getItemCount(); index++) {
            TechnicianOption option = technicianComboBox.getItemAt(index);
            if (Objects.equals(technicianId, option.getTechnicianId())) {
                technicianComboBox.setSelectedIndex(index);
                return;
            }
        }
        technicianComboBox.setSelectedIndex(0);
    }

    private void applyAssignment() {
        TechnicianOption selected = (TechnicianOption) technicianComboBox
                .getSelectedItem();
        try {
            if (selected == null || selected.getTechnicianId() == null) {
                workflowManager.unassignTechnician(ticket.getId());
            } else {
                workflowManager.assignTechnician(ticket.getId(),
                        selected.getTechnicianId());
            }
            refreshFields();
            notifyChanged();
        } catch (RuntimeException exception) {
            showError(exception.getMessage());
        }
    }

    private void applyStatus() {
        try {
            workflowManager.updateStatus(ticket.getId(),
                    (Ticket.Status) statusComboBox.getSelectedItem());
            refreshFields();
            notifyChanged();
        } catch (RuntimeException exception) {
            showError(exception.getMessage());
        }
    }

    private void saveResolutionNotes() {
        try {
            workflowManager.recordResolutionNotes(ticket.getId(),
                    resolutionNotesArea.getText());
            refreshFields();
            notifyChanged();
            showInfo("Resolution notes saved.");
        } catch (RuntimeException exception) {
            showError(exception.getMessage());
        }
    }

    private void resolveTicket() {
        try {
            workflowManager.resolveTicket(ticket.getId(),
                    resolutionNotesArea.getText());
            refreshFields();
            notifyChanged();
            showInfo("Ticket resolved successfully.");
        } catch (RuntimeException exception) {
            showError(exception.getMessage());
        }
    }

    private void notifyChanged() {
        if (changeListener != null) {
            changeListener.run();
        }
    }

    private JButton createButton(String text, Color background,
                                 Color foreground) {
        JButton button = new JButton(text);
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        return button;
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Information",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Action failed",
                JOptionPane.ERROR_MESSAGE);
    }

    private static class TechnicianOption {

        private final Integer technicianId;
        private final String label;

        TechnicianOption(Integer technicianId, String label) {
            this.technicianId = technicianId;
            this.label = label;
        }

        Integer getTechnicianId() {
            return technicianId;
        }

        @Override
        public String toString() {
            return label;
        }
    }
}
