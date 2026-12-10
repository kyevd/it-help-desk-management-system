package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableColumn;
import manager.TechnicianManager;
import manager.TicketManager;
import model.Technician;
import model.Ticket;

/**
 * Reports screen.
 *
 * <p>Generates a report for all tickets or for one status (Open, Assigned,
 * In Progress, Pending, Resolved, or Cancelled), shows it in a table with a
 * summary line, and exports it to a CSV file that opens in Excel.</p>
 */
public class ReportManager extends JPanel {

    private static final Color SCREEN_BACKGROUND = new Color(245, 247, 251);
    private static final Color TEXT_COLOR = new Color(35, 45, 60);
    private static final Color PRIMARY_COLOR = new Color(38, 105, 170);
    private static final DateTimeFormatter DATE_FORMAT
            = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final String[] COLUMN_NAMES = {
        "ID", "Customer", "Issue", "Category", "Priority", "Status",
        "Technician", "Created", "Resolution Notes"
    };
    private static final int[] COLUMN_WIDTHS = {
        50, 140, 220, 90, 80, 100, 140, 130, 300
    };

    private final TicketManager ticketManager;
    private final TechnicianManager technicianManager;
    private final JComboBox<ReportOption> reportTypeBox;
    private final JLabel summaryLabel;
    private final ReportTableModel tableModel;
    private final JTable reportTable;

    public ReportManager(TicketManager ticketManager,
                         TechnicianManager technicianManager) {
        if (ticketManager == null || technicianManager == null) {
            throw new IllegalArgumentException(
                    "Report dependencies are required.");
        }

        this.ticketManager = ticketManager;
        this.technicianManager = technicianManager;
        this.reportTypeBox = new JComboBox<>(buildReportOptions());
        this.summaryLabel = new JLabel(" ");
        this.tableModel = new ReportTableModel();
        this.reportTable = new JTable(tableModel);

        buildScreen();
        refreshData();
    }

    private static ReportOption[] buildReportOptions() {
        List<ReportOption> options = new ArrayList<>();
        options.add(new ReportOption("All Tickets", null));
        for (Ticket.Status status : Ticket.Status.values()) {
            options.add(new ReportOption(status + " Tickets", status));
        }
        return options.toArray(new ReportOption[0]);
    }

