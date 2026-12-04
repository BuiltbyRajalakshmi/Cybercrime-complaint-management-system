# Cyber Crime Complaint Management System
Java (Swing + JDBC) + MySQL — built to run inside Eclipse.

## Roles
- **Citizen** – self-registers, files complaints, tracks status and investigation history.
- **Investigator** – created only by Admin, views complaints assigned to them, updates status and adds remarks.
- **Admin** – views/manages all complaints, assigns investigators, creates investigator accounts, sees a status dashboard.

## Folder structure
```
CyberCrimeComplaintSystem/
 ├─ database/schema.sql        <- run this in MySQL first
 ├─ lib/                       <- put mysql-connector-j-x.x.x.jar here
 └─ src/com/cybercrime/
     ├─ Main.java
     ├─ model/                 (User, Complaint, ComplaintUpdate, enums)
     ├─ dao/                   (UserDAO, ComplaintDAO – all SQL lives here)
     ├─ util/                  (DBConnection, PasswordUtil)
     └─ ui/                    (Swing screens: Login, Register, Citizen/Admin/Investigator dashboards, dialogs)
```

## Step 1 — Create the database
1. Open MySQL Workbench (or the `mysql` command line) and make sure your MySQL server is running.
2. Run the whole script in `database/schema.sql`. It will:
   - Create the `cybercrime_db` database
   - Create the `users`, `complaints`, and `complaint_updates` tables
   - Insert a default **Admin** login: `admin@cybercell.gov.in` / `Admin@123`
   - Insert a sample **Investigator** login: `investigator@cybercell.gov.in` / `Invest@123`

## Step 2 — Download the MySQL JDBC driver
1. Download `mysql-connector-j-9.x.x.jar` (also called "MySQL Connector/J") from the official MySQL site.
2. Put the jar file inside the `lib/` folder of this project.

## Step 3 — Import into Eclipse
1. Eclipse → File → New → Java Project → name it `CyberCrimeComplaintSystem`, untick "use default location" and point it at this folder (or just copy the `src` folder's contents into a new project's `src` folder).
2. Right-click the project → Build Path → Configure Build Path → Libraries → Add JARs / Add External JARs → select the mysql-connector jar from `lib/`.
3. Open `src/com/cybercrime/util/DBConnection.java` and edit these three lines to match your local MySQL setup:
   ```java
   private static final String DB_URL = "jdbc:mysql://localhost:3306/cybercrime_db?useSSL=false&serverTimezone=UTC";
   private static final String DB_USER = "root";
   private static final String DB_PASSWORD = "your_mysql_password";
   ```
4. Right-click `Main.java` → Run As → Java Application.

## How the system works
- **Citizen flow**: Register → Login → "File New Complaint" → fill crime type, title, description, incident date, location, evidence notes → submit. The complaint starts with status `PENDING`. Citizens can double-click any complaint to see full details and the investigation history log, but cannot edit status themselves.
- **Admin flow**: Login with the seeded Admin account → "All Complaints" tab shows every complaint in the system → select one and click "Assign Investigator" to pick from active investigators (status becomes `ASSIGNED`) → "Investigators" tab lets the Admin create new investigator accounts → "Dashboard Stats" tab shows a live count of complaints per status.
- **Investigator flow**: Login with credentials given by Admin → sees only complaints assigned to them → double-click a complaint to view full details, then choose a new status (`UNDER_INVESTIGATION`, `RESOLVED`, `CLOSED`, `REJECTED`, etc.) and write a mandatory remark — this is saved permanently in the `complaint_updates` audit trail, which the citizen and admin can also see.

## Business rules enforced in code
- A citizen cannot self-assign an investigator or change a complaint's status — only Admin/Investigator screens expose those actions.
- Every status change is required to include a remark and is permanently logged in `complaint_updates` (full audit trail, nothing is overwritten).
- Assigning an investigator automatically advances status from `PENDING` to `ASSIGNED` and timestamps it.
- Marking a complaint `RESOLVED`, `CLOSED`, or `REJECTED` automatically timestamps `closed_date`.
- Passwords are never stored in plain text — they are SHA-256 hashed in `PasswordUtil.java` before being saved or compared.
- Duplicate citizen/investigator emails are rejected at the database+code level (UNIQUE constraint + an application-level check).

## Extending this project
Ideas if you need to expand it for a college submission: add file upload for real evidence (store path + copy file into an `evidence/` folder), add email/SMS notifications on status change, add a JFreeChart pie chart on the stats tab, add password reset via OTP, or convert the UI to a JSP/Servlet web app reusing the same `dao` and `model` packages (they have zero dependency on Swing).
