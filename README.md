# Library Management System (`PerpustakaanApp`)

A console-based (CLI) backend application built with **Java** and **PostgreSQL** to manage physical books, library members, borrowing/returning transactions, waiting lists, and library reports. Designed using a clean **Layered Architecture** (Model, Repository, Service) without external frameworks as a pure backend OOP & JDBC project.

---

## Key Features

- **Book Management**
  - Add new books (title, author, category, page count, price, stock).
  - View all books in the catalog.
  - Search books by title, author, or category (*case-insensitive*).
  - Update and delete book support in the service/repository layer.
- **Member Management**
  - Register new members with `REGULAR` or `PREMIUM` membership tiers.
  - Upgrade/downgrade membership tier and delete member support in the service/repository layer.
- **Borrowing & Returning Transactions**
  - Validates book availability, unpaid fines, and active borrowing limits per membership tier.
  - Automatic FIFO **Waiting List** registration when a book is out of stock, with automatic notification when a copy is returned.
  - Automatic due date and late fine calculation using `java.time.LocalDate` and `BigDecimal`.
- **Reports**
  - Top 3 most borrowed books.
  - Member ranking by total fines paid.
  - Stock status summary (total available copies vs. currently borrowed copies).

---

## Business Rules

| Membership Tier | Loan Duration | Max Concurrent Books |
|---|---|---|
| `REGULAR` | 7 days | 2 books |
| `PREMIUM` | 14 days | 5 books |

- **Late Fine**: **Rp2,000 / day** past the due date, paid directly upon returning the book.
- **Waiting List**: If book stock is `0`, the member is automatically added to a first-come-first-served queue. When a copy is returned, the first member in the queue is notified and removed from the waiting list.

---

## Tech Stack & Prerequisites

- **Java**: JDK 25 (configured in `pom.xml`)
- **Build Tool**: Apache Maven 3.9+
- **Database**: PostgreSQL
- **Dependencies**:
  - `org.postgresql:postgresql:42.7.12` (PostgreSQL JDBC Driver)
  - `junit:junit:4.13.2` (Unit Testing)

---

## Project Structure

```text
perpustakaan-app/
├── docs/
│   ├── class-diagram.md        # Class design & layered architecture
│   ├── database-design.md      # PostgreSQL tables & relationships
│   ├── flowchart.md            # Borrow & return workflow diagrams
│   └── requirement.md          # Functional requirements specification
├── sql/
│   └── schema.sql              # PostgreSQL DDL schema script
├── src/
│   ├── main/java/com/farrel/perpustakaan/
│   │   ├── App.java            # Database connection test utility
│   │   ├── Main.java           # Main CLI menu entry point
│   │   ├── exceptions/         # Custom checked exceptions
│   │   ├── model/              # Domain entities & enums (Buku, Anggota, Peminjaman, WaitingList)
│   │   ├── repository/         # Repository interfaces & PostgreSQL JDBC implementations
│   │   └── service/            # Business logic & reporting services
│   └── test/java/com/farrel/perpustakaan/
│       ├── AppTest.java
│       └── PeminjamanServiceTest.java
├── config.properties.example   # Database configuration template
└── pom.xml                     # Maven configuration
```

---

## Getting Started

### 1. Set Up PostgreSQL Database
Create a new database in PostgreSQL (e.g., `perpustakaan`) and execute the schema script:

```bash
createdb perpustakaan
psql -U postgres -d perpustakaan -f sql/schema.sql
```

### 2. Configure Database Credentials
Copy `config.properties.example` to `config.properties` in the project root (`config.properties` is ignored by Git):

```bash
cp config.properties.example config.properties
```

Update `config.properties` with your PostgreSQL credentials:

```properties
db.url=jdbc:postgresql://localhost:5432/perpustakaan
db.user=postgres
db.password=your_password
```

### 3. Build & Run

Compile the project and run unit tests:

```bash
mvn test
```

Copy dependencies and run the main CLI application (`Main`):

```bash
mvn compile dependency:copy-dependencies
java -cp "target/classes:target/dependency/*" com.farrel.perpustakaan.Main
```

> **Note (Windows PowerShell/CMD):** Replace `:` with `;` in `-cp`, for example:
> `java -cp "target/classes;target/dependency/*" com.farrel.perpustakaan.Main`

To test the database connection only:

```bash
java -cp "target/classes:target/dependency/*" com.farrel.perpustakaan.App
```

---

## Design Documentation

Detailed system planning documents are available in the `docs/` directory:
- [Requirements](docs/requirement.md)
- [Class Diagram](docs/class-diagram.md)
- [Database Design](docs/database-design.md)
- [Flowchart](docs/flowchart.md)
