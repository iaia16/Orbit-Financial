# Orbit Financial
**Banking Management System**

## Project Overview

**Orbit Financial** is a robust desktop banking application designed to simulate real-world financial operations. Built with **JavaFX** and **PostgreSQL**, it focuses on data integrity, security, and architectural best practices.

Unlike simple banking apps, Orbit Financial implements a strict **Double-Entry Bookkeeping** system. Every fund transfer is recorded as two distinct entries (Debit and Credit) within an atomic database transaction, ensuring that money is never lost or duplicated. The database is fully normalized up to the **Third Normal Form (3NF)**.

## Key Features

### Security & Access Control
* **Role-Based Access:** Distinct dashboards for **Admins** (Bank Management) and **Clients** (Personal Banking).
* **Secure Authentication:** Passwords are never stored in plain text. All credentials are hashed using **BCrypt**.
* **Account Freezing:** Admins can update user statuses to instantly prevent banned users from logging in.

### Core Banking Operations
* **Instant Transfers:** Send money between accounts using unique `RO...BTRL` IBANs.
* **Transaction History:** View a detailed log of all incoming (Credit) and outgoing (Debit) funds.
* **Account Management:** Clients can hold accounts with tracked balances.
* **Admin Tools:** View global bank reserves, manage users, and audit all system transactions.

## Technical Highlights

* **Transactional Integrity:** Uses `conn.setAutoCommit(false)` to treat transfers as atomic units. If a failure occurs, the entire transaction rolls back.
* **Concurrency Control:** Implements **Pessimistic Locking** (`SELECT ... FOR UPDATE`) to prevent race conditions during simultaneous transfers.
* **Data Precision:** Uses `BigDecimal` for all monetary calculations to avoid floating-point errors.
* **Architecture:** Follows the **MVC (Model-View-Controller)** pattern for clean code separation.
* **Database Design:** Features a normalized 4-table relational schema (`users`, `accounts`, `transactions`, `transaction_entries`).
---
## Technology Stack

* **Language:** Java 21
* **UI Framework:** JavaFX
* **Database:** PostgreSQL 16
* **Build Tool:** Maven

### Libraries
The project utilizes the following external dependencies:
* **BCrypt (`org.mindrot:jbcrypt`)**: Handles `BCrypt.hashpw()` and `checkpw()` for secure password management.
* **PostgreSQL JDBC Driver (`org.postgresql:postgresql`)**: The official database connector for executing SQL queries and managing transactions.
* **JavaFX Controls & FXML (`org.openjfx:javafx-controls` / `javafx-fxml`)**: Powers the UI components and separates design logic from application logic.
---
## Installation & Setup

### 1. Database Setup
1. Install **PostgreSQL** and create a new database named `oop_bank_project`.
2. Locate the `schema.sql` file in the root of this repository (or in the `sql` folder).
3. Run the script in pgAdmin to create the 4 necessary tables and generate the default seed data (users, accounts, and test transactions).

### 2. Application Configuration
The application connects to the database using the default PostgreSQL local credentials. If your local setup is different, update `src/com/bank/app/utils/DatabaseConnection.java`:
```java
public static final String DBNAME = "oop_bank_project";
private static final String DBURL = "jdbc:postgresql://localhost:5432/" + DBNAME;
private static final String USER = "postgres";
private static final String PASS = "postgres";
```
### 3. Running the App
**Via IDE:** Open the project in IntelliJ IDEA or Eclipse, let Maven resolve dependencies, and run Main.java.

**Via Terminal:** Run the following Maven command:

```bash
mvn clean javafx:run
```
---

## User Manual

### Default Login Credentials

| Role       | Username | Password |
|:-----------|:---------|:---------|
| **Admin**  | `admin`  | `admin`  |
| **Client** | `client` | `client` |

### How to use
1.  **Login:** Enter valid credentials. Banned users cannot enter.
2.  **Client Dashboard:**
    * Click **"Open New Account"** to generate a new IBAN.
    * Use the **"Transfer Money"** panel to send funds. Enter the receiver's full `RO...` account number.
3.  **Admin Dashboard:**
    * Use the **"System Users"** table to View, Ban, or Delete users.
    * Use the **"Create New Client"** form to register new users (Clients cannot register themselves).
---
## Screenshots
### Login Screen
![Login Screen](images/login.png)
### Client Dashboard
![Client Dashboard](images/client_dashboard.png)
### Admin - User Management
![ Admin - User Management](images/user_management.png)
### Admin - Global Transactions
![ Admin - Global Transactions](images/global_transactions.png)
---
