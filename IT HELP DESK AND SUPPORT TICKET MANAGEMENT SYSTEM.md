<!-- Extracted from the supplied PDF. Page markers are comments. -->

<!-- Page 1 -->
IT HELP DESK AND SUPPORT TICKET MANAGEMENT SYSTEM
OOPROG21 FINAL PROJECT DOCUMENTATION
Course/Section : BSIT-2F
Team Name : HardCarry
Members :
1. Keith Vincent Dacoma
2. Geovan Candongo
3. Uriel Tipo
Submission Date : 12/16/2026
1

<!-- Page 2 -->
I. PROJECT DESCRIPTION
Project Name:
IT Help Desk and Support Ticket Management System
Problem Addressed:
IT support requests can become difficult to organize when they are
recorded through separate messages, paper notes, or files. These methods
can make it hard to identify which issues are still open, who is
handling each request, and whether a problem has already been resolved.
They can also make it difficult to review the number and status of
support requests. This project provides one application where support
tickets and technician assignments can be managed in an organized way.
Intended Users:
The intended users are help-desk staff and IT technicians who receive,
organize, assign, and resolve technical support requests. A supervisor
or help-desk coordinator may also use the dashboard and reports to
review ticket status and technician workload.
Purpose of the Application:
The application is designed to manage IT support tickets from creation
up to resolution or cancellation. Users can create, view, search,
filter, and update tickets; manage technicians; assign active
technicians; update ticket statuses; and record resolution notes. The
dashboard and reports provide a summary of ticket information. This
helps keep support requests organized and makes their progress easier to
monitor.
Programming Language: Java
GUI Framework: Java Swing
Storage: ArrayList in memory
2

<!-- Page 3 -->
II. OBJECTIVES
The objectives of the project are:
1. To create and organize IT support tickets.
2. To allow users to search and filter tickets.
3. To classify tickets using categories and priority levels.
4. To register technicians and assign them to tickets.
5. To control ticket progress using a status workflow.
6. To record resolution notes before completing a ticket.
7. To display dashboard statistics and ticket reports.
8. To demonstrate Java object-oriented programming concepts.
Additional explanation:
The application achieves these objectives through a Java Swing interface
connected to model, data, and manager classes. Ticket and technician
records are represented as objects and stored in shared ArrayList
collections. The manager classes handle operations and apply the rules
for creating tickets, assigning technicians, and changing ticket
statuses. The GUI allows users to perform these operations through
forms, tables, buttons, and filters. The dashboard and reports summarize
the stored ticket information. The project also demonstrates
object-oriented programming through classes, objects, encapsulation,
constructors, methods, and inheritance from Swing components.
3

<!-- Page 4 -->
III. SYSTEM WORKFLOW
1. The user creates a ticket by entering the customer name, issue title,
description, category, and priority.
2. A new ticket begins with the Open status.
3. An active technician may be assigned to the ticket.
4. The ticket may move through Assigned, In Progress, and Pending statuses.
5. Resolution notes must be entered before the ticket becomes Resolved.
6. Tickets that should not continue may be marked Cancelled.
7. The dashboard and reports display the current ticket information.
Allowed Statuses:
Open, Assigned, In Progress, Pending, Resolved, Cancelled
Priority Levels:
Low, Medium, High, Urgent
1. Create Support Tickets
The user can create a support ticket by entering the customer's name,
issue title, issue description, category, and priority. The system
validates the required information before creating the ticket. A newly
created ticket receives an ID and starts with the Open status.
2. View Tickets Using JTable
The ticket management screen displays ticket records in a Java Swing
JTable. The table allows users to review important ticket information in
rows and columns, making it easier to view and manage multiple support
requests.
3. Search Tickets
Users can search for tickets using information such as the ticket ID,
customer name, or issue title. This helps them find a specific support
request without manually checking every row in the table.
4

<!-- Page 5 -->
4. Update Ticket Information
Users can select an eligible ticket and edit its available information
through the ticket form. This allows incorrect or outdated ticket
details to be corrected while keeping the ticket record organized.
5. Delete or Cancel Tickets
An unassigned ticket that is still in the Open status may be deleted
when it is no longer needed. Tickets that have already entered the
workflow should be preserved by using the Cancelled status instead of
permanently deleting their records. This keeps a record of tickets that
were previously handled.
6. Manage Categories and Priorities
Tickets are organized using categories so similar issues can be grouped
together. The system also provides four priority levels: Low, Medium,
High, and Urgent. These levels help staff identify which requests need
more attention.
7. Manage Technicians
Users can register technicians and maintain their information, including
their name, email, and specialization. Technician records can also be
updated, activated, deactivated, or removed according to the system's
rules. Only active technicians are available for assignment.
8. Assign Technicians
A ticket can be assigned to an existing active technician through the
workflow dialog. The assignment connects the ticket with the technician
responsible for handling it. The system checks the technician record
before allowing the assignment.
5

