package com.library.service;

import com.library.dao.BookDao;
import com.library.dao.TransactionDao;
import com.library.dao.UserDao;
import com.library.db.DatabaseConnection;
import com.library.model.Book;
import com.library.model.LibraryUser;
import com.library.model.OperationResult;

import java.sql.Connection;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.SQLException;
import java.util.List;

public class LibraryService {
    private final BookDao bookDao;
    private final UserDao userDao;
    private final TransactionDao transactionDao;

    public LibraryService() {
        this.bookDao = new BookDao();
        this.userDao = new UserDao();
        this.transactionDao = new TransactionDao();
    }

    public OperationResult addBook(String title, String author, String isbn, int copies) {
        if (title == null || title.isBlank() || author == null || author.isBlank() || isbn == null || isbn.isBlank()) {
            return OperationResult.failure("Title, author, and ISBN are required.");
        }
        if (copies <= 0) {
            return OperationResult.failure("Copies must be greater than 0.");
        }

        Book book = new Book(title.trim(), author.trim(), isbn.trim(), copies, copies);

        try {
            int newId = bookDao.addBook(book);
            if (newId > 0) {
                return OperationResult.success("Book added successfully with ID: " + newId);
            }
            return OperationResult.failure("Could not add book.");
        } catch (SQLIntegrityConstraintViolationException exception) {
            return OperationResult.failure("ISBN already exists. Please enter a unique ISBN.");
        } catch (SQLException exception) {
            return OperationResult.failure("Failed to add book: " + exception.getMessage());
        }
    }

    public OperationResult addUser(String fullName, String email) {
        if (fullName == null || fullName.isBlank() || email == null || email.isBlank()) {
            return OperationResult.failure("Name and email are required.");
        }

        LibraryUser user = new LibraryUser(fullName.trim(), email.trim());

        try {
            int newId = userDao.addUser(user);
            if (newId > 0) {
                return OperationResult.success("User added successfully with ID: " + newId);
            }
            return OperationResult.failure("Could not add user.");
        } catch (SQLIntegrityConstraintViolationException exception) {
            return OperationResult.failure("Email already exists. Please enter a unique email.");
        } catch (SQLException exception) {
            return OperationResult.failure("Failed to add user: " + exception.getMessage());
        }
    }

    public OperationResult borrowBook(int bookId, int userId) {
        if (bookId <= 0 || userId <= 0) {
            return OperationResult.failure("Book ID and User ID must be greater than 0.");
        }

        try (Connection connection = DatabaseConnection.getDatabaseConnection()) {
            // Borrow operation must be atomic.
            connection.setAutoCommit(false);

            try {
                if (!userDao.userExists(userId, connection)) {
                    connection.rollback();
                    return OperationResult.failure("User not found.");
                }

                if (!bookDao.decrementAvailableCopies(bookId, connection)) {
                    connection.rollback();
                    return OperationResult.failure("Book not found or no available copies.");
                }

                int transactionId = transactionDao.createBorrowTransaction(bookId, userId, connection);
                if (transactionId <= 0) {
                    connection.rollback();
                    return OperationResult.failure("Failed to create borrow transaction.");
                }

                connection.commit();
                return OperationResult.success("Book borrowed successfully.");
            } catch (SQLException exception) {
                // Roll back all changes if any step fails.
                connection.rollback();
                return OperationResult.failure("Borrow operation failed: " + exception.getMessage());
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException exception) {
            return OperationResult.failure("Database connection error: " + exception.getMessage());
        }
    }

    public OperationResult returnBook(int bookId, int userId) {
        if (bookId <= 0 || userId <= 0) {
            return OperationResult.failure("Book ID and User ID must be greater than 0.");
        }

        try (Connection connection = DatabaseConnection.getDatabaseConnection()) {
            // Return operation must be atomic.
            connection.setAutoCommit(false);

            try {
                var transactionId = transactionDao.findActiveTransactionId(bookId, userId, connection);
                if (transactionId.isEmpty()) {
                    connection.rollback();
                    return OperationResult.failure("No active borrow record found for this book and user.");
                }

                if (!transactionDao.closeTransaction(transactionId.get(), connection)) {
                    connection.rollback();
                    return OperationResult.failure("Failed to close transaction.");
                }

                if (!bookDao.incrementAvailableCopies(bookId, connection)) {
                    connection.rollback();
                    return OperationResult.failure("Failed to update available copies.");
                }

                connection.commit();
                return OperationResult.success("Book returned successfully.");
            } catch (SQLException exception) {
                // Roll back all changes if any step fails.
                connection.rollback();
                return OperationResult.failure("Return operation failed: " + exception.getMessage());
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException exception) {
            return OperationResult.failure("Database connection error: " + exception.getMessage());
        }
    }

    public OperationResult deleteBook(int bookId) {
        if (bookId <= 0) {
            return OperationResult.failure("Book ID must be greater than 0.");
        }

        try {
            boolean deleted = bookDao.deleteBook(bookId);
            if (deleted) {
                return OperationResult.success("Book deleted successfully.");
            }
            return OperationResult.failure("Book not found.");
        } catch (SQLIntegrityConstraintViolationException exception) {
            return OperationResult.failure("Cannot delete this book because it has related transactions.");
        } catch (SQLException exception) {
            return OperationResult.failure("Failed to delete book: " + exception.getMessage());
        }
    }

    public List<Book> viewBooks() {
        try {
            return bookDao.getAllBooks();
        } catch (SQLException exception) {
            System.err.println("Failed to load books: " + exception.getMessage());
            return List.of();
        }
    }

    public List<LibraryUser> viewUsers() {
        try {
            return userDao.getAllUsers();
        } catch (SQLException exception) {
            System.err.println("Failed to load users: " + exception.getMessage());
            return List.of();
        }
    }
}
