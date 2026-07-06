package com.library.model;

public class Book {
    private int id;
    private String title;
    private String author;
    private String category;
    private int quantity;
    private int availableQuantity;
    private String status;

    public Book() {
    }

    public Book(int id, String title, String author, String category, int quantity, int availableQuantity, String status) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.category = category;
        this.quantity = quantity;
        this.availableQuantity = availableQuantity;
        this.status = status;
    }

    public Book(String title, String author, String category, int quantity) {
        this(0, title, author, category, quantity, quantity, quantity > 0 ? "AVAILABLE" : "UNAVAILABLE");
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public int getAvailableQuantity() { return availableQuantity; }
    public void setAvailableQuantity(int availableQuantity) { this.availableQuantity = availableQuantity; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return String.format("%d | %s | %s | %s | total=%d | available=%d | %s",
                id, title, author, category, quantity, availableQuantity, status);
    }
}
