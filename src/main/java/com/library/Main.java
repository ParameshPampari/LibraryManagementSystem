package com.library;

import com.library.config.Database;
import com.library.model.Book;
import com.library.model.IssueRecord;
import com.library.model.Member;
import com.library.service.AuthService;
import com.library.service.LibraryService;
import com.library.util.Input;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class Main {

    private final Input input;
    private final AuthService authService = new AuthService();
    private final LibraryService libraryService = new LibraryService();

    public Main(Input input) {
        this.input = input;
    }

    public static void main(String[] args) {

        // Initialize Database (Create Database, Tables & Default Admin)
        try {
            Database.initialize();
            System.out.println("Database initialized successfully.");
        } catch (SQLException e) {
            System.out.println("Database initialization failed.");
            e.printStackTrace();
            return;
        }

        try (Scanner scanner = new Scanner(System.in)) {
            new Main(new Input(scanner)).start();
        }
    }

    private void start() {
        System.out.println("\nLibrary Management System");

        if (!login()) {
            System.out.println("Too many invalid attempts. Exiting.");
            return;
        }

        while (true) {
            System.out.println("\n1. Book Management");
            System.out.println("2. Member Management");
            System.out.println("3. Issue Book");
            System.out.println("4. Return Book");
            System.out.println("5. Reports");
            System.out.println("0. Exit");

            int choice = input.number("Choose option: ");

            switch (choice) {
                case 1 -> bookMenu();
                case 2 -> memberMenu();
                case 3 -> issueBook();
                case 4 -> returnBook();
                case 5 -> reportsMenu();
                case 0 -> {
                    System.out.println("Thank you.");
                    return;
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private boolean login() {
        for (int attempt = 1; attempt <= 3; attempt++) {
            String username = input.text("Username: ");
            String password = input.text("Password: ");

            if (authService.login(username, password)) {
                System.out.println("Login successful.");
                return true;
            }

            System.out.println("Invalid username or password.");
        }

        return false;
    }

    private void bookMenu() {
        while (true) {
            System.out.println("\nBook Management");
            System.out.println("1. Add Book");
            System.out.println("2. Update Book");
            System.out.println("3. Delete Book");
            System.out.println("4. Search Book");
            System.out.println("5. View All Books");
            System.out.println("0. Back");

            int choice = input.number("Choose option: ");

            try {
                switch (choice) {
                    case 1 -> addBook();
                    case 2 -> updateBook();
                    case 3 -> deleteBook();
                    case 4 -> printBooks(libraryService.searchBooks(input.text("Search keyword: ")));
                    case 5 -> printBooks(libraryService.allBooks());
                    case 0 -> {
                        return;
                    }
                    default -> System.out.println("Invalid option.");
                }
            } catch (SQLException | IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void addBook() throws SQLException {
        String title = input.text("Title: ");
        String author = input.text("Author: ");
        String category = input.text("Category: ");
        int quantity = input.number("Quantity: ");

        libraryService.addBook(title, author, category, quantity);
        System.out.println("Book added.");
    }

    private void updateBook() throws SQLException {
        int id = input.number("Book ID: ");
        String title = input.text("Title: ");
        String author = input.text("Author: ");
        String category = input.text("Category: ");
        int quantity = input.number("Total quantity: ");
        int available = input.number("Available quantity: ");

        System.out.println(
                libraryService.updateBook(id, title, author, category, quantity, available)
                        ? "Book updated."
                        : "Book not found."
        );
    }

    private void deleteBook() throws SQLException {
        int id = input.number("Book ID: ");

        System.out.println(
                libraryService.deleteBook(id)
                        ? "Book deleted."
                        : "Book not found."
        );
    }

    private void memberMenu() {
        while (true) {
            System.out.println("\nMember Management");
            System.out.println("1. Register Member");
            System.out.println("2. Update Member");
            System.out.println("3. Delete Member");
            System.out.println("4. Search Member");
            System.out.println("5. View All Members");
            System.out.println("0. Back");

            int choice = input.number("Choose option: ");

            try {
                switch (choice) {
                    case 1 -> addMember();
                    case 2 -> updateMember();
                    case 3 -> deleteMember();
                    case 4 -> printMembers(libraryService.searchMembers(input.text("Search keyword: ")));
                    case 5 -> printMembers(libraryService.allMembers());
                    case 0 -> {
                        return;
                    }
                    default -> System.out.println("Invalid option.");
                }
            } catch (SQLException | IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void addMember() throws SQLException {
        String name = input.text("Name: ");
        String phone = input.text("Phone: ");
        String email = input.text("Email: ");

        libraryService.addMember(name, phone, email);
        System.out.println("Member registered.");
    }

    private void updateMember() throws SQLException {
        int id = input.number("Member ID: ");
        String name = input.text("Name: ");
        String phone = input.text("Phone: ");
        String email = input.text("Email: ");

        System.out.println(
                libraryService.updateMember(id, name, phone, email)
                        ? "Member updated."
                        : "Member not found."
        );
    }

    private void deleteMember() throws SQLException {
        int id = input.number("Member ID: ");

        System.out.println(
                libraryService.deleteMember(id)
                        ? "Member deleted."
                        : "Member not found."
        );
    }

    private void issueBook() {
        try {
            int bookId = input.number("Book ID: ");
            int memberId = input.number("Member ID: ");

            libraryService.issueBook(bookId, memberId);

            System.out.println("Book issued successfully.");
        } catch (SQLException e) {
            System.out.println("Issue failed: " + e.getMessage());
        }
    }

    private void returnBook() {
        try {
            int issueId = input.number("Issue ID: ");

            BigDecimal fine = libraryService.returnBook(issueId);

            System.out.println("Book returned. Fine: " + fine);
        } catch (SQLException e) {
            System.out.println("Return failed: " + e.getMessage());
        }
    }

    private void reportsMenu() {
        while (true) {
            System.out.println("\nReports");
            System.out.println("1. Available Books");
            System.out.println("2. Issued Books");
            System.out.println("3. Returned Books");
            System.out.println("4. Fine Details");
            System.out.println("0. Back");

            int choice = input.number("Choose option: ");

            try {
                switch (choice) {
                    case 1 -> printBooks(libraryService.availableBooks());
                    case 2 -> printIssues(libraryService.issuedBooks());
                    case 3 -> printIssues(libraryService.returnedBooks());
                    case 4 -> printIssues(libraryService.fineDetails());
                    case 0 -> {
                        return;
                    }
                    default -> System.out.println("Invalid option.");
                }
            } catch (SQLException e) {
                System.out.println("Report failed: " + e.getMessage());
            }
        }
    }

    private void printBooks(List<Book> books) {
        if (books.isEmpty()) {
            System.out.println("No books found.");
            return;
        }
        books.forEach(System.out::println);
    }

    private void printMembers(List<Member> members) {
        if (members.isEmpty()) {
            System.out.println("No members found.");
            return;
        }
        members.forEach(System.out::println);
    }

    private void printIssues(List<IssueRecord> records) {
        if (records.isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        records.forEach(System.out::println);
    }
}