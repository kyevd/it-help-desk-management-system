package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import manager.TechnicianManager;
import manager.TicketManager;
import model.Technician;
import model.Ticket;

/**
 * Main dashboard screen: ticket statistics, status and priority charts,
 * technician workload, and the most recent tickets.
 *
 * <p>The dashboard only reads data. MainFrame calls {@link #refreshData()}
 * every time the screen is shown so the numbers always match the other
 * screens.</p>
 */
public class Dashboard extends JPanel {

    private static final Color SCREEN_BACKGROUND = new Color(245, 247, 251);
    private static final Color CARD_BACKGROUND = Color.WHITE;
    private static final Color CARD_BORDER = new Color(220, 226, 234);
    private static final Color TEXT_COLOR = new Color(35, 45, 60);
    private static final Color MUTED_COLOR = new Color(95, 108, 124);
    private static final Color PRIMARY_COLOR = new Color(38, 105, 170);
    private static final int RECENT_TICKET_LIMIT = 8;
    private static final DateTimeFormatter RECENT_FORMAT
            = DateTimeFormatter.ofPattern("MMM d, HH:mm");

    private final TicketManager ticketManager;
    private final TechnicianManager technicianManager;
    private final JLabel totalValue = new JLabel("0");
    private final JLabel rateValue = new JLabel("0%");
    private final Map<Ticket.Status, JLabel> statusValues
            = new EnumMap<>(Ticket.Status.class);
    private final BarChart statusChart = new BarChart("Tickets by Status");
    private final BarChart priorityChart = new BarChart("Tickets by Priority");
    private final DefaultTableModel workloadModel = createTableModel(
            "Technician", "Active", "Resolved", "Total");
    private final DefaultTableModel recentModel = createTableModel(
            "ID", "Issue", "Priority", "Status", "Created");

    public Dashboard(TicketManager ticketManager,
                     TechnicianManager technicianManager) {
        if (ticketManager == null || technicianManager == null) {
            throw new IllegalArgumentException(
                    "Dashboard dependencies are required.");
        }

        this.ticketManager = ticketManager;
        this.technicianManager = technicianManager;
        for (Ticket.Status status : Ticket.Status.values()) {
            statusValues.put(status, new JLabel("0"));
        }

        buildScreen();
        refreshData();
    }

    private void buildScreen() {
        setLayout(new BorderLayout(0, 14));
        setBackground(SCREEN_BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        add(buildHeading(), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setOpaque(false);
        content.add(buildSummaryCards(), BorderLayout.NORTH);
        content.add(buildDetailPanels(), BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    private JPanel buildHeading() {
        JPanel headingPanel = new JPanel(new BorderLayout(0, 4));
        headingPanel.setOpaque(false);
        JLabel heading = new JLabel("Dashboard");
        heading.setFont(new Font("SansSerif", Font.BOLD, 24));
        heading.setForeground(TEXT_COLOR);
        JLabel subtitle = new JLabel(
                "Overview of support ticket activity and technician workload.");
        subtitle.setForeground(MUTED_COLOR);
        headingPanel.add(heading, BorderLayout.NORTH);
        headingPanel.add(subtitle, BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.setBackground(new Color(232, 237, 243));
        refreshButton.setForeground(TEXT_COLOR);
        refreshButton.setFocusPainted(false);
        refreshButton.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        refreshButton.addActionListener(event -> refreshData());
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(refreshButton);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(headingPanel, BorderLayout.CENTER);
        top.add(buttonPanel, BorderLayout.EAST);
        return top;
    }

    private JPanel buildSummaryCards() {
        JPanel cards = new JPanel(new GridLayout(2, 4, 12, 12));
        cards.setOpaque(false);
        cards.setPreferredSize(new Dimension(0, 164));
        cards.add(createCard("Total Tickets", totalValue, PRIMARY_COLOR));
        for (Ticket.Status status : Ticket.Status.values()) {
            cards.add(createCard(status.toString(), statusValues.get(status),
                    statusColor(status)));
        }
        cards.add(createCard("Resolution Rate", rateValue,
                statusColor(Ticket.Status.RESOLVED)));
        return cards;
    }

    private JPanel createCard(String name, JLabel value, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 2));
        card.setBackground(CARD_BACKGROUND);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 5, 0, 0, accent),
                        BorderFactory.createEmptyBorder(8, 12, 8, 12))));

