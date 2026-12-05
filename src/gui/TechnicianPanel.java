package gui;

import data.AppData;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;
import manager.TechnicianManager;
import model.Technician;
import model.Ticket;

/**
 * Technician registration and management screen.
 */
public class TechnicianPanel extends JPanel {

    private static final Color SCREEN_BACKGROUND = new Color(245, 247, 251);
    private static final Color TEXT_COLOR = new Color(35, 45, 60);
    private static final Color PRIMARY_COLOR = new Color(38, 105, 170);

    private final AppData appData;
    private final TechnicianManager technicianManager;
    private final TechnicianTableModel tableModel;
    private final JTable technicianTable;

    public TechnicianPanel(AppData appData,
                           TechnicianManager technicianManager) {
        if (appData == null || technicianManager == null) {
            throw new IllegalArgumentException(
                    "Technician panel dependencies are required.");
        }

        this.appData = appData;
        this.technicianManager = technicianManager;
        this.tableModel = new TechnicianTableModel();
        this.technicianTable = new JTable(tableModel);

        buildScreen();
        refreshData();
    }

    /**
     * Convenience constructor for early testing or a simple MainFrame.
     */
    public TechnicianPanel(AppData appData) {
        this(appData, new TechnicianManager(appData));
    }

    private void buildScreen() {
        setLayout(new BorderLayout(0, 14));
        setBackground(SCREEN_BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel headingPanel = new JPanel(new BorderLayout(0, 4));
        headingPanel.setOpaque(false);
        JLabel heading = new JLabel("Technicians");
        heading.setFont(new Font("SansSerif", Font.BOLD, 24));
        heading.setForeground(TEXT_COLOR);
        JLabel subtitle = new JLabel(
                "Register technicians and manage their availability.");
        subtitle.setForeground(new Color(95, 108, 124));
        headingPanel.add(heading, BorderLayout.NORTH);
        headingPanel.add(subtitle, BorderLayout.CENTER);
        add(headingPanel, BorderLayout.NORTH);

        technicianTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        technicianTable.setAutoCreateRowSorter(true);
        technicianTable.setRowHeight(28);
        technicianTable.setFillsViewportHeight(true);
        technicianTable.getTableHeader().setReorderingAllowed(false);
        technicianTable.setShowGrid(false);
        technicianTable.setIntercellSpacing(new Dimension(0, 1));
        add(new JScrollPane(technicianTable), BorderLayout.CENTER);

        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actionsPanel.setOpaque(false);
        JButton registerButton = createButton("Register Technician",
                PRIMARY_COLOR, Color.WHITE);
        JButton updateButton = createButton("Update Selected",
                new Color(232, 237, 243), TEXT_COLOR);
        JButton toggleButton = createButton("Toggle Active",
                new Color(232, 237, 243), TEXT_COLOR);
        JButton removeButton = createButton("Remove",
                new Color(255, 235, 232), new Color(170, 65, 55));
        JButton refreshButton = createButton("Refresh",
                new Color(232, 237, 243), TEXT_COLOR);
        actionsPanel.add(registerButton);
        actionsPanel.add(updateButton);
        actionsPanel.add(toggleButton);
        actionsPanel.add(removeButton);
        actionsPanel.add(refreshButton);
        add(actionsPanel, BorderLayout.SOUTH);

        registerButton.addActionListener(event -> showTechnicianForm(null));
        updateButton.addActionListener(event -> updateSelectedTechnician());
        toggleButton.addActionListener(event -> toggleSelectedTechnician());
        removeButton.addActionListener(event -> removeSelectedTechnician());
        refreshButton.addActionListener(event -> refreshData());
    }

    public void refreshData() {
        tableModel.setTechnicians(technicianManager.getAllTechnicians());
    }

    private void updateSelectedTechnician() {
        Technician selectedTechnician = getSelectedTechnician();
        if (selectedTechnician == null) {
            showInfo("Select a technician first.");
            return;
        }
        showTechnicianForm(selectedTechnician);
    }

    private void toggleSelectedTechnician() {
        Technician selectedTechnician = getSelectedTechnician();
        if (selectedTechnician == null) {
            showInfo("Select a technician first.");
            return;
        }
        try {
            technicianManager.setTechnicianActive(
                    selectedTechnician.getId(), !selectedTechnician.isActive());
            refreshData();
        } catch (RuntimeException exception) {
            showError(exception.getMessage());
        }
    }

    private void removeSelectedTechnician() {
        Technician selectedTechnician = getSelectedTechnician();
        if (selectedTechnician == null) {
            showInfo("Select a technician first.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Remove technician " + selectedTechnician.getFullName() + "?",
                "Confirm removal", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            technicianManager.removeTechnician(selectedTechnician.getId());
            refreshData();
        } catch (RuntimeException exception) {
            showError(exception.getMessage());
        }
    }

    private void showTechnicianForm(Technician technician) {
        boolean editing = technician != null;
        JTextField nameField = new JTextField(editing
                ? technician.getFullName() : "", 22);
        JTextField emailField = new JTextField(editing
                ? technician.getEmail() : "", 22);
        JTextField specializationField = new JTextField(editing
                ? technician.getSpecialization() : "", 22);

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 8, 8));
        formPanel.add(new JLabel("Full name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);
        formPanel.add(new JLabel("Specialization:"));
        formPanel.add(specializationField);

        int result = JOptionPane.showConfirmDialog(this, formPanel,
                editing ? "Update Technician" : "Register Technician",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            if (editing) {
                technicianManager.updateTechnician(technician.getId(),
                        nameField.getText(), emailField.getText(),
                        specializationField.getText());
            } else {
                technicianManager.registerTechnician(nameField.getText(),
                        emailField.getText(), specializationField.getText());
            }
            refreshData();
        } catch (RuntimeException exception) {
            showError(exception.getMessage());
        }
    }

    private Technician getSelectedTechnician() {
        int selectedViewRow = technicianTable.getSelectedRow();
        if (selectedViewRow < 0) {
            return null;
        }
        int modelRow = technicianTable.convertRowIndexToModel(selectedViewRow);
        return tableModel.getTechnicianAt(modelRow);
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

    private class TechnicianTableModel extends AbstractTableModel {

        private final String[] columnNames = {
            "ID", "Name", "Email", "Specialization", "Status",
            "Assigned Tickets"
        };
        private List<Technician> technicians = new ArrayList<>();

        void setTechnicians(List<Technician> technicians) {
            this.technicians = new ArrayList<>(technicians);
            fireTableDataChanged();
        }

        Technician getTechnicianAt(int row) {
            return technicians.get(row);
        }

        @Override
        public int getRowCount() {
            return technicians.size();
        }

        @Override
        public int getColumnCount() {
            return columnNames.length;
        }

        @Override
        public String getColumnName(int column) {
            return columnNames[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            Technician technician = technicians.get(rowIndex);
            switch (columnIndex) {
                case 0:
                    return technician.getId();
                case 1:
                    return technician.getFullName();
                case 2:
                    return technician.getEmail();
                case 3:
                    return technician.getSpecialization();
                case 4:
                    return technician.isActive() ? "Active" : "Inactive";
                case 5:
                    return getAssignedTicketCount(technician.getId());
                default:
                    return "";
            }
        }

        private int getAssignedTicketCount(int technicianId) {
            int count = 0;
            for (Ticket ticket : appData.getTickets()) {
                if (Integer.valueOf(technicianId).equals(ticket.getTechnicianId())) {
                    count++;
                }
            }
            return count;
        }
    }
}
