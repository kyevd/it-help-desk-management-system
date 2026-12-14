# IT Help Desk and Support Ticket Management System

Java Swing final project for OOPROG21.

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
| Phase 5: Implement dashboard and reports. | Add dashboard counts and reports for Open, Pending, In Progress, and Resolved tickets. | Completed - verified |
| Phase 6: Integrate all modules. | Connect the screens through the main application window. | Completed - verified |
| Phase 7: Test and fix bugs. | Test the full application, fix problems, and prepare the final demo. | In Progress |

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
    gui/
        MainFrame.java
        Dashboard.java
        ReportManager.java
        TicketForm.java
        TicketPanel.java
        TechnicianPanel.java
        TicketWorkflowDialog.java
```

### Models

`Ticket` stores the customer, issue, category, priority, status, technician
assignment, resolution notes, and creation time. `Technician` stores the
technician's name, email, specialization, and active status.

`Ticket.Priority` contains Low, Medium, High, and Urgent. `Ticket.Status`
contains Open, Assigned, In Progress, Pending, Resolved, and Cancelled. New
tickets start as Open.

### Managers and shared data

`AppData` keeps the in-memory `ArrayList` collections. `TicketManager` handles
tickets and categories. `TechnicianManager` handles technician records.
`WorkflowManager` checks assignments, status changes, cancellation, and the
resolution-note rule.

### Current GUI

The ticket screen supports ticket entry, editing, searching, filters, JTable
display, cancellation, deletion of appropriate Open tickets, and category
management. The technician screen supports technician records. The workflow
dialog handles assignment, status changes, and resolution notes.

The dashboard screen (`Dashboard`) shows the total ticket count, a count for
each status, the resolution rate, bar charts by status and priority, technician
workload, and the most recent tickets. It only reads data from `TicketManager`
and `TechnicianManager`, and its `refreshData()` method recalculates every
number so the main window can call it when the screen is shown.

The reports screen (`ReportManager`) generates All, Open, Assigned,
In Progress, Pending, Resolved, and Cancelled ticket reports. Each report is
shown in a table with a summary line and can be exported to a CSV file.

`MainFrame` is the main application window. A navigation bar switches between
the Dashboard, Tickets, Technicians, and Reports screens, which all share one
`AppData` instance. Each screen refreshes when it is shown, so changes made on
one screen appear on the others.

`Main` creates the shared `AppData` and opens `MainFrame`. Starting the
application with the `--demo` argument loads sample technicians and tickets
through the real managers.

## Progress recorded on December 6, 2026

- The duplicate nested `ITHelpDeskSupportSystem` source tree was removed.
  Its Java files were copies of the files in the root `src` tree and were
  causing duplicate-class errors in the IDE.
- The remaining source tree compiled successfully with the available JDK.
- Ticket, technician, category, assignment, status, resolution, cancellation,
  and deletion behavior was tested.
- Both Swing panels were created in headless test mode, and their tables and
  workflow controls were found successfully.
- Dashboard, reports, the main application window, and final integration are
  still waiting for Phases 5 and 6.

## Progress recorded on December 9, 2026

- The dashboard screen was added to `src/gui` as part of Phase 5.
- The source tree, including the dashboard, compiled successfully with the
  available JDK.
- The reports screen is still waiting for the rest of Phase 5.
- The main application window and final integration are still waiting for
  Phase 6.

## Progress recorded on December 10, 2026

- Phase 5 was completed. `ReportManager` was added with the status reports
  and CSV export.
- Phase 6 was completed. `MainFrame` connects the Dashboard, Tickets,
  Technicians, and Reports screens, and `Main` starts the application.
- The full source tree compiled successfully with the available JDK.
- The application was started with the demo data. The dashboard counts, the
  report contents for each status, the CSV export, and navigation between all
  four screens were checked.
- A new ticket created on the Tickets screen appeared on the dashboard and in
  the reports after switching screens.
- Phase 7 was ready to begin with application-wide testing, bug fixes, and
  final demo preparation.

## Progress recorded on December 11, 2026

- Reviewed the existing implementation and kept the current package structure,
  shared `AppData` instance, and required features.
- Removed the repeated `out/` entries from `.gitignore`.
- Replaced component-index lookups in `TicketPanel` with clearly named button
  variables, without changing the button actions.
- Moved assigned-ticket counting into
  `TechnicianManager.getAssignedTicketCount()`. `TechnicianPanel` now asks the
  manager for the count instead of scanning ticket data in the table model.
- Compiled all 14 Java source files with Java 21 compatibility using
  `javac --release 21`; 30 class files were produced.
- Ran a focused smoke test for technician assignment counts and construction
  of the affected Swing panels successfully.
- Final manual testing, screenshots, documentation completion, and oral-defense
  preparation are still in progress.

## Progress recorded on December 14, 2026

- Added `IT HELP DESK AND SUPPORT TICKET MANAGEMENT SYSTEM.md` to the
  repository as a text-based softcopy of the 25-page hardcopy documentation.
- Preserved the documentation's page order and included page markers so the
  Markdown file can be organized or edited before printing.
- The softcopy includes the project description, objectives, features, class
  descriptions, testing summary, member contributions, rubric, evaluation
  sheet, and AI Usage Declaration Form.
- Phase 7 remains in progress while the group completes final manual testing,
  screenshot organization, and oral-defense preparation.

## Compile and run the application

From this project directory, run the following in PowerShell:

```powershell
$sources = Get-ChildItem -Path .\src -Recurse -Filter *.java -File |
    ForEach-Object { $_.FullName }
javac --release 21 -encoding UTF-8 -d .\out $sources
java -cp .\out Main
```

Add `--demo` to the last command (`java -cp .\out Main --demo`) to start with
sample technicians and tickets. Without it, the application starts empty.
Data is kept in memory only, so it is cleared when the application closes.
