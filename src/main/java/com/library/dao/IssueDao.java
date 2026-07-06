package com.library.dao;

import com.library.config.Database;
import com.library.model.IssueRecord;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class IssueDao {
    private static final int ISSUE_DAYS = 14;
    private static final BigDecimal FINE_PER_DAY = new BigDecimal("5.00");

    public void issueBook(int bookId, int memberId) throws SQLException {
        String checkBook = "SELECT available_quantity FROM books WHERE book_id = ? FOR UPDATE";
        String checkMember = "SELECT member_id FROM members WHERE member_id = ?";
        String insertIssue = "INSERT INTO issue_records (book_id, member_id, issue_date, due_date) VALUES (?, ?, ?, ?)";
        String updateBook = "UPDATE books SET available_quantity = available_quantity - 1, status = CASE WHEN available_quantity - 1 > 0 THEN 'AVAILABLE' ELSE 'UNAVAILABLE' END WHERE book_id = ?";

        try (Connection connection = Database.getConnection()) {
            connection.setAutoCommit(false);
            try {
                ensureBookIsAvailable(connection, checkBook, bookId);
                ensureMemberExists(connection, checkMember, memberId);

                LocalDate issueDate = LocalDate.now();
                try (PreparedStatement issue = connection.prepareStatement(insertIssue);
                     PreparedStatement book = connection.prepareStatement(updateBook)) {
                    issue.setInt(1, bookId);
                    issue.setInt(2, memberId);
                    issue.setDate(3, Date.valueOf(issueDate));
                    issue.setDate(4, Date.valueOf(issueDate.plusDays(ISSUE_DAYS)));
                    issue.executeUpdate();

                    book.setInt(1, bookId);
                    book.executeUpdate();
                }
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public BigDecimal returnBook(int issueId) throws SQLException {
        String findIssue = "SELECT book_id, due_date FROM issue_records WHERE issue_id = ? AND status = 'ISSUED' FOR UPDATE";
        String updateIssue = "UPDATE issue_records SET return_date = ?, fine = ?, status = 'RETURNED' WHERE issue_id = ?";
        String updateBook = "UPDATE books SET available_quantity = available_quantity + 1, status = 'AVAILABLE' WHERE book_id = ?";

        try (Connection connection = Database.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int bookId;
                LocalDate dueDate;
                try (PreparedStatement find = connection.prepareStatement(findIssue)) {
                    find.setInt(1, issueId);
                    try (ResultSet result = find.executeQuery()) {
                        if (!result.next()) {
                            throw new SQLException("Active issue record not found.");
                        }
                        bookId = result.getInt("book_id");
                        dueDate = result.getDate("due_date").toLocalDate();
                    }
                }

                LocalDate returnDate = LocalDate.now();
                BigDecimal fine = calculateFine(dueDate, returnDate);
                try (PreparedStatement issue = connection.prepareStatement(updateIssue);
                     PreparedStatement book = connection.prepareStatement(updateBook)) {
                    issue.setDate(1, Date.valueOf(returnDate));
                    issue.setBigDecimal(2, fine);
                    issue.setInt(3, issueId);
                    issue.executeUpdate();

                    book.setInt(1, bookId);
                    book.executeUpdate();
                }
                connection.commit();
                return fine;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public List<IssueRecord> findIssued() throws SQLException {
        return findByStatus("ISSUED");
    }

    public List<IssueRecord> findReturned() throws SQLException {
        return findByStatus("RETURNED");
    }

    public List<IssueRecord> findFines() throws SQLException {
        String sql = "SELECT * FROM issue_records WHERE fine > 0 ORDER BY issue_id";
        try (Connection connection = Database.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {
            return mapAll(result);
        }
    }

    private List<IssueRecord> findByStatus(String status) throws SQLException {
        String sql = "SELECT * FROM issue_records WHERE status = ? ORDER BY issue_id";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            try (ResultSet result = statement.executeQuery()) {
                return mapAll(result);
            }
        }
    }

    private void ensureBookIsAvailable(Connection connection, String sql, int bookId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bookId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new SQLException("Book not found.");
                }
                if (result.getInt("available_quantity") <= 0) {
                    throw new SQLException("Book is not available.");
                }
            }
        }
    }

    private void ensureMemberExists(Connection connection, String sql, int memberId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, memberId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new SQLException("Member not found.");
                }
            }
        }
    }

    private BigDecimal calculateFine(LocalDate dueDate, LocalDate returnDate) {
        long overdueDays = Math.max(0, ChronoUnit.DAYS.between(dueDate, returnDate));
        return FINE_PER_DAY.multiply(BigDecimal.valueOf(overdueDays));
    }

    private List<IssueRecord> mapAll(ResultSet result) throws SQLException {
        List<IssueRecord> records = new ArrayList<>();
        while (result.next()) {
            records.add(map(result));
        }
        return records;
    }

    private IssueRecord map(ResultSet result) throws SQLException {
        Date returnDate = result.getDate("return_date");
        return new IssueRecord(
                result.getInt("issue_id"),
                result.getInt("book_id"),
                result.getInt("member_id"),
                result.getDate("issue_date").toLocalDate(),
                result.getDate("due_date").toLocalDate(),
                returnDate == null ? null : returnDate.toLocalDate(),
                result.getBigDecimal("fine"),
                result.getString("status")
        );
    }
}
