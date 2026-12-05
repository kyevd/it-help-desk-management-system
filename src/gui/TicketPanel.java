package gui;

import data.AppData;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import manager.TechnicianManager;
import manager.TicketManager;
import manager.WorkflowManager;
import model.Technician;
import model.Ticket;

/**
 * Ticket management screen containing the ticket form, table, search, and
 * filters.
 */
public class TicketPanel extends JPanel {

    private static final String ALL_CATEGORIES = "All Categories";
    private static final String ALL_PRIORITIES = "All Priorities";
    private static final String ALL_STATUSES = "All Statuses";
    private static final int UNASSIGNED_ID = -1;
    private static final Color SCREEN_BACKGROUND = new Color(245, 247, 251);
    private static final Color TEXT_COLOR = new Color(35, 45, 60);
    private static final Color PRIMARY_COLOR = new Color(38, 105, 170);

    private final AppData appData;
    private final TicketManager ticketManager;
    private final TechnicianManager technicianManager;
    private final WorkflowManager workflowManager;
    private final TicketTableModel tableModel;
    private final JTable ticketTable;
    private final JTextField searchField;
    private final JComboBox<String> categoryFilter;
    private final JComboBox<Object> priorityFilter;
    private final JComboBox<Object> statusFilter;
    private final JComboBox<TechnicianFilterOption> technicianFilter;
    private final TicketForm ticketForm;

    public TicketPanel(AppData appData, TicketManager ticketManager,
                       TechnicianManager technicianManager,
                       WorkflowManager workflowManager) {
        if (appData == null || ticketManager == null
                || technicianManager == null || workflowManager == null) {
            throw new IllegalArgumentException("Ticket panel dependencies are required.");
        }

        this.appData = appData;
        this.ticketManager = ticketManager;
        this.technicianManager = technicianManager;
        this.workflowManager = workflowManager;
        this.searchField = new JTextField(20);
        this.categoryFilter = new JComboBox<>();
        this.priorityFilter = new JComboBox<>();
        this.statusFilter = new JComboBox<>();
        this.technicianFilter = new JComboBox<>();
        this.tableModel = new TicketTableModel(technicianManager);
        this.ticketTable = new JTable(tableModel);
        this.ticketForm = new TicketForm(ticketManager,
                savedTicket -> refreshTable(savedTicket.getId()));

        buildScreen();
        bindActions();
        refreshData();
    }

    /**
     * Convenience constructor for early testing or a simple MainFrame.
     */
    public TicketPanel(AppData appData) {
        this(appData, new TicketManager(appData),
                new TechnicianManager(appData), new WorkflowManager(appData));
    }

