-- =====================================================================
-- IT Help Desk and Support Ticket Management System  (SQLite version)
--
-- Mirrors: model.Ticket -> tickets, model.Technician -> technicians,
--          AppData.categories -> categories
-- and the rules in TicketManager / WorkflowManager.
--
-- IMPORTANT: SQLite only enforces foreign keys when this is switched on
-- for every connection. The line below handles it when you run this file;
-- in Java use the URL  jdbc:sqlite:helpdesk.db?foreign_keys=on
-- =====================================================================
PRAGMA foreign_keys = ON;

DROP VIEW    IF EXISTS v_technician_workload;
DROP VIEW    IF EXISTS v_status_counts;
DROP VIEW    IF EXISTS v_ticket_report;
DROP TABLE   IF EXISTS tickets;
DROP TABLE   IF EXISTS technicians;
DROP TABLE   IF EXISTS categories;

-- Categories (case-insensitive unique, like TicketManager.findCategory)
CREATE TABLE categories (
  category_id INTEGER PRIMARY KEY AUTOINCREMENT,
  name        TEXT NOT NULL UNIQUE COLLATE NOCASE
);

-- Technicians (Technician.java)
CREATE TABLE technicians (
  technician_id  INTEGER PRIMARY KEY AUTOINCREMENT,
  full_name      TEXT NOT NULL CHECK (length(trim(full_name)) > 0),
  email          TEXT NOT NULL CHECK (email LIKE '_%@_%'),
  specialization TEXT NOT NULL CHECK (length(trim(specialization)) > 0),
  is_active      INTEGER NOT NULL DEFAULT 1 CHECK (is_active IN (0, 1))
);

-- Tickets (Ticket.java)
-- Foreign keys use the default (no cascade), so a category or technician
-- that tickets still use cannot be deleted.
CREATE TABLE tickets (
  ticket_id        INTEGER PRIMARY KEY AUTOINCREMENT,
  customer_name    TEXT NOT NULL CHECK (length(trim(customer_name)) > 0),
  issue_title      TEXT NOT NULL CHECK (length(trim(issue_title)) > 0),
  description      TEXT NOT NULL CHECK (length(trim(description)) > 0),
  category_id      INTEGER NOT NULL REFERENCES categories(category_id),
  priority         TEXT NOT NULL DEFAULT 'Medium'
                   CHECK (priority IN ('Low','Medium','High','Urgent')),
  status           TEXT NOT NULL DEFAULT 'Open'
                   CHECK (status IN ('Open','Assigned','In Progress',
                                     'Pending','Resolved','Cancelled')),
  technician_id    INTEGER NULL REFERENCES technicians(technician_id),
  resolution_notes TEXT NOT NULL DEFAULT '',
  created_at       TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,  -- UTC
  updated_at       TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,  -- UTC

  -- "A ticket cannot be marked Resolved without resolution notes."
  CHECK (status <> 'Resolved' OR length(trim(resolution_notes)) > 0),
  -- Assigned / In Progress need a technician; Open means unassigned.
  CHECK (status NOT IN ('Assigned','In Progress') OR technician_id IS NOT NULL),
  CHECK (status <> 'Open' OR technician_id IS NULL)
);

CREATE INDEX idx_tickets_status     ON tickets(status);
CREATE INDEX idx_tickets_technician ON tickets(technician_id);
CREATE INDEX idx_tickets_category   ON tickets(category_id);

-- Status workflow (WorkflowManager.isAllowedTransition).
-- Resolved and Cancelled are final.
CREATE TRIGGER trg_tickets_status_transition
BEFORE UPDATE OF status ON tickets
FOR EACH ROW
WHEN NEW.status <> OLD.status
 AND NOT (
         (OLD.status = 'Open'        AND NEW.status IN ('Assigned','Cancelled'))
      OR (OLD.status = 'Assigned'    AND NEW.status IN ('Open','In Progress','Pending','Cancelled'))
      OR (OLD.status = 'In Progress' AND NEW.status IN ('Pending','Resolved','Cancelled'))
      OR (OLD.status = 'Pending'     AND NEW.status IN ('In Progress','Resolved','Cancelled'))
 )