<!-- Page 6 -->
9. Update Ticket Status
Users can update a ticket's status through the workflow controls. The
WorkflowManager checks status changes so that tickets follow the
application's allowed workflow. The available statuses are Open,
Assigned, In Progress, Pending, Resolved, and Cancelled.
10. Record Resolution Notes
The system requires resolution notes before a ticket can be marked as
Resolved. These notes describe how the issue was addressed and provide
information about the result of the support work. This prevents a ticket
from being completed without a recorded explanation.
11. Filter Tickets
Users can narrow the ticket list using the available ticket filters,
including category, priority, technician, and status. Filtering makes it
easier to focus on a particular group of support requests.
12. Dashboard Statistics
The dashboard displays the total number of tickets, counts for each
ticket status, and the resolution rate. It also includes charts for
ticket status and priority, technician workload information, and a list
of recent tickets. The dashboard refreshes its data when the screen is
shown so that it can reflect changes made in other screens.
13. Reports and CSV Export
The reports screen can generate reports for All, Open, Assigned, In
Progress, Pending, Resolved, and Cancelled tickets. Each selected report
is displayed in a table with a summary line. Users can export the report
to a CSV file for viewing or further use in spreadsheet software.
6

<!-- Page 7 -->
V. CLASS DESCRIPTIONS
MODEL CLASSES
Ticket.java
Purpose:
The Ticket class represents one IT support request in the application.
Each Ticket object contains the information needed to identify the
customer issue, track its priority and status, record its technician
assignment, and store resolution details.
Important fields:
- Ticket ID
- Customer name
- Issue title and description
- Category
- Priority
- Status
- Technician ID
- Resolution notes
- Creation date and time
Important methods:
- Constructor
- Getters and setters
- Validation methods
- isAssigned()
- hasResolutionNotes()
OOP concepts demonstrated:
Encapsulation is demonstrated by keeping the ticket data inside the
class and controlling access through methods. Constructors initialize
Ticket objects. Getters and setters provide access to the fields, while
enums represent the allowed priority and status values.
7

<!-- Page 8 -->
Technician.java
Purpose:
The Technician class represents an IT technician who can be assigned to
support tickets. It stores the technician's basic information and
whether the technician is currently active.
Important fields:
- Technician ID
- Full name
- Email
- Specialization
- Active or inactive status
Important methods:
- Constructors
- Getters and setters
- Email and text validation
- toString()
OOP concepts demonstrated:
The class demonstrates encapsulation by keeping technician information
in fields and providing methods to access or update it. Constructors
initialize technician objects. Validation methods help check technician
information, and `toString()` demonstrates method overriding by
providing a readable text representation of an object.
DATA AND MANAGER CLASSES
AppData.java
Purpose:
AppData stores the shared in-memory data used by the application. It
maintains the collections of tickets, technicians, and categories. The
same AppData instance is shared by the manager classes so that changes
made through one screen can be reflected in other screens.
8

<!-- Page 9 -->
Important fields:
- ArrayList/List of tickets
- ArrayList/List of technicians
- ArrayList/List of categories
- Next ticket and technician IDs
Important methods:
- Add and remove tickets
- Add and remove technicians
- Add and remove categories
- Find ticket or technician by ID
- Generate the next IDs
OOP concepts demonstrated:
AppData demonstrates encapsulation and the use of ArrayList collections
to manage objects. It also demonstrates object sharing because multiple
managers use the same AppData instance rather than maintaining separate
copies of the records.
TicketManager.java
Purpose:
TicketManager handles ticket-related operations and category management.
It separates ticket business logic from the Swing interface so that the
GUI can request operations without directly managing the underlying
collections.
Important methods:
- createTicket()
- searchTickets()
- updateTicket()
- deleteTicket()
- addCategory()
- removeCategory()
9

