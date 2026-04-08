package com.library.ui;

import com.library.model.Book;
import com.library.model.LibraryUser;
import com.library.model.OperationResult;
import com.library.service.LibraryService;

import java.util.List;
import java.util.Scanner;

public class ConsoleMenu {
    private final LibraryService libraryService;
    private final Scanner scanner;

    public ConsoleMenu(LibraryService libraryService) {
        this.libraryService = libraryService;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        boolean running = true;

        while (running) {
            printMenu();
            int choice = readInt("Choose an option: ");

            switch (choice) {
                case 1 -> addBook();
                case 2 -> borrowBook();
                case 3 -> returnBook();
                case 4 -> viewBooks();
                case 5 -> addUser();
                case 6 -> viewUsers();
                case 7 -> deleteBook();
                case 0 -> running = false;
                default -> System.out.println("Invalid choice, please try again.");
            }
        }

        System.out.println("Application closed.");
    }

    private void printMenu() {
        System.out.println();
        System.out.println("========== Library Menu ==========");
        System.out.println("1. Add Book");
        System.out.println("2. Borrow Book");
        System.out.println("3. Return Book");
        System.out.println("4. View Books");
        System.out.println("5. Add User");
        System.out.println("6. View Users");
        System.out.println("7. Delete Book (CRUD)");
        System.out.println("0. Exit");
        System.out.println("==================================");
    }

    private void addBook() {
        System.out.println();
        String title = readNonEmpty("Book title: ");
        String author = readNonEmpty("Author name: ");
        String isbn = readNonEmpty("ISBN: ");
        int copies = readInt("Number of copies: ");

        OperationResult result = libraryService.addBook(title, author, isbn, copies);
        printResult(result);
    }

    private void borrowBook() {
        System.out.println();
        int bookId = readInt("Book ID: ");
        int userId = readInt("User ID: ");

        OperationResult result = libraryService.borrowBook(bookId, userId);
        printResult(result);
    }

    private void returnBook() {
        System.out.println();
        int bookId = readInt("Book ID: ");
        int userId = readInt("User ID: ");

        OperationResult result = libraryService.returnBook(bookId, userId);
        printResult(result);
    }

    private void viewBooks() {
        System.out.println();
        List<Book> books = libraryService.viewBooks();
        if (books.isEmpty()) {
            System.out.println("No books found.");
            return;
        }

        books.forEach(System.out::println);
    }

    private void addUser() {
        System.out.println();
        String name = readNonEmpty("User full name: ");
        String email = readNonEmpty("User email: ");

        OperationResult result = libraryService.addUser(name, email);
        printResult(result);
    }

    private void viewUsers() {
        System.out.println();
        List<LibraryUser> users = libraryService.viewUsers();
        if (users.isEmpty()) {
            System.out.println("No users found.");
            return;
        }

        users.forEach(System.out::println);
    }

    private void deleteBook() {
        System.out.println();
        int bookId = readInt("Book ID to delete: ");
        OperationResult result = libraryService.deleteBook(bookId);
        printResult(result);
    }

    private void printResult(OperationResult result) {
        if (result.isSuccess()) {
            System.out.println("[SUCCESS] " + result.getMessage());
        } else {
            System.out.println("[ERROR] " + result.getMessage());
        }
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException exception) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("This field cannot be empty.");
        }
    }
}
