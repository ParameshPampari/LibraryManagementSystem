# Library Management System

Console-based Java JSE application using JDBC and MySQL. It supports admin login, book management, member management, book issue, book return, fine calculation, and basic reports.

## Technology

- Java 17
- JDBC
- MySQL
- Maven

## Setup

1. Update `src/main/resources/application.properties` with your MySQL username and password.
2. Start the app:

```bash
mvn compile exec:java
```

The app automatically creates the `library_db` database, required tables, and default admin login if they are missing.

Default login:

- Username: `admin`
- Password: `admin123`

If your MySQL user does not have permission to create a database or tables, run `database/schema.sql` once in MySQL Workbench.

## Fine Rule

- Books are issued for 14 days.
- Fine is `5.00` per overdue day.

## Project Structure

```text
src/main/java/com/library
  Main.java
  config/Database.java
  dao/*.java
  model/*.java
  service/*.java
  util/*.java
database/schema.sql
```
