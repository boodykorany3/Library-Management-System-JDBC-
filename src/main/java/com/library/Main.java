package com.library;

import com.library.db.DatabaseInitializer;
import com.library.service.LibraryService;
import com.library.ui.ConsoleMenu;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Library Management System (JDBC + MySQL) ===");

        // Initialize database and tables before starting the app.
        if (!DatabaseInitializer.initialize()) {
            System.err.println("Application stopped because database initialization failed.");
            System.err.println("Check MySQL credentials using env vars: LIB_DB_USER / LIB_DB_PASSWORD");
            System.exit(1);
        }

        LibraryService libraryService = new LibraryService();
        ConsoleMenu consoleMenu = new ConsoleMenu(libraryService);
        consoleMenu.start();
    }
}
