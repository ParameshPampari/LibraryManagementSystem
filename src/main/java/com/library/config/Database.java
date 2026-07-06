package com.library.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public final class Database {

    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream input = Database.class.getClassLoader()
                .getResourceAsStream("application.properties")) {

            if (input == null) {
                throw new IllegalStateException("application.properties file not found.");
            }

            PROPERTIES.load(input);

        } catch (IOException e) {
            throw new IllegalStateException("Unable to load application.properties", e);
        }
    }

    private Database() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                PROPERTIES.getProperty("db.url"),
                PROPERTIES.getProperty("db.user"),
                PROPERTIES.getProperty("db.password")
        );
    }

    public static void initialize() throws SQLException {

        String databaseName = getDatabaseName();

        // Create database if it doesn't exist
        try (Connection connection = DriverManager.getConnection(
                getBootstrapUrl(),
                PROPERTIES.getProperty("db.user"),
                PROPERTIES.getProperty("db.password"));
             Statement statement = connection.createStatement()) {

            statement.executeUpdate("CREATE DATABASE IF NOT EXISTS " + databaseName);
        }

        // Create tables
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            // Admin Table
            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS admins ("
                            + "admin_id INT PRIMARY KEY AUTO_INCREMENT,"
                            + "username VARCHAR(50) NOT NULL UNIQUE,"
                            + "password VARCHAR(100) NOT NULL"
                            + ")"
            );

            // Books Table
            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS books ("
                            + "book_id INT PRIMARY KEY AUTO_INCREMENT,"
                            + "title VARCHAR(150) NOT NULL,"
                            + "author VARCHAR(100) NOT NULL,"
                            + "category VARCHAR(80) NOT NULL,"
                            + "quantity INT NOT NULL,"
                            + "available_quantity INT NOT NULL,"
                            + "status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',"
                            + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                            + ")"
            );

            // Members Table
            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS members ("
                            + "member_id INT PRIMARY KEY AUTO_INCREMENT,"
                            + "name VARCHAR(100) NOT NULL,"
                            + "phone VARCHAR(15) NOT NULL UNIQUE,"
                            + "email VARCHAR(100) NOT NULL UNIQUE,"
                            + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                            + ")"
            );

            // Issue Records Table
            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS issue_records ("
                            + "issue_id INT PRIMARY KEY AUTO_INCREMENT,"
                            + "book_id INT NOT NULL,"
                            + "member_id INT NOT NULL,"
                            + "issue_date DATE NOT NULL,"
                            + "due_date DATE NOT NULL,"
                            + "return_date DATE,"
                            + "fine DECIMAL(8,2) NOT NULL DEFAULT 0.00,"
                            + "status VARCHAR(20) NOT NULL DEFAULT 'ISSUED',"
                            + "CONSTRAINT fk_issue_book FOREIGN KEY (book_id) REFERENCES books(book_id),"
                            + "CONSTRAINT fk_issue_member FOREIGN KEY (member_id) REFERENCES members(member_id)"
                            + ")"
            );

            // Default Admin
            statement.executeUpdate(
                    "INSERT INTO admins(username, password) VALUES "
                            + "('admin', 'admin123') "
                            + "ON DUPLICATE KEY UPDATE username=username"
            );
        }
    }

    private static String getDatabaseName() {

        String url = PROPERTIES.getProperty("db.url");

        int slash = url.lastIndexOf('/');

        int query = url.indexOf('?', slash);

        return query == -1
                ? url.substring(slash + 1)
                : url.substring(slash + 1, query);
    }

    private static String getBootstrapUrl() {

        String url = PROPERTIES.getProperty("db.url");

        int slash = url.lastIndexOf('/');

        int query = url.indexOf('?', slash);

        return query == -1
                ? url.substring(0, slash + 1)
                : url.substring(0, slash + 1) + url.substring(query);
    }
}