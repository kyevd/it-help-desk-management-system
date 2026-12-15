package data;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Opens SQLite connections to helpdesk.db. All table reads and writes live in
 * AppData; this class only handles the connection and a quick self-test.
 */
public class DatabaseManager {

    /**
     * Finds helpdesk.db. Override with -Dhelpdesk.db=path if it lives elsewhere.
     * The file must already exist, so a wrong working folder fails loudly
     * instead of silently creating an empty database.
     */
    private static String resolveDbPath() {
        String override = System.getProperty("helpdesk.db");
        if (override != null && !override.trim().isEmpty()) {
            return override.trim();
        }
        String[] candidates = {
            "db/helpdesk.db",
            "it-help-desk-management-system/db/helpdesk.db"
        };
        for (String candidate : candidates) {
            if (new File(candidate).isFile()) {
                return candidate;
            }
        }
        throw new IllegalStateException(
                "Could not find db/helpdesk.db. Run the program from the "
                + "it-help-desk-management-system folder, or pass "
                + "-Dhelpdesk.db=<full path to helpdesk.db>.");
    }

    // New connection per call; foreign keys must be enabled per connection in SQLite
    public static Connection connect() throws SQLException {
        Connection conn = DriverManager.getConnection("jdbc:sqlite:" + resolveDbPath());
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        return conn;
    }

    // Returns any table or view as rows of column=value
    public static List<String> query(String sql) throws SQLException {
        List<String> rows = new ArrayList<>();
        try (Connection c = connect();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            ResultSetMetaData md = rs.getMetaData();
            while (rs.next()) {
                StringBuilder sb = new StringBuilder();
                for (int i = 1; i <= md.getColumnCount(); i++) {
                    if (i > 1) sb.append(" | ");
                    sb.append(md.getColumnLabel(i)).append("=").append(rs.getString(i));
                }
                rows.add(sb.toString());
            }
        }
        return rows;
    }

    // Quick test: prints the three views
    public static void main(String[] args) throws Exception {
        System.out.println("--- v_status_counts ---");
        query("SELECT * FROM v_status_counts").forEach(System.out::println);
        System.out.println("--- v_technician_workload ---");
        query("SELECT * FROM v_technician_workload").forEach(System.out::println);
        System.out.println("--- v_ticket_report ---");
        query("SELECT * FROM v_ticket_report").forEach(System.out::println);
    }
}
