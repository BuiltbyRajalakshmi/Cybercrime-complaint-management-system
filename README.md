# 🛡️ Cyber Crime Complaint Management System

A desktop application for filing, assigning, and tracking cyber crime complaints, built with **Java Swing**, **JDBC**, and **MySQL**. It supports three roles — Citizen, Investigator, and Admin — and keeps a permanent audit trail of every status change.

![Java](https://img.shields.io/badge/Java-8%2B-orange?logo=openjdk)
![MySQL](https://img.shields.io/badge/MySQL-5.7%2B%20%7C%208.x-blue?logo=mysql&logoColor=white)
![UI](https://img.shields.io/badge/UI-Swing-lightgrey)

---

## ✨ Features

| Role | What they can do |
|------|------------------|
| **Citizen** | Self-register, log in, file complaints, track status, view the full investigation history |
| **Investigator** | See only complaints assigned to them, update status, add mandatory remarks |
| **Admin** | View all complaints, assign investigators, create investigator accounts, see a live status dashboard |

**Supported complaint types:** Phishing, Online Financial Fraud, Identity Theft, Hacking / Unauthorized Access, Cyberbullying / Harassment, Ransomware, Social Media Impersonation, Online Job Fraud, Data Breach, Other.

**Complaint lifecycle:** `PENDING → ASSIGNED → UNDER_INVESTIGATION → RESOLVED / CLOSED / REJECTED`

---

## 🧰 Tech Stack

- **Language:** Java (Swing for the UI)
- **Database:** MySQL 5.7+ / 8.x
- **Connectivity:** JDBC with MySQL Connector/J
- **IDE:** Eclipse (any Java IDE works)

---

## 📁 Project Structure

```
CyberCrimeComplaintSystem/
├── database/
│   └── schema.sql                 # Creates DB, tables, and seed accounts
├── lib/                           # Place mysql-connector-j jar here
└── src/com/cybercrime/
    ├── Main.java                  # Application entry point
    ├── model/                     # User, Complaint, ComplaintUpdate, Role, ComplaintStatus, Priority
    ├── dao/                       # UserDAO, ComplaintDAO (all SQL lives here)
    ├── util/                      # DBConnection, PasswordUtil
    └── ui/                        # Login, Register, Citizen/Admin/Investigator dashboards, dialogs
```

---

## 🚀 Getting Started

### Prerequisites
- JDK 8 or later
- MySQL Server (5.7+ or 8.x) running locally
- [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) jar

### 1. Clone the repository
```bash
git clone https://github.com/BuiltbyRajalakshmi/Cybercrime-complaint-management-system.git
cd Cybercrime-complaint-management-system
```

### 2. Set up the database
Run the script in MySQL Workbench or the CLI:
```bash
mysql -u root -p < database/schema.sql
```
> ⚠️ The script starts with `DROP DATABASE IF EXISTS cybercrime_db;` — it will wipe any existing database with that name.

### 3. Add the JDBC driver
Download `mysql-connector-j-x.x.x.jar` and place it in the `lib/` folder.

### 4. Configure the database connection
Edit `src/com/cybercrime/util/DBConnection.java`:
```java
private static final String DB_URL = "jdbc:mysql://localhost:3306/cybercrime_db?useSSL=false&serverTimezone=UTC";
private static final String DB_USER = "root";
private static final String DB_PASSWORD = "your_mysql_password";
```
> 🔒 Don't commit your real password to GitHub. Keep the placeholder in the repo and change it only locally.

### 5. Run

**In Eclipse:**
1. *File → New → Java Project*, name it `CyberCrimeComplaintSystem`, untick *Use default location*, and point to this folder.
2. *Right-click project → Build Path → Configure Build Path → Libraries → Add JARs*, and select the connector jar from `lib/`.
3. Right-click `Main.java` → *Run As → Java Application*.

**From the command line (Linux/macOS):**
```bash
mkdir -p out
javac -cp "lib/*" -d out $(find src -name "*.java")
java -cp "out:lib/*" com.cybercrime.Main
```
On Windows, use `;` instead of `:` in the classpath, and compile with `javac -cp "lib/*" -d out src\com\cybercrime\*.java src\com\cybercrime\*\*.java`.

---

## 🔑 Default Login Credentials

Created by `schema.sql` for testing:

| Role | Email | Password |
|------|-------|----------|
| Admin | `admin@cybercell.gov.in` | `Admin@123` |
| Investigator | `investigator@cybercell.gov.in` | `Invest@123` |

Citizens register themselves from the login screen. **Change these passwords before any real use.**

---

## 🔄 How It Works

- **Citizen:** Register → Login → *File New Complaint* (crime type, title, description, incident date, location, evidence notes). The complaint starts as `PENDING`. Double-click a complaint to see details and the investigation history.
- **Admin:** *All Complaints* tab → select a complaint → *Assign Investigator* (status becomes `ASSIGNED`). The *Investigators* tab creates new investigator accounts, and *Dashboard Stats* shows live counts per status.
- **Investigator:** Sees only assigned complaints → opens one → chooses a new status and writes a remark. The change is saved to the audit trail visible to the citizen and admin.

---

## 📐 Business Rules

- Citizens cannot assign investigators or change complaint status.
- Every status change requires a remark and is logged permanently in `complaint_updates`.
- Assigning an investigator moves the status from `PENDING` to `ASSIGNED` and timestamps it.
- `RESOLVED`, `CLOSED`, or `REJECTED` automatically sets `closed_date`.
- Passwords are stored as SHA-256 hashes, never as plain text.
- Duplicate emails are rejected by both a `UNIQUE` constraint and an application-level check.

---

## 🗄️ Database Schema

| Table | Purpose |
|-------|---------|
| `users` | All accounts (Citizen, Investigator, Admin) with role and active flag |
| `complaints` | One row per complaint, with status, priority, and assigned investigator |
| `complaint_updates` | Audit log of every status change and remark |

---

## ⚠️ Known Limitations

- Passwords use unsalted SHA-256, which is fine for a demo or academic project but not for production. Use BCrypt or Argon2 for real deployments.
- DB credentials are hardcoded in `DBConnection.java`. Consider environment variables or a config file.
- Evidence is stored as text notes only; there is no file upload.

---

## 🔮 Future Improvements

- Real evidence file uploads
- Email/SMS notifications on status change
- Charts on the stats tab (e.g., JFreeChart)
- Password reset via OTP
- Web version (JSP/Servlet) reusing the `dao` and `model` packages

---

## 📄 License

Add a license of your choice (e.g., [MIT](https://choosealicense.com/licenses/mit/)).

## 👤 Author

**Rajalakshmi** — [GitHub](https://github.com/BuiltbyRajalakshmi)
