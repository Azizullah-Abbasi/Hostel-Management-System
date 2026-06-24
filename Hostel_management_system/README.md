<div align="center">

# 🏨 Hostel Management System

**A database-driven desktop application for end-to-end hostel operations**

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge\&logo=openjdk\&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge\&logo=mysql\&logoColor=white)
![JDBC](https://img.shields.io/badge/JDBC-Connector-blue?style=for-the-badge)
![Swing](https://img.shields.io/badge/Java%20Swing-GUI-orange?style=for-the-badge)

*Built as a DBMS Final Project · IBA Sukkur · 2026*

</div>

---

## 📌 Overview

Managing a hostel manually — tracking rooms, collecting fees, handling complaints, managing staff — is a logistical nightmare of spreadsheets and paper ledgers. The **Hostel Management System** replaces all of that with a single, integrated desktop application backed by a well-structured relational database.

From real-time room occupancy to automated fee generation and complaint tracking, everything lives in one place — and it all just works.

---

## ✨ Features

| Module                       | What It Does                                                                   |
| ---------------------------- | ------------------------------------------------------------------------------ |
| 📊 **Dashboard**             | Live stats — active students, room availability, pending fees, open complaints |
| 🧑‍🎓 **Student Management** | Register students, assign rooms, update profiles, track status                 |
| 🛏️ **Room Management**      | Color-coded occupancy view (green / yellow / red), real-time capacity tracking |
| 💳 **Fee Management**        | Generate monthly fees in bulk, mark payments, auto-generate receipt numbers    |
| 🔧 **Complaint Tracking**    | Log, prioritize, assign, and resolve complaints with full lifecycle status     |
| 👷 **Staff Management**      | Add/manage wardens, maintenance, security, and admin staff                     |

---

## 🛠️ Tech Stack

* **Language:** Java (OOP)
* **GUI Framework:** Java Swing
* **Database:** MySQL 8.0
* **Connectivity:** JDBC via MySQL Connector/J

---

## 🗄️ Database Design

The schema is built around **5 normalized tables** with full referential integrity:

```text
Room ──< Student ──< Fee
              └────< Complaint >── Staff
```

### Tables at a Glance

| Table       | Primary Key    | Key Relationships       |
| ----------- | -------------- | ----------------------- |
| `Room`      | `room_no`      | —                       |
| `Student`   | `student_id`   | → `Room(room_no)`       |
| `Staff`     | `staff_id`     | —                       |
| `Fee`       | `fee_id`       | → `Student(student_id)` |
| `Complaint` | `complaint_id` | → `Student`, → `Staff`  |

### 🔁 Triggers (Auto-magic Room Tracking)

Four database triggers keep room occupancy accurate with zero manual effort:

* **`after_student_insert`** — increments occupancy when a student is assigned a room
* **`after_student_update`** — adjusts occupancy on room reassignment
* **`after_student_delete`** — decrements occupancy when a student is removed
* **`before_fee_insert`** — auto-marks fees as `Overdue` if the due date has already passed

### ⚙️ Stored Procedures

```sql
CALL allocate_room(student_id, room_no);

CALL generate_monthly_fees('January', 2026, 15000.00, '2026-01-15');
```

### 👁️ Views

| View                        | Purpose                                                   |
| --------------------------- | --------------------------------------------------------- |
| `student_room_details`      | Joins student profiles with room info                     |
| `student_fee_summary`       | Aggregates paid, pending, and overdue amounts per student |
| `open_complaints_dashboard` | Shows all unresolved complaints with days elapsed         |

---

## 🚀 Getting Started

### Prerequisites

* Java JDK 11+
* MySQL 8.0+
* MySQL Connector/J (JDBC Driver)

### Setup

1. **Clone the repository**

```bash
git clone https://github.com/Azizullah-Abbasi/hostel-management-system.git
cd hostel-management-system
```

2. **Set up the database**

```bash
mysql -u root -p < schema.sql
```

3. **Configure the JDBC connection**

In `DBConnection.java`, update your credentials:

```java
String url  = "jdbc:mysql://localhost:3306/hostel_management";
String user = "your_mysql_username";
String pass = "your_mysql_password";
```

4. **Run the application**

```bash
javac -cp .;mysql-connector-j.jar *.java
java -cp .;mysql-connector-j.jar Main
```

---

## 📁 Project Structure

```text
hostel-management-system/
├── src/
│   ├── Main.java
│   ├── DBConnection.java
│   ├── Dashboard.java
│   ├── StudentManagement.java
│   ├── RoomManagement.java
│   ├── FeeManagement.java
│   ├── ComplaintManagement.java
│   └── StaffManagement.java
├── sql/
│   ├── schema.sql
│   └── sample_data.sql
└── README.md
```

---

## 🔍 Sample Queries

```sql
SELECT s.student_id, s.name, s.department, r.room_no, r.status
FROM Student s LEFT JOIN Room r ON s.room_no = r.room_no
WHERE s.status = 'Active';

SELECT fee_month, fee_year,
       SUM(CASE WHEN status='Paid' THEN amount ELSE 0 END) AS collected
FROM Fee GROUP BY fee_year, fee_month;

SELECT s.name, c.complaint_type, c.priority,
       DATEDIFF(NOW(), c.complaint_date) AS days_open
FROM Complaint c
JOIN Student s ON c.student_id = s.student_id
WHERE c.status IN ('Open', 'In Progress')
ORDER BY c.priority DESC, days_open DESC;
```

---

## ⚠️ Known Limitations

* Single-machine, local database only
* No user authentication
* Room capacity fixed at 3 students per room
* No PDF/Excel export functionality

---

## 🗺️ Roadmap

* [ ] Login system with role-based access (Warden / Admin)
* [ ] PDF & Excel report exports
* [ ] Analytics dashboard with charts
* [ ] Configurable room capacity per room type
* [ ] Web-based interface
* [ ] SMS/email notifications

---

## 👤 Author

**Azizullah Abbasi**
BS Computer Science · IBA Sukkur
*Course: Database Management Systems*

[![GitHub](https://img.shields.io/badge/GitHub-Follow-black?style=flat\&logo=github)](https://github.com/Azizullah-Abbasi)

---

<div align="center">

*If this project helped you, consider giving it a ⭐*

</div>
