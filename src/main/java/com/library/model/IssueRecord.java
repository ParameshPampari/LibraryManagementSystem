package com.library.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class IssueRecord {
    private int id;
    private int bookId;
    private int memberId;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private BigDecimal fine;
    private String status;

    public IssueRecord(int id, int bookId, int memberId, LocalDate issueDate,
                       LocalDate dueDate, LocalDate returnDate, BigDecimal fine, String status) {
        this.id = id;
        this.bookId = bookId;
        this.memberId = memberId;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.fine = fine;
        this.status = status;
    }

    public int getId() { return id; }
    public int getBookId() { return bookId; }
    public int getMemberId() { return memberId; }
    public LocalDate getIssueDate() { return issueDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public BigDecimal getFine() { return fine; }
    public String getStatus() { return status; }

    @Override
    public String toString() {
        return String.format("%d | book=%d | member=%d | issued=%s | due=%s | returned=%s | fine=%s | %s",
                id, bookId, memberId, issueDate, dueDate, returnDate == null ? "-" : returnDate, fine, status);
    }
}