BEGIN
  SELECT RAISE(ABORT, 'That status transition is not allowed.');
END;

-- Keep updated_at current (SQLite has no ON UPDATE CURRENT_TIMESTAMP)
CREATE TRIGGER trg_tickets_touch
AFTER UPDATE ON tickets
FOR EACH ROW
WHEN NEW.updated_at = OLD.updated_at
BEGIN
  UPDATE tickets SET updated_at = CURRENT_TIMESTAMP WHERE ticket_id = NEW.ticket_id;
END;

-- Views for the Dashboard and Reports screens
CREATE VIEW v_ticket_report AS
SELECT t.ticket_id, t.customer_name, t.issue_title, c.name AS category,
       t.priority, t.status,
       COALESCE(te.full_name, 'Unassigned') AS technician,
       t.created_at, t.resolution_notes
FROM tickets t
JOIN categories c ON c.category_id = t.category_id
LEFT JOIN technicians te ON te.technician_id = t.technician_id;

CREATE VIEW v_status_counts AS
SELECT status, COUNT(*) AS total
FROM tickets
GROUP BY status;

CREATE VIEW v_technician_workload AS
SELECT te.technician_id, te.full_name, te.is_active,
       COUNT(t.ticket_id) AS assigned_tickets
FROM technicians te
LEFT JOIN tickets t ON t.technician_id = te.technician_id
GROUP BY te.technician_id, te.full_name, te.is_active;

-- Default categories (same as AppData)
INSERT INTO categories (name) VALUES
  ('Hardware'), ('Software'), ('Network'), ('Account'), ('Other');

-- ---------------------------------------------------------------------
-- OPTIONAL demo data (same as Main.loadDemoData / --demo)
-- Category ids: 1 Hardware, 2 Software, 3 Network, 4 Account, 5 Other
-- ---------------------------------------------------------------------
INSERT INTO technicians (full_name, email, specialization) VALUES
  ('Juan Dela Cruz', 'juan@helpdesk.local',  'Network'),
  ('Maria Santos',   'maria@helpdesk.local', 'Hardware'),
  ('Paolo Reyes',    'paolo@helpdesk.local', 'Software');

INSERT INTO tickets
  (customer_name, issue_title, description, category_id, priority, status,
   technician_id, resolution_notes)
VALUES
  ('Ana Lopez',  'Wi-Fi keeps disconnecting', 'Connection drops every hour in Room 204.',          3, 'High',   'Open',        NULL, ''),
  ('Ben Cruz',   'Cannot log in to email',    'Password is rejected after the weekend.',           4, 'Urgent', 'Open',        NULL, ''),
  ('Carla Diaz', 'Printer offline',           'Office printer shows offline on every PC.',         1, 'Medium', 'Assigned',    2,    ''),
  ('Dan Torres', 'Office will not activate',  'Activation error after the latest update.',         2, 'High',   'In Progress', 3,    ''),
  ('Ella Ramos', 'VPN error 691',             'Cannot connect to the company VPN from home.',      3, 'Medium', 'In Progress', 1,    ''),
  ('Femi Santos','Request second monitor',    'Needs a second monitor for the accounting desk.',   1, 'Low',    'Pending',     2,    ''),
  ('Gina Flores','Install design software',   'Waiting for the license key from the vendor.',      2, 'Medium', 'Pending',     3,    ''),
  ('Hans Lim',   'Password reset',            'Locked out of the HR portal.',                      4, 'Low',    'Resolved',    1,    'Password reset and the user logged in successfully.'),
  ('Iris Tan',   'Keyboard keys not working', 'Several keys do not respond.',                      1, 'Medium', 'Resolved',    2,    'Replaced the keyboard with a spare unit.'),
  ('Jon Uy',     'Dead network port',         'Wall port in the finance office has no link.',      3, 'High',   'Resolved',    1,    'Moved the cable to a working switch port.'),
  ('Kim Go',     'Duplicate request',         'Same issue as an earlier ticket.',                  5, 'Low',    'Cancelled',   NULL, '');