    private void buildScreen() {
        setLayout(new BorderLayout(0, 14));
        setBackground(SCREEN_BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel headingPanel = new JPanel(new BorderLayout(0, 4));
        headingPanel.setOpaque(false);
        JLabel heading = new JLabel("Manage Tickets");
        heading.setFont(new Font("SansSerif", Font.BOLD, 24));
        heading.setForeground(TEXT_COLOR);
        JLabel subtitle = new JLabel(
                "Create, search, update, and manage support tickets.");
        subtitle.setForeground(new Color(95, 108, 124));
        headingPanel.add(heading, BorderLayout.NORTH);
        headingPanel.add(subtitle, BorderLayout.CENTER);
        add(headingPanel, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel(new BorderLayout(12, 12));
        contentPanel.setOpaque(false);
        contentPanel.add(buildTablePanel(), BorderLayout.CENTER);
        contentPanel.add(ticketForm, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
    }

    private JPanel buildTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout(0, 10));
        tablePanel.setOpaque(false);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterPanel.setOpaque(false);
        filterPanel.add(new JLabel("Search:"));
        filterPanel.add(searchField);
        filterPanel.add(new JLabel("Category:"));
        filterPanel.add(categoryFilter);
        filterPanel.add(new JLabel("Priority:"));
        filterPanel.add(priorityFilter);
        filterPanel.add(new JLabel("Status:"));
        filterPanel.add(statusFilter);
        filterPanel.add(new JLabel("Technician:"));
        filterPanel.add(technicianFilter);
        tablePanel.add(filterPanel, BorderLayout.NORTH);

        ticketTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ticketTable.setAutoCreateRowSorter(true);
        ticketTable.setRowHeight(28);
        ticketTable.setFillsViewportHeight(true);
        ticketTable.getTableHeader().setReorderingAllowed(false);
        ticketTable.setShowGrid(false);
        ticketTable.setIntercellSpacing(new Dimension(0, 1));
        tablePanel.add(new JScrollPane(ticketTable), BorderLayout.CENTER);

        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actionsPanel.setOpaque(false);
        actionsPanel.add(createButton("New Ticket", PRIMARY_COLOR, Color.WHITE));
        actionsPanel.add(createButton("Update Selected", new Color(232, 237, 243),
                TEXT_COLOR));
        actionsPanel.add(createButton("Delete", new Color(232, 237, 243),
                TEXT_COLOR));
        actionsPanel.add(createButton("Cancel Ticket", new Color(255, 235, 232),
                new Color(170, 65, 55)));
        actionsPanel.add(createButton("Workflow", PRIMARY_COLOR, Color.WHITE));
        actionsPanel.add(createButton("Manage Categories", new Color(232, 237, 243),
                TEXT_COLOR));
        actionsPanel.add(createButton("Refresh", new Color(232, 237, 243),
                TEXT_COLOR));
        tablePanel.add(actionsPanel, BorderLayout.SOUTH);

        // The action buttons are installed by position after creation so the
        // panel stays compact without extra fields for one-use controls.
        JButton newButton = (JButton) actionsPanel.getComponent(0);
        JButton updateButton = (JButton) actionsPanel.getComponent(1);
        JButton deleteButton = (JButton) actionsPanel.getComponent(2);
        JButton cancelButton = (JButton) actionsPanel.getComponent(3);
        JButton workflowButton = (JButton) actionsPanel.getComponent(4);
        JButton categoriesButton = (JButton) actionsPanel.getComponent(5);
        JButton refreshButton = (JButton) actionsPanel.getComponent(6);
        newButton.addActionListener(event -> ticketForm.resetForm());
        updateButton.addActionListener(event -> loadSelectedTicket());
        deleteButton.addActionListener(event -> deleteSelectedTicket());
        cancelButton.addActionListener(event -> cancelSelectedTicket());
        workflowButton.addActionListener(event -> openWorkflowDialog());
        categoriesButton.addActionListener(event -> showCategoryDialog());
        refreshButton.addActionListener(event -> refreshData());

        return tablePanel;
    }

    private void bindActions() {
        DocumentListener searchListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                refreshTable(null);
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                refreshTable(null);
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                refreshTable(null);
            }
        };
        searchField.getDocument().addDocumentListener(searchListener);

        categoryFilter.addActionListener(event -> refreshTable(null));
        priorityFilter.addActionListener(event -> refreshTable(null));
        statusFilter.addActionListener(event -> refreshTable(null));
        technicianFilter.addActionListener(event -> refreshTable(null));

        ticketTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2) {
                    loadSelectedTicket();
                }
            }
        });
    }

    /**
     * Refreshes form choices, technician filter options, and visible rows.
     * MainFrame can call this after another screen changes technicians.
     */
    public void refreshData() {
        ticketForm.refreshCategories(ticketManager.getCategories());
        refreshFilterOptions();
        refreshTechnicianFilter();
        refreshTable(null);
    }

    private void refreshFilterOptions() {
        String selectedCategory = (String) categoryFilter.getSelectedItem();
        Object selectedPriority = priorityFilter.getSelectedItem();
        Object selectedStatus = statusFilter.getSelectedItem();

        categoryFilter.removeAllItems();
        categoryFilter.addItem(ALL_CATEGORIES);
        for (String category : ticketManager.getCategories()) {
            categoryFilter.addItem(category);
        }
        if (selectedCategory != null) {
            categoryFilter.setSelectedItem(selectedCategory);
        }
        if (categoryFilter.getSelectedItem() == null) {
            categoryFilter.setSelectedItem(ALL_CATEGORIES);
        }

        priorityFilter.removeAllItems();
        priorityFilter.addItem(ALL_PRIORITIES);
        for (Ticket.Priority priority : Ticket.Priority.values()) {
            priorityFilter.addItem(priority);
        }
        if (selectedPriority instanceof Ticket.Priority) {
            priorityFilter.setSelectedItem(selectedPriority);
        } else {
            priorityFilter.setSelectedItem(ALL_PRIORITIES);
        }

        statusFilter.removeAllItems();
        statusFilter.addItem(ALL_STATUSES);
        for (Ticket.Status status : Ticket.Status.values()) {
            statusFilter.addItem(status);
        }
        if (selectedStatus instanceof Ticket.Status) {
            statusFilter.setSelectedItem(selectedStatus);
        } else {
            statusFilter.setSelectedItem(ALL_STATUSES);
        }
    }

    private void refreshTechnicianFilter() {
        Integer selectedId = selectedTechnicianId();
        DefaultComboBoxModel<TechnicianFilterOption> model
                = new DefaultComboBoxModel<>();
        model.addElement(new TechnicianFilterOption(null, "All Technicians"));
        model.addElement(new TechnicianFilterOption(UNASSIGNED_ID, "Unassigned"));
        for (Technician technician : technicianManager.getAllTechnicians()) {
            model.addElement(new TechnicianFilterOption(
                    technician.getId(), technician.toString()));
        }
        technicianFilter.setModel(model);
        if (selectedId != null) {
            for (int index = 0; index < technicianFilter.getItemCount(); index++) {
                TechnicianFilterOption option = technicianFilter.getItemAt(index);
                if (selectedId.equals(option.getTechnicianId())) {
                    technicianFilter.setSelectedIndex(index);
                    return;
                }
            }
        }
        technicianFilter.setSelectedIndex(0);
    }

    private Integer selectedTechnicianId() {
        TechnicianFilterOption selected
                = (TechnicianFilterOption) technicianFilter.getSelectedItem();
        return selected == null ? null : selected.getTechnicianId();
    }

    private void refreshTable(Integer selectedTicketId) {
        List<Ticket> filteredTickets = getFilteredTickets();
        tableModel.setTickets(filteredTickets);
        if (selectedTicketId != null) {
            for (int row = 0; row < tableModel.getRowCount(); row++) {
                if (tableModel.getTicketAt(row).getId() == selectedTicketId) {
                    int viewRow = ticketTable.convertRowIndexToView(row);
                    ticketTable.setRowSelectionInterval(viewRow, viewRow);
                    break;
                }
            }
        }
    }

    private List<Ticket> getFilteredTickets() {
        List<Ticket> filteredTickets = new ArrayList<>();
        String selectedCategory = (String) categoryFilter.getSelectedItem();
        Object selectedPriority = priorityFilter.getSelectedItem();
        Object selectedStatus = statusFilter.getSelectedItem();
        TechnicianFilterOption selectedTechnician
                = (TechnicianFilterOption) technicianFilter.getSelectedItem();

        for (Ticket ticket : ticketManager.searchTickets(searchField.getText())) {
            if (!ALL_CATEGORIES.equals(selectedCategory)
                    && !ticket.getCategory().equals(selectedCategory)) {
                continue;
            }
            if (selectedPriority instanceof Ticket.Priority
                    && ticket.getPriority() != selectedPriority) {
                continue;
            }
            if (selectedStatus instanceof Ticket.Status
                    && ticket.getStatus() != selectedStatus) {
                continue;
            }
            if (selectedTechnician != null
                    && selectedTechnician.getTechnicianId() != null) {
                Integer ticketTechnicianId = ticket.getTechnicianId();
                if (selectedTechnician.getTechnicianId() == UNASSIGNED_ID) {
                    if (ticketTechnicianId != null) {
                        continue;
                    }
                } else if (!selectedTechnician.getTechnicianId()
                        .equals(ticketTechnicianId)) {
                    continue;
                }
            }
            filteredTickets.add(ticket);
        }
        return filteredTickets;
    }

    private Ticket getSelectedTicket() {
        int selectedViewRow = ticketTable.getSelectedRow();
        if (selectedViewRow < 0) {
            return null;
        }
        int modelRow = ticketTable.convertRowIndexToModel(selectedViewRow);
        return tableModel.getTicketAt(modelRow);
    }

    private void loadSelectedTicket() {
        Ticket selectedTicket = getSelectedTicket();
        if (selectedTicket == null) {
            showInfo("Select a ticket first.");
            return;
        }
        ticketForm.loadTicket(selectedTicket);
    }

    private void deleteSelectedTicket() {
        Ticket selectedTicket = getSelectedTicket();
        if (selectedTicket == null) {
            showInfo("Select a ticket first.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete ticket #" + selectedTicket.getId()
                        + "? Only an unassigned Open ticket can be deleted.",
                "Confirm deletion", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            ticketManager.deleteTicket(selectedTicket.getId());
            ticketForm.resetForm();
            refreshTable(null);
        } catch (RuntimeException exception) {
            showError(exception.getMessage());
        }
    }

    private void cancelSelectedTicket() {
        Ticket selectedTicket = getSelectedTicket();
        if (selectedTicket == null) {
            showInfo("Select a ticket first.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Cancel ticket #" + selectedTicket.getId() + "?",
                "Confirm cancellation", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            workflowManager.cancelTicket(selectedTicket.getId());
            ticketForm.resetForm();
            refreshTable(selectedTicket.getId());
        } catch (RuntimeException exception) {
            showError(exception.getMessage());
        }
    }

    private void openWorkflowDialog() {
        Ticket selectedTicket = getSelectedTicket();
        if (selectedTicket == null) {
            showInfo("Select a ticket first.");
            return;
        }
        Window owner = SwingUtilities.getWindowAncestor(this);
        TicketWorkflowDialog dialog = new TicketWorkflowDialog(owner,
                selectedTicket, technicianManager, workflowManager,
                () -> refreshTable(selectedTicket.getId()));
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
        refreshData();
    }

    private void showCategoryDialog() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        final JDialog dialog = new JDialog(owner, "Manage Categories",
                Dialog.ModalityType.APPLICATION_MODAL);
        DefaultListModel<String> listModel = new DefaultListModel<>();
        for (String category : ticketManager.getCategories()) {
            listModel.addElement(category);
        }
        JList<String> categoryList = new JList<>(listModel);
        categoryList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JButton addButton = createButton("Add", PRIMARY_COLOR, Color.WHITE);
        JButton removeButton = createButton("Remove", new Color(255, 235, 232),
                new Color(170, 65, 55));
        JButton closeButton = createButton("Close", new Color(232, 237, 243),
                TEXT_COLOR);
        addButton.addActionListener(event -> {
            String category = JOptionPane.showInputDialog(dialog,
                    "Enter a new category:", "Add Category",
                    JOptionPane.PLAIN_MESSAGE);
            if (category == null) {
                return;
            }
            try {
                ticketManager.addCategory(category);
                listModel.addElement(category.trim());
                ticketForm.refreshCategories(ticketManager.getCategories());
                refreshTable(null);
            } catch (RuntimeException exception) {
                showError(exception.getMessage());
            }
        });
        removeButton.addActionListener(event -> {
            String selectedCategory = categoryList.getSelectedValue();
            if (selectedCategory == null) {
                showInfo("Select a category first.");
                return;
            }
            try {
                ticketManager.removeCategory(selectedCategory);
                listModel.removeElement(selectedCategory);
                ticketForm.refreshCategories(ticketManager.getCategories());
            } catch (RuntimeException exception) {
                showError(exception.getMessage());
            }
        });
        closeButton.addActionListener(event -> dialog.dispose());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(addButton);
        buttonPanel.add(removeButton);
        buttonPanel.add(closeButton);
        JPanel dialogPanel = new JPanel(new BorderLayout(8, 8));
        dialogPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        dialogPanel.add(new JScrollPane(categoryList), BorderLayout.CENTER);
        dialogPanel.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setContentPane(dialogPanel);
        dialog.setSize(360, 280);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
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

    private static class TechnicianFilterOption {

        private final Integer technicianId;
        private final String label;

        TechnicianFilterOption(Integer technicianId, String label) {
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

    private static class TicketTableModel extends AbstractTableModel {

        private static final String[] COLUMN_NAMES = {
            "ID", "Customer", "Issue", "Category", "Priority",
            "Status", "Technician"
        };

        private final TechnicianManager technicianManager;
        private List<Ticket> tickets;

        TicketTableModel(TechnicianManager technicianManager) {
            this.technicianManager = technicianManager;
            this.tickets = new ArrayList<>();
        }

        void setTickets(List<Ticket> tickets) {
            this.tickets = new ArrayList<>(tickets);
            fireTableDataChanged();
        }

        Ticket getTicketAt(int row) {
            return tickets.get(row);
        }

        @Override
        public int getRowCount() {
            return tickets.size();
        }

        @Override
        public int getColumnCount() {
            return COLUMN_NAMES.length;
        }

        @Override
        public String getColumnName(int column) {
            return COLUMN_NAMES[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            Ticket ticket = tickets.get(rowIndex);
            switch (columnIndex) {
                case 0:
                    return ticket.getId();
                case 1:
                    return ticket.getCustomerName();
                case 2:
                    return ticket.getIssueTitle();
                case 3:
                    return ticket.getCategory();
                case 4:
                    return ticket.getPriority();
                case 5:
                    return ticket.getStatus();
                case 6:
                    return getTechnicianLabel(ticket);
                default:
                    return "";
            }
        }

        private String getTechnicianLabel(Ticket ticket) {
            if (!ticket.isAssigned()) {
                return "Unassigned";
            }
            Technician technician = technicianManager.findTechnicianById(
                    ticket.getTechnicianId());
            return technician == null ? "Unknown" : technician.getFullName();
        }
    }
}