<!-- Page 10 -->
OOP concepts demonstrated:
The class demonstrates the separation of responsibilities, method
creation, object interaction, and validation. It keeps ticket operations
in one manager class instead of placing all of the logic inside GUI
event handlers.
TechnicianManager.java
Purpose:
TechnicianManager handles technician registration and the maintenance of
technician records. It supports updating technician details, changing
active status, removing technicians, and checking the number of tickets
assigned to a technician.
Important methods:
- registerTechnician()
- updateTechnician()
- setTechnicianActive()
- removeTechnician()
- getAssignedTicketCount()
OOP concepts demonstrated:
The class demonstrates encapsulation, collection processing, validation,
and separation of responsibilities. It also shows how a manager can work
with technician objects and ticket data to calculate assigned-ticket counts.
WorkflowManager.java
Purpose:
WorkflowManager handles technician assignment and the rules that control
ticket progress. It checks whether an assignment or status change is
allowed and handles resolution notes, resolution, and cancellation.
10

<!-- Page 11 -->
Important methods:
- assignTechnician()
- unassignTechnician()
- updateStatus()
- recordResolutionNotes()
- resolveTicket()
- cancelTicket()
OOP concepts demonstrated:
The class demonstrates business-rule handling, validation, exception
handling, state checking, and interaction between objects. It keeps
workflow rules separate from the GUI so that ticket progress is
controlled consistently.
GUI CLASSES
Main.java
Purpose:
Main is the entry point of the application. It creates the shared
AppData object and opens the MainFrame window. When the application is
started with the `--demo` argument, it loads sample technicians and
tickets through the manager classes.
MainFrame.java
Purpose:
MainFrame is the main application window. It provides navigation between
the Dashboard, Tickets, Technicians, and Reports screens. The screens
share the same AppData instance through their managers, allowing updates
to appear across the application when a screen is refreshed.
11

<!-- Page 12 -->
Dashboard.java
Purpose:
Dashboard displays an overview of the support tickets. It shows the
total ticket count, counts for each status, resolution rate, charts
grouped by status and priority, technician workload, and recent tickets.
Its `refreshData()` method recalculates the displayed information when
the dashboard is shown.
TicketForm.java
Purpose:
TicketForm provides the input fields used to create or update a support
ticket. It collects the ticket information and allows the user to submit
the details through the ticket management interface.
TicketPanel.java
Purpose:
TicketPanel is the main ticket management screen. It displays ticket
records in a JTable and provides the search field, filters, and buttons
for ticket operations. It also provides access to category management
and the ticket form and workflow dialog.
TechnicianPanel.java
Purpose:
TechnicianPanel displays the registered technicians in a table and
provides controls for managing technician records. It allows users to
work with technician information and view assigned-ticket counts.
TicketWorkflowDialog.java
Purpose:
TicketWorkflowDialog provides the controls for managing an individual
ticket's workflow. It is used to assign or unassign a technician, change
the ticket status, and enter resolution notes when resolving a ticket.
12

<!-- Page 13 -->
ReportManager.java
Purpose:
ReportManager generates ticket reports based on the selected report
type. It displays the results in a table with a summary line and
provides the option to export the selected report as a CSV file.
OOP concepts demonstrated by the GUI classes:
- Classes and objects
- Constructors
- Inheritance from Swing classes such as JPanel and JFrame
- Encapsulation through private fields
- Event listeners
- Separation between GUI and manager logic
13

<!-- Page 14 -->
VI. SIMPLE CLASS DIAGRAM
Tickets Technicians Categories
All screens use managers connected to the same AppData object. This allows
changes made in one screen to appear in the other screens.
14

<!-- Page 15 -->
VII. GUI SCREENSHOTS
Insert a screenshot for each major window. Add the caption below each image.
Figure 1. Main window and navigation
Caption: MainFrame provides navigation to the Dashboard, Tickets, Technicians, and Reports screens.
Figure 2. Dashboard
Caption: Dashboard displays ticket totals, status statistics, priority statistics, technician workload, and recent tickets.
15

<!-- Page 16 -->
Figure 3. Ticket management screen
Caption: TicketPanel displays the ticket form, JTable, search field, and ticket filters.
Figure 4. Technician management screen
Caption: TechnicianPanel displays registered technicians and their assigned ticket counts.
16

<!-- Page 17 -->
Figure 5. Ticket workflow dialog
Caption: TicketWorkflowDialog is used for technician assignment, status
changes, and resolution notes.
Figure 6. Reports screen
Caption: ReportManager displays a selected ticket report and provides CSV export.
17

