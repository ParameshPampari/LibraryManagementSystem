package com.library.service;

import com.library.dao.BookDao;
import com.library.dao.IssueDao;
import com.library.dao.MemberDao;
import com.library.model.Book;
import com.library.model.IssueRecord;
import com.library.model.Member;
import com.library.util.Validators;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class LibraryService {
    private final BookDao bookDao = new BookDao();
    private final MemberDao memberDao = new MemberDao();
    private final IssueDao issueDao = new IssueDao();

    public void addBook(String title, String author, String category, int quantity) throws SQLException {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }
        bookDao.add(new Book(title, author, category, quantity));
    }

    public boolean updateBook(int id, String title, String author, String category, int quantity, int available) throws SQLException {
        if (quantity < 0 || available < 0 || available > quantity) {
            throw new IllegalArgumentException("Invalid quantity values.");
        }
        return bookDao.update(new Book(id, title, author, category, quantity, available, available > 0 ? "AVAILABLE" : "UNAVAILABLE"));
    }

    public boolean deleteBook(int id) throws SQLException {
        return bookDao.delete(id);
    }

    public List<Book> allBooks() throws SQLException {
        return bookDao.findAll();
    }

    public List<Book> searchBooks(String keyword) throws SQLException {
        return bookDao.search(keyword);
    }

    public List<Book> availableBooks() throws SQLException {
        return bookDao.findAvailable();
    }

    public void addMember(String name, String phone, String email) throws SQLException {
        validateMember(phone, email);
        memberDao.add(new Member(name, phone, email));
    }

    public boolean updateMember(int id, String name, String phone, String email) throws SQLException {
        validateMember(phone, email);
        return memberDao.update(new Member(id, name, phone, email));
    }

    public boolean deleteMember(int id) throws SQLException {
        return memberDao.delete(id);
    }

    public List<Member> allMembers() throws SQLException {
        return memberDao.findAll();
    }

    public List<Member> searchMembers(String keyword) throws SQLException {
        return memberDao.search(keyword);
    }

    public void issueBook(int bookId, int memberId) throws SQLException {
        issueDao.issueBook(bookId, memberId);
    }

    public BigDecimal returnBook(int issueId) throws SQLException {
        return issueDao.returnBook(issueId);
    }

    public List<IssueRecord> issuedBooks() throws SQLException {
        return issueDao.findIssued();
    }

    public List<IssueRecord> returnedBooks() throws SQLException {
        return issueDao.findReturned();
    }

    public List<IssueRecord> fineDetails() throws SQLException {
        return issueDao.findFines();
    }

    private void validateMember(String phone, String email) {
        if (!Validators.isValidPhone(phone)) {
            throw new IllegalArgumentException("Phone number must contain 10 to 15 digits.");
        }
        if (!Validators.isValidEmail(email)) {
            throw new IllegalArgumentException("Invalid email address.");
        }
    }
}