    private void buildScreen() {
        setLayout(new BorderLayout(0, 14));
        setBackground(SCREEN_BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel headingPanel = new JPanel(new BorderLayout(0, 4));
        headingPanel.setOpaque(false);
        JLabel heading = new JLabel("Reports");
        heading.setFont(new Font("SansSerif", Font.BOLD, 24));
        heading.setForeground(TEXT_COLOR);
        JLabel subtitle = new JLabel(
                "Generate Open, Pending, In Progress, and Resolved ticket reports.");
        subtitle.setForeground(new Color(95, 108, 124));
        headingPanel.add(heading, BorderLayout.NORTH);
        headingPanel.add(subtitle, BorderLayout.CENTER);

        JPanel controlsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        controlsPanel.setOpaque(false);
        JLabel reportLabel = new JLabel("Report:");
        reportLabel.setForeground(TEXT_COLOR);
        JButton generateButton = createButton("Generate Report",
                PRIMARY_COLOR, Color.WHITE);
        JButton exportButton = createButton("Export to CSV",
                new Color(232, 237, 243), TEXT_COLOR);
        controlsPanel.add(reportLabel);
        controlsPanel.add(reportTypeBox);
        controlsPanel.add(generateButton);
        controlsPanel.add(exportButton);

        JPanel topPanel = new JPanel(new BorderLayout(0, 12));
        topPanel.setOpaque(false);
        topPanel.add(headingPanel, BorderLayout.NORTH);
        topPanel.add(controlsPanel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        reportTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        reportTable.setAutoCreateRowSorter(true);
        reportTable.setRowHeight(28);
        reportTable.setFillsViewportHeight(true);
        reportTable.getTableHeader().setReorderingAllowed(false);
        reportTable.setShowGrid(false);
        reportTable.setIntercellSpacing(new Dimension(0, 1));
        for (int index = 0; index < COLUMN_WIDTHS.length; index++) {
            TableColumn column = reportTable.getColumnModel().getColumn(index);
            column.setPreferredWidth(COLUMN_WIDTHS[index]);
        }
        add(new JScrollPane(reportTable), BorderLayout.CENTER);

        summaryLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        summaryLabel.setForeground(TEXT_COLOR);
        add(summaryLabel, BorderLayout.SOUTH);

        reportTypeBox.addActionListener(event -> refreshData());
        generateButton.addActionListener(event -> refreshData());
        exportButton.addActionListener(event -> exportSelectedReport());
    }

    /**
     * Returns the tickets for one report, sorted by ticket ID.
     *
     * @param status the status to report on, or null for all tickets
     */
    public List<Ticket> generateReport(Ticket.Status status) {
        List<Ticket> report = new ArrayList<>();
        for (Ticket ticket : ticketManager.getAllTickets()) {
            if (status == null || ticket.getStatus() == status) {
                report.add(ticket);
            }
        }
        report.sort(Comparator.comparingInt(Ticket::getId));
        return report;
    }

    /**
     * Builds the summary line, for example
     * "Open Tickets: 3 of 12 tickets (25%) - generated 2026-12-07 00:30".
     */
    public String buildSummary(String reportName, int reportCount,
                               int totalCount) {
        int percent = totalCount == 0 ? 0
                : (int) Math.round(reportCount * 100.0 / totalCount);
        return reportName + ": " + reportCount + " of " + totalCount
                + " tickets (" + percent + "%) - generated "
                + LocalDateTime.now().format(DATE_FORMAT);
    }

    /**
     * Regenerates the report for the selected type. MainFrame calls this
     * whenever the screen is shown.
     */
    public void refreshData() {
        ReportOption option = (ReportOption) reportTypeBox.getSelectedItem();
        if (option == null) {
            return;
        }
        List<Ticket> report = generateReport(option.getStatus());
        tableModel.setTickets(report);
        summaryLabel.setText(buildSummary(option.toString(), report.size(),
                ticketManager.getAllTickets().size()));
    }

    private void exportSelectedReport() {
        ReportOption option = (ReportOption) reportTypeBox.getSelectedItem();
        if (option == null) {
            return;
        }
        List<Ticket> report = generateReport(option.getStatus());

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export report");
        chooser.setFileFilter(new FileNameExtensionFilter(
                "CSV files (*.csv)", "csv"));
        chooser.setSelectedFile(new File(option.toString().toLowerCase()
                .replace(' ', '-') + "-report.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getPath() + ".csv");
        }
        if (file.exists()) {
            int choice = JOptionPane.showConfirmDialog(this,
                    file.getName() + " already exists. Replace it?",
                    "Confirm overwrite", JOptionPane.YES_NO_OPTION);
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try {
            exportToCsv(file, report);
            JOptionPane.showMessageDialog(this,
                    "Report exported to:\n" + file.getAbsolutePath(),
                    "Export complete", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException exception) {
            JOptionPane.showMessageDialog(this,
                    "Could not export the report: " + exception.getMessage(),
                    "Export failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Writes the given tickets to a UTF-8 CSV file with a header row.
     */
    public void exportToCsv(File file, List<Ticket> tickets)
            throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(
                file.toPath(), StandardCharsets.UTF_8)) {
            writer.write('﻿'); // lets Excel detect UTF-8
            writeCsvRow(writer, COLUMN_NAMES);
            for (Ticket ticket : tickets) {
                String[] row = new String[COLUMN_NAMES.length];
                for (int column = 0; column < row.length; column++) {
                    row[column] = String.valueOf(cellValue(ticket, column));
                }
                writeCsvRow(writer, row);
            }
        }
    }

    private void writeCsvRow(BufferedWriter writer, String[] cells)
            throws IOException {
        for (int index = 0; index < cells.length; index++) {
            if (index > 0) {
                writer.write(',');
            }
            writer.write(csvCell(cells[index]));
        }
        writer.write("\r\n");
    }

    /**
     * Quotes a CSV cell. Text starting with = + - or @ gets a leading
     * apostrophe so Excel does not run it as a formula.
     */
    private String csvCell(String value) {
        String safe = value == null ? "" : value;
        if (!safe.isEmpty() && "=+-@".indexOf(safe.charAt(0)) >= 0) {
            safe = "'" + safe;
        }
        return "\"" + safe.replace("\"", "\"\"") + "\"";
    }

    private Object cellValue(Ticket ticket, int column) {
        switch (column) {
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
                return technicianLabel(ticket);
            case 7:
                return ticket.getCreatedAt().format(DATE_FORMAT);
            case 8:
                return ticket.getResolutionNotes();
            default:
                return "";
        }
    }

    private String technicianLabel(Ticket ticket) {
        if (!ticket.isAssigned()) {
            return "Unassigned";
        }
        Technician technician = technicianManager.findTechnicianById(
                ticket.getTechnicianId());
        return technician == null ? "Unknown" : technician.getFullName();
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

    private static class ReportOption {

        private final String label;
        private final Ticket.Status status;

        ReportOption(String label, Ticket.Status status) {
            this.label = label;
            this.status = status;
        }

        Ticket.Status getStatus() {
            return status;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private class ReportTableModel extends AbstractTableModel {

        private List<Ticket> tickets = new ArrayList<>();

        void setTickets(List<Ticket> tickets) {
            this.tickets = new ArrayList<>(tickets);
            fireTableDataChanged();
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
            return cellValue(tickets.get(rowIndex), columnIndex);
        }
    }
}
