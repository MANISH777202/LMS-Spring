# Product Requirements Document (PRD)
## Library Management System

**Version:** 1.0
**Tech Stack:** Java, Spring Boot, MySQL
**Complexity Level:** Simple / Core Features Only (no advanced topics like microservices, Kafka, caching layers, etc.)

---

## 1. Overview

### 1.1 Purpose
The Library Management System (LMS) is a web-based application that helps librarians manage books, members, and borrowing/returning activities. It replaces manual record-keeping with a simple, reliable digital system.

### 1.2 Goals
- Track all books and their availability.
- Manage library members and their borrowing history.
- Record book issue and return transactions.
- Calculate fines for overdue books.
- Provide basic search and reporting.

### 1.3 Out of Scope (Non-Goals)
- No mobile app (web only).
- No third-party payment gateway integration.
- No microservices, message queues, or caching (Redis, Kafka, etc.).
- No authentication/login system — application is open-access for this version.
- No AI-based recommendations.

---

## 2. User Roles

*Note: Roles below describe intended usage/permissions at the application logic level. Since authentication is out of scope for this version, there is no login screen enforcing these roles — this can be added later if needed.*

| Role | Description | Key Permissions |
|---|---|---|
| **Admin/Librarian** | Manages the library | Add/edit/delete books, members, view all transactions, generate reports |
| **Member** | Library user | Search books, view own borrowing history, view fines |

---

## 3. Functional Requirements

### 3.1 Book Management
- FR1: Librarian can add a new book (title, author, ISBN, publisher, category, total copies).
- FR2: Librarian can edit/update book details.
- FR3: Librarian can delete a book (if no active loans exist).
- FR4: System tracks total copies vs. available copies.
- FR5: Members and librarians can search books by title, author, category, or ISBN.

### 3.2 Member Management
- FR6: Librarian can register a new member (name, email, phone, address).
- FR7: Librarian can update/deactivate a member.
- FR8: Each member has a unique membership ID.

### 3.3 Book Issue (Borrowing)
- FR9: Librarian can issue a book to a member if a copy is available.
- FR10: System records issue date and calculates due date (default: 14 days).
- FR11: A member cannot borrow more than a configurable max limit (e.g., 3 books) at a time.
- FR12: System decreases available copy count on issue.

### 3.4 Book Return
- FR13: Librarian can process a book return.
- FR14: System calculates fine if returned after due date (e.g., ₹5/day).
- FR15: System increases available copy count on return.

### 3.5 Fine Management
- FR16: System auto-calculates fine based on overdue days.
- FR17: Librarian can mark fine as paid.

### 3.7 Reports (Basic)
- FR20: List of currently issued books.
- FR21: List of overdue books.
- FR22: List of members with pending fines.

---

## 4. Non-Functional Requirements

| Category | Requirement |
|---|---|
| Performance | Should handle up to ~1000 books and ~500 members smoothly |
| Usability | Simple, clean UI (Thymeleaf or basic REST + simple frontend) |
| Security | Basic input validation; no login/authentication in this version |
| Maintainability | Layered architecture (Controller → Service → Repository) |
| Portability | Runs on any system with Java 17+ and MySQL 8+ |
| Availability | Single instance deployment; no HA needed |

---

## 5. System Architecture

**Pattern:** Standard 3-layer Spring Boot architecture

```
Client (Browser / Postman)
        |
Controller Layer (REST Controllers)
        |
Service Layer (Business Logic)
        |
Repository Layer (Spring Data JPA)
        |
MySQL Database
```

- **Framework:** Spring Boot (Spring Web, Spring Data JPA)
- **ORM:** Hibernate (via Spring Data JPA)
- **Database:** MySQL
- **Build Tool:** Maven
- **Frontend (optional simple option):** Thymeleaf templates or a simple HTML/JS/Bootstrap frontend consuming REST APIs

---

## 6. Database Design (Normalized to 3NF)

### 6.1 Design Principles Applied
- **1NF:** All columns hold atomic values; no repeating groups.
- **2NF:** No partial dependency — every non-key column depends on the whole primary key (all tables use single-column surrogate keys, so this is naturally satisfied).
- **3NF:** No transitive dependency — e.g., author details are separated from books, category is separated into its own table, so non-key attributes depend only on the primary key.

### 6.2 Entity List
1. **Author** — stores author details separately (avoids repeating author info per book)
2. **Category** — stores genre/category separately
3. **Publisher** — stores publisher details separately
4. **Book** — core book info, references Author, Category, Publisher
5. **Member** — library member info
6. **BookIssue** — transaction table for issue/return records
7. **Fine** — fine details linked to a BookIssue

### 6.3 Table Schemas