        JLabel nameLabel = new JLabel(name);
        nameLabel.setForeground(MUTED_COLOR);
        value.setFont(new Font("SansSerif", Font.BOLD, 30));
        value.setForeground(accent);
        card.add(nameLabel, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildDetailPanels() {
        JPanel panels = new JPanel(new GridLayout(1, 2, 12, 0));
        panels.setOpaque(false);

        JPanel left = new JPanel(new GridLayout(2, 1, 0, 12));
        left.setOpaque(false);
        left.add(statusChart);
        left.add(priorityChart);

        JPanel right = new JPanel(new GridLayout(2, 1, 0, 12));
        right.setOpaque(false);
        right.add(createTablePanel("Technician Workload", workloadModel,
                200, 70, 70, 70));
        right.add(createTablePanel("Recent Tickets", recentModel,
                40, 230, 70, 80, 110));

        panels.add(left);
        panels.add(right);
        return panels;
    }

    private JPanel createTablePanel(String title, DefaultTableModel model,
                                    int... columnWidths) {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(CARD_BACKGROUND);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        titleLabel.setForeground(TEXT_COLOR);
        panel.add(titleLabel, BorderLayout.NORTH);

        JTable table = new JTable(model);
        table.setRowHeight(24);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.getTableHeader().setReorderingAllowed(false);
        for (int index = 0; index < columnWidths.length
                && index < table.getColumnCount(); index++) {
            table.getColumnModel().getColumn(index)
                    .setPreferredWidth(columnWidths[index]);
        }
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(CARD_BORDER));
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Recalculates every statistic from the current ticket and technician
     * data.
     */
    public void refreshData() {
        List<Ticket> tickets = new ArrayList<>(ticketManager.getAllTickets());

        Map<Ticket.Status, Integer> statusCounts
                = new EnumMap<>(Ticket.Status.class);
        for (Ticket.Status status : Ticket.Status.values()) {
            statusCounts.put(status, 0);
        }
        Map<Ticket.Priority, Integer> priorityCounts
                = new EnumMap<>(Ticket.Priority.class);
        for (Ticket.Priority priority : Ticket.Priority.values()) {
            priorityCounts.put(priority, 0);
        }
        for (Ticket ticket : tickets) {
            statusCounts.merge(ticket.getStatus(), 1, Integer::sum);
            priorityCounts.merge(ticket.getPriority(), 1, Integer::sum);
        }

        totalValue.setText(String.valueOf(tickets.size()));
        for (Ticket.Status status : Ticket.Status.values()) {
            statusValues.get(status).setText(
                    String.valueOf(statusCounts.get(status)));
        }
        rateValue.setText(calculateResolutionRate(
                tickets.size(),
                statusCounts.get(Ticket.Status.RESOLVED),
                statusCounts.get(Ticket.Status.CANCELLED)) + "%");

        refreshCharts(statusCounts, priorityCounts);
        refreshWorkload(tickets);
        refreshRecentTickets(tickets);
    }

    /**
     * Resolved tickets as a percentage of all tickets that were not cancelled.
     */
    private int calculateResolutionRate(int total, int resolved, int cancelled) {
        int countable = total - cancelled;
        if (countable <= 0) {
            return 0;
        }
        return (int) Math.round(resolved * 100.0 / countable);
    }

    private void refreshCharts(Map<Ticket.Status, Integer> statusCounts,
                               Map<Ticket.Priority, Integer> priorityCounts) {
        List<String> labels = new ArrayList<>();
        List<Integer> values = new ArrayList<>();
        List<Color> colors = new ArrayList<>();
        for (Ticket.Status status : Ticket.Status.values()) {
            labels.add(status.toString());
            values.add(statusCounts.get(status));
            colors.add(statusColor(status));
        }
        statusChart.setData(labels, values, colors);

        labels = new ArrayList<>();
        values = new ArrayList<>();
        colors = new ArrayList<>();
        for (Ticket.Priority priority : Ticket.Priority.values()) {
            labels.add(priority.toString());
            values.add(priorityCounts.get(priority));
            colors.add(priorityColor(priority));
        }
        priorityChart.setData(labels, values, colors);
    }

    private void refreshWorkload(List<Ticket> tickets) {
        workloadModel.setRowCount(0);
        for (Technician technician : technicianManager.getAllTechnicians()) {
            int active = 0;
            int resolved = 0;
            int total = 0;
            for (Ticket ticket : tickets) {
                if (!Integer.valueOf(technician.getId())
                        .equals(ticket.getTechnicianId())) {
                    continue;
                }
                total++;
                switch (ticket.getStatus()) {
                    case ASSIGNED:
                    case IN_PROGRESS:
                    case PENDING:
                        active++;
                        break;
                    case RESOLVED:
                        resolved++;
                        break;
                    default:
                        break;
                }
            }
            String name = technician.getFullName()
                    + (technician.isActive() ? "" : " (Inactive)");
            workloadModel.addRow(new Object[]{name, active, resolved, total});
        }
    }

    private void refreshRecentTickets(List<Ticket> tickets) {
        List<Ticket> newestFirst = new ArrayList<>(tickets);
        newestFirst.sort((first, second) -> {
            int byTime = second.getCreatedAt().compareTo(first.getCreatedAt());
            return byTime != 0 ? byTime
                    : Integer.compare(second.getId(), first.getId());
        });

        recentModel.setRowCount(0);
        int limit = Math.min(RECENT_TICKET_LIMIT, newestFirst.size());
        for (int index = 0; index < limit; index++) {
            Ticket ticket = newestFirst.get(index);
            recentModel.addRow(new Object[]{
                ticket.getId(),
                ticket.getIssueTitle(),
                ticket.getPriority(),
                ticket.getStatus(),
                ticket.getCreatedAt().format(RECENT_FORMAT)
            });
        }
    }

    private static DefaultTableModel createTableModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private static Color statusColor(Ticket.Status status) {
        switch (status) {
            case OPEN:
                return new Color(200, 70, 60);
            case ASSIGNED:
                return new Color(38, 105, 170);
            case IN_PROGRESS:
                return new Color(120, 90, 190);
            case PENDING:
                return new Color(215, 140, 25);
            case RESOLVED:
                return new Color(46, 150, 90);
            case CANCELLED:
            default:
                return new Color(125, 135, 150);
        }
    }

    private static Color priorityColor(Ticket.Priority priority) {
        switch (priority) {
            case LOW:
                return new Color(100, 160, 210);
            case MEDIUM:
                return new Color(225, 170, 40);
            case HIGH:
                return new Color(225, 110, 50);
            case URGENT:
            default:
                return new Color(200, 55, 55);
        }
    }

    /**
     * Small horizontal bar chart drawn with Java2D, so no extra library is
     * needed.
     */
    private static class BarChart extends JPanel {

        private final String title;
        private List<String> labels = new ArrayList<>();
        private List<Integer> values = new ArrayList<>();
        private List<Color> colors = new ArrayList<>();

        BarChart(String title) {
            this.title = title;
            setBackground(CARD_BACKGROUND);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(CARD_BORDER),
                    BorderFactory.createEmptyBorder(12, 14, 12, 14)));
            setPreferredSize(new Dimension(300, 150));
        }

