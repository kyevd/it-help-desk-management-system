# IT Help Desk and Support Ticket Management System

Java Swing final project for OOPROG21.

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
