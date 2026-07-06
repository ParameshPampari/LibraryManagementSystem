package com.library.dao;

import com.library.config.Database;
import com.library.model.Book;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookDao {
    public void add(Book book) throws SQLException {
        String sql = "INSERT INTO books (title, author, category, quantity, available_quantity, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            fillBook(statement, book);
            statement.executeUpdate();
        }
    }

    public boolean update(Book book) throws SQLException {
        String sql = "UPDATE books SET title = ?, author = ?, category = ?, quantity = ?, available_quantity = ?, status = ? WHERE book_id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            fillBook(statement, book);
            statement.setInt(7, book.getId());
            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(int bookId) throws SQLException {
        String sql = "DELETE FROM books WHERE book_id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bookId);
            return statement.executeUpdate() > 0;
        }
    }

    public Optional<Book> findById(int bookId) throws SQLException {
        String sql = "SELECT * FROM books WHERE book_id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bookId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    public List<Book> search(String keyword) throws SQLException {
        String sql = "SELECT * FROM books WHERE title LIKE ? OR author LIKE ? OR category LIKE ? ORDER BY book_id";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            String like = "%" + keyword + "%";
            statement.setString(1, like);
            statement.setString(2, like);
            statement.setString(3, like);
            try (ResultSet result = statement.executeQuery()) {
                return mapAll(result);
            }
        }
    }

    public List<Book> findAll() throws SQLException {
        try (Connection connection = Database.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT * FROM books ORDER BY book_id")) {
            return mapAll(result);
        }
    }

    public List<Book> findAvailable() throws SQLException {
        try (Connection connection = Database.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT * FROM books WHERE available_quantity > 0 ORDER BY book_id")) {
            return mapAll(result);
        }
    }

    private void fillBook(PreparedStatement statement, Book book) throws SQLException {
        statement.setString(1, book.getTitle());
        statement.setString(2, book.getAuthor());
        statement.setString(3, book.getCategory());
        statement.setInt(4, book.getQuantity());
        statement.setInt(5, book.getAvailableQuantity());
        statement.setString(6, book.getAvailableQuantity() > 0 ? "AVAILABLE" : "UNAVAILABLE");
    }

    private List<Book> mapAll(ResultSet result) throws SQLException {
        List<Book> books = new ArrayList<>();
        while (result.next()) {
            books.add(map(result));
        }
        return books;
    }

    private Book map(ResultSet result) throws SQLException {
        return new Book(
                result.getInt("book_id"),
                result.getString("title"),
                result.getString("author"),
                result.getString("category"),
                result.getInt("quantity"),
                result.getInt("available_quantity"),
                result.getString("status")
        );
    }
}