<!-- Page 18 -->
VIII. SAMPLE OUTPUT OR REPORT
Run the application with demo data and paste a screenshot or printed report
below.
Demo command:
java -cp out Main --demo
Expected demo totals:
Status Number of Tickets
------------------------------------------------ ---------------------------------------------------------------------------------------
Open 2
Assigned 1
In Progress 2
Pending 2
Resolved 3
Cancelled 1
Total 11
18

<!-- Page 19 -->
Sample report output:
Explain the output:
The dashboard shows the current condition of the help-desk system. It displays 11 total tickets, including Open,
Assigned, In Progress, Pending, Resolved, and Cancelled tickets. It also shows ticket priorities, technician
workload, resolution rate, and recently created tickets. This helps staff quickly identify unfinished tickets,
monitor technician assignments, and see which issues need attention.
The report screen displays all 11 tickets in a table. Each record includes the ticket ID, customer, issue, category,
priority, status, assigned technician, creation date, and resolution notes. This helps the help-desk staff review
ticket history, track progress, confirm resolved issues, identify unassigned tickets, and prepare information for
monitoring or future reporting.
19

<!-- Page 20 -->
IX. ROLES AND CONTRIBUTIONS OF EACH MEMBER
Member 1 : Keith Vincent Dacoma
Assigned area : Project Structure, Ticket Management, and Core Workflow
Contribution :
Established the initial project structure and model classes.
Developed the ticket model and ticket management features.
Developed the ticket form, JTable, searching, filtering, updating, and category management.
Worked on technician assignment and ticket workflow features.
Files:
- Ticket.java
- TicketManager.java
- TicketForm.java
- TicketPanel.java
- Technician.java
- TechnicianManager.java
- WorkflowManager.java
- TechnicianPanel.java
- TicketWorkflowDialog.java
Personal explanation for the defense :
I learned how to design the basic structure of a Java Swing application using separate model, manager, data, and GUI
packages. I can explain how the Ticket class stores ticket information using private fields, constructors, getters, setters,
enums, and validation. I can also explain how TicketManager handles ticket creation, searching, updating, category
management, and eligible deletion. In the GUI, I worked with Swing components such as JTextField, JComboBox,
JButton, JTable, and JOptionPane. I also learned how the ticket form and ticket table communicate with the manager
classes while keeping business rules outside the GUI.
20

<!-- Page 21 -->
Member 2: Geovan Candongo
Assigned area : Phase 5 , 6 & 7 — Dashboard and Reports
Developed Dashboard.java.
Developed ReportManager.java.
Developed Main .java
Tested dashboard statistics and ticket reports.
Tested CSV report export.
Personal explanation for the defense :
I worked on the dashboard, reports, and the application entry point. The dashboard displays ticket totals, status
counts, priority charts, technician workload, recent tickets, and the resolution rate. The report feature displays
ticket records based on the selected report type and allows the user to export the results as a CSV file. I can
explain how Main starts the application and loads demo data, how the dashboard gets its statistics from the
shared data, and how ReportManager prepares the report table and CSV export.
Member 3: Uriel Tipo
Assigned area : Phases 6 – 7 — Integration, Testing, and Bug Fixing
Integrated the application screens through MainFrame.java.
Connected all screens using the shared AppData object.
Tested navigation between Dashboard, Tickets, Technicians, and Reports.
Tested invalid inputs, workflow rules, CSV export, and application behavior.
Helped fix bugs and prepare the final demonstration.
Personal explanation for the defense :
I worked on integrating the application screens and checking that the different parts work together. MainFrame
connects the Dashboard, Tickets, Technicians, and Reports screens. The screens use the same AppData object
so that they work with the same ticket, technician, and category records. I can explain how the navigation works,
how the shared data is passed between the screens and managers, and how I checked the application by testing
navigation, invalid inputs, workflow rules, CSV export, and general application behavior.
All members should review and understand the complete ticket workflow.
21

<!-- Page 22 -->
X. TESTING SUMMARY
Checks recorded as completed in the project development notes:
[ X ] Create a valid ticket.
[ X ] Reject empty customer, title, description, or category fields.
[ X ] Search by ID, customer name, and issue title.
[ X ] Update an eligible ticket.
[ X ] Delete an unassigned Open ticket.
[ X ] Cancel a ticket and verify that its record remains.
[ X ] Register and update a technician.
[ X ] Assign an active technician.
[ X ] Reject a nonexistent or inactive technician.
[ X ] Test valid and invalid status changes.
[ X ] Reject resolving a ticket without resolution notes.
[ X ] Verify dashboard totals using demo data.
[ X ] Generate Open, Pending, In Progress, and Resolved reports.
[ X ] Export a report to CSV.
[ X ] Navigate through every application screen.
[ X ] Test invalid input without crashing the application.
Testing notes:
22

