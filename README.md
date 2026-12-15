# IT Help Desk and Support Ticket Management System

Java Swing final project for OOPROG21. The application uses SQLite to keep
tickets, technicians, and categories between runs.

## Development plan

These phases describe how the team is building the project. They are separate
from the instructor's grading rubric.

### Progress tracker

| Phase | What we are doing | Status |
|---|---|---|
| Phase 1: Establish project structure and model classes. | Set up the package folders and create the main data classes. | Completed - verified |
| Phase 2: Implement managers and shared data. | Add `AppData` and the managers for tickets, technicians, categories, and workflow rules. | Completed - verified |
| Phase 3: Implement ticket management GUI. | Build the ticket form and JTable screen for creating, editing, searching, filtering, and managing categories. | Completed - verified |
| Phase 4: Implement technician assignment and workflow. | Add technician management, assignment, status changes, and resolution notes. | Completed - verified |
| Phase 5: Implement dashboard and reports. | Add dashboard counts, charts, technician workload, ticket reports, and CSV export. | Completed - implemented |
| Phase 6: Integrate all modules. | Connect the screens through the main application window and shared database. | Completed - implemented |
| Phase 7: Test and fix bugs. | Compile the project and verify database load, CRUD, workflow, and persistence. | Smoke verification complete; full user acceptance testing remains |

The phase names and order come from the project instructions. They are
milestones for development, not physical folders in the project.

## Current project structure

The project has one Java source tree under `src`:

```text
src/
    Main.java
    model/
        Ticket.java
        Technician.java
    manager/
        TicketManager.java
        TechnicianManager.java
        WorkflowManager.java
    data/
        AppData.java
        DatabaseManager.java
    gui/
        MainFrame.java
        Dashboard.java
        ReportManager.java
        TicketForm.java
        TicketPanel.java
        TechnicianPanel.java
        TicketWorkflowDialog.java
db/
    helpdesk.db
    helpdesk_sqlite.sql
lib/
    sqlite-jdbc-3.36.0.3.jar
```

### Models

`Ticket` stores the customer, issue, category, priority, status, technician
assignment, resolution notes, and creation time. `Technician` stores the
technician's name, email, specialization, and active status.

`Ticket.Priority` contains Low, Medium, High, and Urgent. `Ticket.Status`
contains Open, Assigned, In Progress, Pending, Resolved, and Cancelled. New
tickets start as Open.

### Managers and shared data

`AppData` loads records from `db/helpdesk.db` when the application starts and
writes each create, update, and delete to SQLite. The managers validate ticket
and technician operations, category changes, assignment, status transitions,
and resolution notes. The screens share one `AppData` instance.

The database file is the live application data. `helpdesk_sqlite.sql` creates
the schema, views, triggers, default categories, and demo records; it does not
stay connected to or automatically update the live database.

### Current GUI

The ticket screen supports ticket entry, editing, searching, filters, JTable
display, cancellation, deletion of eligible Open tickets, and category
management. The technician screen supports technician records and activation.
The workflow dialog handles assignment, status changes, and resolution notes.

The dashboard shows totals, status and priority charts, resolution rate,
technician workload, and recent tickets. The reports screen generates All,
Open, Assigned, In Progress, Pending, Resolved, and Cancelled ticket reports.
Each report is shown in a table with a summary and can be exported to CSV.
Screens refresh when opened. `Main` creates the shared `AppData` and opens
`MainFrame`; the `--demo` argument adds demo technicians and tickets to the
configured database.

## Tools needed to run the system

- **JDK 21** (not only a Java Runtime Environment). `java` runs the app and
  `javac` compiles it. The project was set up with Eclipse Temurin JDK 21.
- **SQLite JDBC driver:** `lib/sqlite-jdbc-3.36.0.3.jar`. Keep this JAR in the
  `lib` folder; it is required at runtime.
- **Visual Studio Code** with **Extension Pack for Java** if using the included
  Run and Debug configuration. The SQLite Viewer extension is optional and is
  only for inspecting the `.db` file.
- **SQLite command-line tool (`sqlite3`)** only if you need to create a fresh
  database from the SQL script.

Check the Java tools in PowerShell:

```powershell
java -version
javac -version
where.exe java
where.exe javac
```

Both version commands should report Java 21. If `javac` is not found, configure
VS Code and the terminal to use a JDK installation.

## Run in Visual Studio Code

1. Open the `it-help-desk-management-system` folder as the VS Code workspace.
2. Run **Java: Reload Projects** from the Command Palette.
3. Open **Run and Debug** and select **Run Help Desk**.

The project `.vscode` settings include `lib/**/*.jar`, and the launch
configuration sets the project directory as the working directory so the
application opens `db/helpdesk.db`.

## Compile and run from PowerShell

Run these commands from the project directory:

```powershell
$sources = Get-ChildItem -Path .\src -Recurse -Filter *.java -File |
    ForEach-Object { $_.FullName }
javac --release 21 -encoding UTF-8 -d .\out $sources
java -cp ".\out;lib\sqlite-jdbc-3.36.0.3.jar" Main
```

Keep the terminal's current directory at the project root when running the
app. `DatabaseManager` also accepts an explicit database path with
`-Dhelpdesk.db=<path>` if the database is stored elsewhere.

## Database setup

The project includes `db/helpdesk.db`. Keep this file with the project to retain
its current tickets and technicians. If creating a fresh database, run the
following from the project directory with the `sqlite3` command-line tool:

```powershell
sqlite3 .\db\helpdesk.db ".read .\db\helpdesk_sqlite.sql"
```

Run the SQL script only against a new or intentionally reset database. It
creates tables and inserts default categories and demo records; running it
again against an existing database will fail or duplicate seed data.

## Progress recorded on December 10, 2026

- Phase 5 was completed. `ReportManager` provides status reports and CSV export.
- Phase 6 was completed. `MainFrame` connects the Dashboard, Tickets,
  Technicians, and Reports screens, and `Main` starts the application.
- The source tree compiled, and dashboard counts, status reports, CSV export,
  and navigation between all four screens were checked.

## Progress recorded on December 11, 2026

- Replaced component-index lookups in `TicketPanel` with named button
  variables, without changing the button actions.
- Added assigned-ticket counting to `TechnicianManager` so the technician
  screen gets counts from the manager.
- The full source tree compiled with Java 21, and focused smoke checks passed.

## Progress recorded on December 14, 2026

- Added `IT HELP DESK AND SUPPORT TICKET MANAGEMENT SYSTEM.md`, a text-based
  softcopy of the project documentation.
- Phase 7 remained in progress while manual testing and demo preparation
  continued.

## Progress recorded on December 16, 2026

- SQLite persistence was integrated for tickets, technicians, and categories.
- The SQLite driver and VS Code project launch configuration were added.
- Compilation and a database smoke check passed for loading, CRUD, workflow,
  persistence after reload, Swing panel construction, and CSV export. Full user
  acceptance testing should still cover each screen and demo scenario.
