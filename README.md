# IT Help Desk and Support Ticket Management System

Java Swing final project for OOPROG21.

## Official seven-phase development plan

This plan describes the team's implementation process. It is separate from
the instructor's grading rubric and should not be used as a replacement for
the rubric.

### Development progress tracker

| Phase | Description | Status |
|---|---|---|
| Phase 1: Establish project structure and model classes. | Establish the Java package structure and create the main model classes, including tickets and technicians. | Completed - implementation verified. |
| Phase 2: Implement managers and shared data. | Add the shared in-memory data collections and manager classes for tickets, technicians, categories, and workflow rules. | Completed - implementation verified. |
| Phase 3: Implement ticket management GUI. | Build the Swing ticket form and ticket table with ticket creation, editing, searching, filtering, and category management. | Completed - implementation verified. |
| Phase 4: Implement technician assignment and workflow. | Add technician assignment, status workflow controls, and resolution-note handling. | Completed - implementation verified. |
| Phase 5: Implement dashboard and reports. | Create dashboard statistics and reports for Open, Pending, In Progress, and Resolved tickets. | Planned |
| Phase 6: Integrate all modules. | Connect the dashboard, ticket management, technician management, workflow, and report screens through the main application window. | Planned |
| Phase 7: Test and fix bugs. | Test the complete application, handle invalid input, fix defects, and prepare the final demonstration build. | Planned |

The phases are kept as development milestones only. They do not create
physical folders and do not change the Java package architecture.

## Today's progress - December 6, 2026

- Reviewed and verified the implementations for Phases 1 through 4.
- Removed the obsolete nested `ITHelpDeskSupportSystem` source tree that
  duplicated the root Java packages and caused duplicate-class errors.
- Confirmed that the remaining `src` tree compiles successfully with the
  available JDK.
- Tested ticket creation, searching, filtering, technician management,
  assignment, status transitions, resolution notes, cancellation, and
  deletion rules.
- Tested the ticket and technician Swing panels in headless mode, including
  their tables and workflow controls.
- Confirmed that Phase 5 dashboard and report classes, the main application
  window, and final integration are still unfinished.

The current working source tree is the single root `src` directory. Phases 5,
6, and 7 remain planned.

## Phase 1 shared model contract

The initial model layer is in `src/model`:

- `Ticket` stores customer, issue, category, priority, workflow status,
  technician assignment, resolution notes, and creation time.
- `Technician` stores technician identity, contact details, specialization,
  and active/inactive state.

`Ticket.Priority` and `Ticket.Status` are enums so the GUI and manager classes
can share the same allowed values. New tickets start as `Open`, and a ticket
can be unassigned by setting its technician ID to `null`.

Managers should validate cross-object rules. For example, only a manager that
has access to the technician collection should assign a technician, and
`WorkflowManager` should validate status transitions and require resolution
notes before `Resolved`.

## Compile the model classes

From this project directory:

```text
javac -d out src/model/Ticket.java src/model/Technician.java
```

The command should finish without errors and create compiled classes in
`out/model`.