<!-- Page 23 -->
PROJECT RUBRIC
A. Programming Project: Group Score (60 points)
Criteria Exemplary (16 – 20 pts.) Proficient (11 – 15 pts.) Developing (0 – 10 pts.)
All required features work correctly.
Business processes and workflows Several features are
Functionality and
are properly implemented, Most features work, with minor missing or not working.
Business Logic
calculations and validations are errors or incomplete processes. Incorrect calculations or
(20 pts)
accurate, and reports display correct major workflow problems.
information.
Demonstrates proper application of
Poor application of OOP
OOP concepts, including classes, Demonstrates basic
concepts. Limited use of
Code Quality and objects, encapsulation, constructors, understanding of OOP concepts.
encapsulation, objects, and
OOP Implementation and methods. Uses ArrayList or Some code repetition, weak class
methods. Code is poorly
(20 pts) arrays appropriately. Code is organization, or minor
structured and difficult to
organized and readable, and objects implementation issues.
maintain.
interact effectively.
Complete, organized, and user-
friendly Java Swing interface. Interface is functional and Incomplete, confusing, or
GUI Design and
Proper use of components, clear understandable but has some poorly organized interface.
User Experience
navigation, readable information, layout, navigation, or usability Important GUI components
(20 pts)
and appropriate feedback issues. or screens are missing.
messages.
Optional Technical Enhancement: Database Integration
Performance Level Description Bonus Points
Database connection works properly; CRUD operations are functional; records
Exemplary 5
persist; database is correctly integrated with the Java application.
Database connection works, but some CRUD operations or data handling features
Proficient 3 – 4
have minor issues.
Database connection is established, but implementation is incomplete or has major
Developing 1 – 2
functional limitations.
Note: The absence of database integration will not result in any deduction from the regular project score.
B. Oral Presentation and Technical Defense: Individual Score (40 points)
Criteria Exemplary (16 – 20 pts.) Proficient (11 – 15 pts.) Developing (0 – 10 pts.)
Clearly explains the system's purpose,
workflow, classes, objects, methods, Understands the basic system
Technical Cannot adequately explain
use of ArrayList or arrays, exception and OOP concepts but has
Understanding and the system, code structure,
handling, and application of OOP difficulty explaining some
Explanation or OOP concepts. Gives
concepts. Demonstrates strong technical details. Answers most
(20 pts) vague or incorrect answers.
understanding and answers technical questions adequately.
questions accurately.
Demonstrates assigned features Demonstrates the assigned Unable to demonstrate
Live Demonstration smoothly and confidently. Explains features with minor difficulties. assigned features properly.
and Delivery personal contributions clearly, Presentation is understandable Poor explanation, unclear
(20 pts) communicates effectively, and but shows some hesitation or delivery, or cannot explain
manages presentation time well. dependence on notes. personal contributions.
23

<!-- Page 24 -->
FINAL PROJECT EVALUATION SHEET
Course: CS/IT OOPROG21
Team Name:
System Title:
Members: 1. 2. 3.
Date: Section/Schedule:
A PROGRAMMING PROJECT: GROUP SCORE (60 POINTS)
Criteria Maximum Points Score
Functionality and Business Logic 20
Code Quality and OOP Implementation 20
GUI Design and User Experience 20
TOTAL 60
Group Evaluation Points
Regular Programming Project Score 60
Optional Database Integration Bonus +5
B ORAL PRESENTATION AND TECHNICAL DEFENSE: INDIVIDUAL SCORE (40 POINTS)
Student Technical Demonstration and Total (40)
Understanding (20) Delivery (20)
Comments / Recommendations:
Evaluator ’ s Name and Signature:
24

<!-- Page 25 -->
AI USAGE DECLARATION FORM
If no AI tools were used, write "None" in the appropriate fields. All information must be accurate and complete.
Information Student/Group Response
Team Name
System Title
AI Tools Used
Purpose of AI Usage
Parts of the Project Assisted by AI
Estimated Percentage of AI-Generated Java Source Code
Modifications and Verification Performed
Declaration:
We certify that the information provided above is accurate. We understand that we are responsible for all submitted code
and project content, including AI-assisted or AI-generated outputs. We are prepared to explain and demonstrate the
functionality and implementation of our project.
Group Members' Names and Signatures:
1.
2.
3.
25