        void setData(List<String> labels, List<Integer> values,
                     List<Color> colors) {
            this.labels = new ArrayList<>(labels);
            this.values = new ArrayList<>(values);
            this.colors = new ArrayList<>(colors);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g2 = (Graphics2D) graphics.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                Insets insets = getInsets();
                int left = insets.left;
                int width = getWidth() - insets.left - insets.right;

                g2.setFont(new Font("SansSerif", Font.BOLD, 15));
                FontMetrics titleMetrics = g2.getFontMetrics();
                g2.setColor(TEXT_COLOR);
                g2.drawString(title, left, insets.top + titleMetrics.getAscent());

                int rows = labels.size();
                int areaTop = insets.top + titleMetrics.getHeight() + 8;
                int areaHeight = getHeight() - insets.bottom - areaTop;
                if (rows == 0 || width <= 0 || areaHeight <= 0) {
                    return;
                }
                int rowHeight = Math.min(30, areaHeight / rows);
                if (rowHeight < 8) {
                    return;
                }

                int labelWidth = 90;
                int valueWidth = 34;
                int trackWidth = Math.max(10, width - labelWidth - valueWidth);
                int barHeight = Math.max(4, Math.min(16, rowHeight - 6));
                int maxValue = 1;
                for (int value : values) {
                    maxValue = Math.max(maxValue, value);
                }

                Font labelFont = new Font("SansSerif", Font.PLAIN, 12);
                Font valueFont = new Font("SansSerif", Font.BOLD, 12);
                for (int index = 0; index < rows; index++) {
                    int centerY = areaTop + index * rowHeight + rowHeight / 2;
                    int barTop = centerY - barHeight / 2;

                    g2.setFont(labelFont);
                    FontMetrics metrics = g2.getFontMetrics();
                    int baseline = centerY
                            + (metrics.getAscent() - metrics.getDescent()) / 2;
                    g2.setColor(MUTED_COLOR);
                    g2.drawString(labels.get(index), left, baseline);

                    g2.setColor(new Color(236, 240, 245));
                    g2.fillRoundRect(left + labelWidth, barTop, trackWidth,
                            barHeight, 6, 6);

                    int value = values.get(index);
                    if (value > 0) {
                        int barWidth = Math.max(4, (int) Math.round(
                                trackWidth * value / (double) maxValue));
                        g2.setColor(colors.get(index));
                        g2.fillRoundRect(left + labelWidth, barTop, barWidth,
                                barHeight, 6, 6);
                    }

                    g2.setFont(valueFont);
                    g2.setColor(TEXT_COLOR);
                    g2.drawString(String.valueOf(value),
                            left + labelWidth + trackWidth + 8, baseline);
                }
            } finally {
                g2.dispose();
            }
        }
    }
}
