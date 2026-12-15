package gui;

import data.AppData;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import manager.TechnicianManager;
import manager.TicketManager;
import manager.WorkflowManager;

/**
 * Main application window.
 *
 * <p>A navigation bar across the top switches between the Dashboard,
 * Tickets, Technicians, and Reports screens, which share one AppData
 * instance. A top bar (instead of a side menu) leaves the whole window width
 * to the screens, because the ticket screen is wide. Each screen is refreshed
 * every time it is shown, so changes made on one screen appear on the
 * others.</p>
 */
public class MainFrame extends JFrame {

    public static final String DASHBOARD = "dashboard";
    public static final String TICKETS = "tickets";
    public static final String TECHNICIANS = "technicians";
    public static final String REPORTS = "reports";

    private static final Color NAV_COLOR = new Color(30, 41, 59);
    private static final Color ACTIVE_COLOR = new Color(38, 105, 170);
    private static final Color SCREEN_BACKGROUND = new Color(245, 247, 251);

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final JPanel navBar = new JPanel();
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private final Map<String, Runnable> refreshActions = new LinkedHashMap<>();

    public MainFrame(AppData appData) {
        super("IT Help Desk and Support Ticket Management System");
        if (appData == null) {
            throw new IllegalArgumentException("AppData is required.");
        }

        // One set of managers, shared by every screen.
        TicketManager ticketManager = new TicketManager(appData);
        TechnicianManager technicianManager = new TechnicianManager(appData);
        WorkflowManager workflowManager = new WorkflowManager(appData);

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                confirmExit();
            }
        });
        setSize(1240, 740);
        setMinimumSize(new Dimension(1100, 600));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        buildNavBar();
        contentPanel.setBackground(SCREEN_BACKGROUND);
        add(navBar, BorderLayout.NORTH);
        add(contentPanel, BorderLayout.CENTER);

        Dashboard dashboard = new Dashboard(ticketManager, technicianManager);
        TicketPanel ticketPanel = new TicketPanel(appData, ticketManager,
                technicianManager, workflowManager);
        TechnicianPanel technicianPanel = new TechnicianPanel(
                appData, technicianManager);
        ReportManager reportManager = new ReportManager(
                ticketManager, technicianManager);

        addScreen(DASHBOARD, "Dashboard", dashboard, dashboard::refreshData);
        addScreen(TICKETS, "Tickets", ticketPanel, ticketPanel::refreshData);
        addScreen(TECHNICIANS, "Technicians", technicianPanel,
                technicianPanel::refreshData);
        addScreen(REPORTS, "Reports", reportManager,
                reportManager::refreshData);

        addExitButton();
        showScreen(DASHBOARD);
    }

    private void buildNavBar() {
        navBar.setLayout(new BoxLayout(navBar, BoxLayout.X_AXIS));
        navBar.setBackground(NAV_COLOR);
        navBar.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 12));
        navBar.setPreferredSize(new Dimension(0, 58));

        JLabel logo = new JLabel("IT Help Desk");
        logo.setFont(new Font("SansSerif", Font.BOLD, 19));
        logo.setForeground(Color.WHITE);
        JLabel tagline = new JLabel("Support Ticket System");
        tagline.setFont(new Font("SansSerif", Font.PLAIN, 11));
        tagline.setForeground(new Color(160, 174, 192));

        JPanel titleBlock = new JPanel();
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        titleBlock.setOpaque(false);
        titleBlock.setAlignmentY(Component.CENTER_ALIGNMENT);
        titleBlock.add(logo);
        titleBlock.add(tagline);

        navBar.add(titleBlock);
        navBar.add(Box.createHorizontalStrut(32));
    }

    /**
     * Adds a screen and its navigation button.
     *
     * @param key     unique name of the screen
     * @param label   text on the navigation button
     * @param screen  the panel to show
     * @param onShow  action run each time the screen is shown (usually a
     *                refresh); may be null
     */
    public void addScreen(String key, String label, JComponent screen,
                          Runnable onShow) {
        if (navButtons.containsKey(key)) {
            throw new IllegalArgumentException(
                    "A screen named '" + key + "' already exists.");
        }
        contentPanel.add(screen, key);
        refreshActions.put(key, onShow);

        JButton button = createNavButton(label);
        button.addActionListener(event -> showScreen(key));
        navButtons.put(key, button);
        navBar.add(button);
        navBar.add(Box.createHorizontalStrut(4));
    }

    /**
     * Switches to a screen, refreshing it first so it shows current data.
     */
    public void showScreen(String key) {
        if (!navButtons.containsKey(key)) {
            throw new IllegalArgumentException("Unknown screen: " + key);
        }
        Runnable refresh = refreshActions.get(key);
        if (refresh != null) {
            refresh.run();
        }
        cardLayout.show(contentPanel, key);
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            entry.getValue().setBackground(entry.getKey().equals(key)
                    ? ACTIVE_COLOR : NAV_COLOR);
        }
    }

    private void addExitButton() {
        navBar.add(Box.createHorizontalGlue());
        JButton exitButton = createNavButton("Exit");
        exitButton.setForeground(new Color(255, 190, 180));
        exitButton.addActionListener(event -> confirmExit());
        navBar.add(exitButton);
    }

    private JButton createNavButton(String label) {
        JButton button = new JButton(label);
        button.setAlignmentY(Component.CENTER_ALIGNMENT);
        button.setFont(new Font("SansSerif", Font.PLAIN, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(NAV_COLOR);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        return button;
    }

    private void confirmExit() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Exit the help desk system?\n"
                + "Ticket and technician changes are saved to the database.",
                "Confirm exit", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(0);
        }
    }
}
