# Library Management System (JDBC + MySQL)

A clean Java console application that manages books, users, and borrowing transactions using **JDBC** and **MySQL**.

## Task Coverage

This project fully covers the requested Level 3 Task 1 requirements:

- Connect Java with MySQL using JDBC
- Create and use the required tables:
  - `books`
  - `users`
  - `transactions`
- Implement core features:
  - Add book
  - Borrow book
  - Return book
  - View books
- Handle database connection and SQL operation errors
- Apply CRUD operations (Create/Read/Update/Delete)

## Technology Stack

- Java 17
- JDBC (`mysql-connector-j`)
- MySQL
- Maven

## Clean OOP Architecture

The project is split into clear layers:

- `config`  
  Reads database settings from environment variables.
- `db`  
  Manages JDBC connection and automatic database/table initialization.
- `model`  
  Contains domain models (`Book`, `LibraryUser`, `BorrowTransaction`) and operation response model.
- `dao`  
  Handles SQL CRUD operations for each entity.
- `service`  
  Contains business logic and transaction-safe borrow/return workflows.
- `ui`  
  Console menu and user input handling.

## Database Schema

The app initializes these tables automatically on startup:

### `books`
- `id` (PK, auto increment)
- `title`
- `author`
- `isbn` (UNIQUE)
- `total_copies`
- `available_copies`
- `created_at`

### `users`
- `id` (PK, auto increment)
- `full_name`
- `email` (UNIQUE)
- `created_at`

### `transactions`
- `id` (PK, auto increment)
- `book_id` (FK -> `books.id`)
- `user_id` (FK -> `users.id`)
- `borrow_date`
- `return_date`
- `status` (`BORROWED` / `RETURNED`)

## Environment Variables

You can configure the database with:

- `LIB_DB_HOST` (default: `localhost`)
- `LIB_DB_PORT` (default: `3306`)
- `LIB_DB_NAME` (default: `library_management`)
- `LIB_DB_USER` (default: `root`)
- `LIB_DB_PASSWORD` (default: empty)
- `LIB_DB_URL` (optional full JDBC URL override)

Compatibility fallback (for existing setup):

- `POS_DB_USER`
- `POS_DB_PASS`

## How to Run

### Option 1: IntelliJ IDEA

1. Open project in IntelliJ.
2. Ensure JDK 17 is selected.
3. Set environment variables in Run Configuration (if needed).
4. Run `com.library.Main`.

### Option 2: Maven

```bash
mvn clean compile
mvn exec:java
```

## Console Menu

When the application starts, it provides:

1. Add Book
2. Borrow Book
3. Return Book
4. View Books
5. Add User
6. View Users
7. Delete Book (CRUD)
0. Exit

## Business Rules

- You cannot borrow a book if no copies are available.
- Borrow/Return are wrapped in JDBC transactions to keep data consistent.
- Deleting a book with related transactions is blocked by foreign key constraints.

## Error Handling

The application handles:

- Invalid input (non-numeric IDs, empty text fields)
- Duplicate ISBN/email violations
- Database connection failures (wrong user/password, DB offline)
- SQL transaction failures with rollback

## Project Status

- Code compiles successfully with Java 17.
- Core functionalities are implemented and ready for demonstration/submission.
