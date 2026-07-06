CREATE DATABASE IF NOT EXISTS library_db;
USE library_db;

DROP TABLE IF EXISTS issue_records;
DROP TABLE IF EXISTS books;
DROP TABLE IF EXISTS members;
DROP TABLE IF EXISTS admins;

CREATE TABLE admins (
    admin_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(64) NOT NULL
);

CREATE TABLE books (
    book_id INT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(150) NOT NULL,
    author VARCHAR(100) NOT NULL,
    category VARCHAR(80) NOT NULL,
    quantity INT NOT NULL,
    available_quantity INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_book_quantity CHECK (quantity >= 0),
    CONSTRAINT chk_book_available CHECK (available_quantity >= 0 AND available_quantity <= quantity)
);

CREATE TABLE members (
    member_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(15) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE issue_records (
    issue_id INT PRIMARY KEY AUTO_INCREMENT,
    book_id INT NOT NULL,
    member_id INT NOT NULL,
    issue_date DATE NOT NULL,
    due_date DATE NOT NULL,
    return_date DATE,
    fine DECIMAL(8,2) NOT NULL DEFAULT 0.00,
    status VARCHAR(20) NOT NULL DEFAULT 'ISSUED',
    CONSTRAINT fk_issue_book FOREIGN KEY (book_id) REFERENCES books(book_id),
    CONSTRAINT fk_issue_member FOREIGN KEY (member_id) REFERENCES members(member_id)
);

-- Default login: admin / admin123
INSERT INTO admins (username, password_hash)
VALUES ('admin', '240be518fabd2724df88f6a5c87b0f9475b55b3d9c9e5f7f67af477a94907a87');

INSERT INTO books (title, author, category, quantity, available_quantity, status) VALUES
('Clean Code', 'Robert C. Martin', 'Programming', 5, 5, 'AVAILABLE'),
('Effective Java', 'Joshua Bloch', 'Programming', 3, 3, 'AVAILABLE'),
('Database System Concepts', 'Silberschatz', 'Database', 2, 2, 'AVAILABLE');

INSERT INTO members (name, phone, email) VALUES
('Rahul Kumar', '9876543210', 'rahul@example.com'),
('Anjali Sharma', '9123456780', 'anjali@example.com');
