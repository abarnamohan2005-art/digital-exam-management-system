# Digital Examination Registration and Management System

A full-stack Java Spring Boot web application for managing college examinations, student registrations, department-wise timetables, automated hall ticket PDF generation, and targeted in-app student notifications.

## Technology Stack

- **Backend:** Java 21, Spring Boot 3.3.4, Spring MVC, Spring Data JPA, Hibernate, Spring Security (BCrypt)
- **Frontend:** HTML5, CSS3, Bootstrap 5, JavaScript, Thymeleaf
- **Database:** H2 In-Memory Database
- **PDF Generation:** OpenPDF (`com.github.librepdf:openpdf`)
- **Build Tool:** Apache Maven

## How to Run the Application

```bash
cd digital-exam-management-system
mvn spring-boot:run
```

Once started, access:
- **Application URL:** http://localhost:8080
- **H2 Database Console:** http://localhost:8080/h2-console

## H2 Database Configuration

Configured in `src/main/resources/application.properties` (persistent file-based H2 database with `ddl-auto=update` so all student accounts, registrations, hall tickets, timetables, and notifications persist across restarts):
- **JDBC URL:** `jdbc:h2:file:./data/examdb`
- **Driver:** `org.h2.Driver`
- **Username:** `sa`
- **Password:** *(empty)*
- **DDL Mode:** `update`

> Automated tests run against an isolated in-memory test database (`src/test/resources/application.properties`) so the live `./data/examdb` file is never modified during testing.

## Demo Credentials

### Admin Account
- **Username:** `admin` (or `admin@college.edu`)
- **Password:** `admin123`

### Student Accounts (All Sample Students Use Password: `student123`)

| Username | Register Number | Name | Department | Semester |
|---|---|---|---|---|
| `student` | `IT2024001` | Abarna Devi | Information Technology (IT) | 5 |
| `it2024002` | `IT2024002` | Arjun Krishnan | Information Technology (IT) | 5 |
| `it2024003` | `IT2024003` | Divya Bharathi | Information Technology (IT) | 5 |
| `cse2024001` | `CSE2024001` | Karthik Subramanian | Computer Science Engineering (CSE) | 5 |
| `cse2024002` | `CSE2024002` | Priya Dharshini | Computer Science Engineering (CSE) | 5 |
| `ece2024001` | `ECE2024001` | Surya Narayanan | Electronics & Communication (ECE) | 5 |
| `ece2024002` | `ECE2024002` | Nivetha Shree | Electronics & Communication (ECE) | 5 |
| `eee2024001` | `EEE2024001` | Vigneshwaran M | Electrical & Electronics (EEE) | 5 |
| `mech2024001` | `MECH2024001` | Harishankar R | Mechanical Engineering (MECH) | 5 |
| `civil2024001` | `CIVIL2024001` | Keerthana V | Civil Engineering (CIVIL) | 5 |
| `it2025001` | `IT2025001` | Sanjay Kumar | Information Technology (IT) | 3 |
| `cse2025001` | `CSE2025001` | Monisha S | Computer Science Engineering (CSE) | 3 |

*(Note: Students can sign in using either their **Username** or **Register Number**.)*

## Key Features

- **Role-Based Portals:** Secure Spring Security authentication with separate Admin and Student dashboards.
- **Full CRUD Management:** Students, Departments, Subjects, and Examinations.
- **Exam Registration Workflow:** Students register for eligible department/semester subjects within active windows; Admins approve or reject with remarks.
- **Timetable Publishing & Notifications:** Admin publishes department- and semester-wise timetables, automatically delivering notifications to eligible students and enabling PDF downloads.
- **Hall Ticket Generation:** Individual and bulk hall ticket generation for approved registrations, publishing controls, printable preview, and OpenPDF download.
- **Centralized Notification System:** Targets all students, specific departments, semesters, or individuals with per-student read/unread tracking (`StudentNotification`).