**Author**
| Column | Type | Constraint |
|---|---|---|
| author_id | INT | PK, AUTO_INCREMENT |
| name | VARCHAR(100) | NOT NULL |
| bio | TEXT | NULLABLE |

**Category**
| Column | Type | Constraint |
|---|---|---|
| category_id | INT | PK, AUTO_INCREMENT |
| category_name | VARCHAR(50) | NOT NULL, UNIQUE |

**Publisher**
| Column | Type | Constraint |
|---|---|---|
| publisher_id | INT | PK, AUTO_INCREMENT |
| publisher_name | VARCHAR(100) | NOT NULL |
| address | VARCHAR(255) | NULLABLE |

**Book**
| Column | Type | Constraint |
|---|---|---|
| book_id | INT | PK, AUTO_INCREMENT |
| title | VARCHAR(150) | NOT NULL |
| isbn | VARCHAR(20) | UNIQUE, NOT NULL |
| author_id | INT | FK → Author(author_id) |
| category_id | INT | FK → Category(category_id) |
| publisher_id | INT | FK → Publisher(publisher_id) |
| total_copies | INT | NOT NULL, DEFAULT 1 |
| available_copies | INT | NOT NULL |

**Member**
| Column | Type | Constraint |
|---|---|---|
| member_id | INT | PK, AUTO_INCREMENT |
| name | VARCHAR(100) | NOT NULL |
| email | VARCHAR(100) | UNIQUE, NOT NULL |
| phone | VARCHAR(15) | NOT NULL |
| address | VARCHAR(255) | NULLABLE |
| status | ENUM('ACTIVE','INACTIVE') | DEFAULT 'ACTIVE' |

**BookIssue (Transaction table)**
| Column | Type | Constraint |
|---|---|---|
| issue_id | INT | PK, AUTO_INCREMENT |
| book_id | INT | FK → Book(book_id) |
| member_id | INT | FK → Member(member_id) |
| issue_date | DATE | NOT NULL |
| due_date | DATE | NOT NULL |
| return_date | DATE | NULLABLE |
| status | ENUM('ISSUED','RETURNED') | DEFAULT 'ISSUED' |

**Fine**
| Column | Type | Constraint |
|---|---|---|
| fine_id | INT | PK, AUTO_INCREMENT |
| issue_id | INT | FK → BookIssue(issue_id) |
| amount | DECIMAL(8,2) | NOT NULL |
| paid | BOOLEAN | DEFAULT FALSE |
| paid_date | DATE | NULLABLE |

### 6.4 Relationships (ER Summary)
- Author (1) — (M) Book
- Category (1) — (M) Book
- Publisher (1) — (M) Book
- Member (1) — (M) BookIssue
- Book (1) — (M) BookIssue
- BookIssue (1) — (1) Fine

This design avoids redundancy (e.g., author/category/publisher info is not repeated in every book row) and keeps update anomalies to a minimum, satisfying 3NF.

---

## 7. REST API Endpoints (Sample)

| Method | Endpoint | Description |
|---|---|---|
| GET | /api/books | List/search books |
| POST | /api/books | Add new book |
| PUT | /api/books/{id} | Update book |
| DELETE | /api/books/{id} | Delete book |
| POST | /api/members | Register member |
| GET | /api/members/{id} | Get member details |
| POST | /api/issues | Issue a book |
| PUT | /api/issues/{id}/return | Return a book |
| GET | /api/issues/overdue | List overdue books |
| GET | /api/fines/{memberId} | View member fines |

---

## 8. Tech Stack Summary

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.x |
| Data Access | Spring Data JPA (Hibernate) |
| Database | MySQL 8.x |
| Build Tool | Maven |
| API Testing | Postman |
| Frontend (optional) | Thymeleaf or simple HTML/CSS/JS |

---

## 9. Assumptions & Constraints
- Single library branch (no multi-branch support).
- Fine rate and max borrow limit are simple configurable constants (application.properties), not dynamic admin-configurable settings.
- No email/SMS notifications for due dates (can be a future enhancement).
- No advanced topics: no caching, no message queues, no microservices, no Docker/Kubernetes required for MVP.

---

## 10. Future Enhancements (Not in MVP)
- Login/authentication system with role-based access.
- Email/SMS reminders for due dates.
- Book reservation queue.
- Fine payment via online gateway.
- Admin dashboard with charts/analytics.
- Multi-branch library support.

---

## 11. Success Criteria
- Librarian can perform all CRUD operations on books and members without errors.
- Issue/return flow correctly updates available copies and calculates fines.
- Database maintains referential integrity with no duplicate/redundant data (verified against 3NF).
- System runs locally with Spring Boot + MySQL without requiring any advanced infrastructure.
