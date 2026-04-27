package com.bookstore.model;

public class Book {
    private String bookId;
    private String title;
    private String author;
    private String genre;
    private double price;
    private int quantity;
    private String isbn;

    public Book(String bookId, String title, String author, String genre,
                double price, int quantity, String isbn) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.price = price;
        this.quantity = quantity;
        this.isbn = isbn;
    }

    public String getBookId()    { return bookId; }
    public String getTitle()     { return title; }
    public String getAuthor()    { return author; }
    public String getGenre()     { return genre; }
    public double getPrice()     { return price; }
    public int    getQuantity()  { return quantity; }
    public String getIsbn()      { return isbn; }

    public void setPrice(double price)       { this.price = price; }
    public void setQuantity(int quantity)    { this.quantity = quantity; }
    public void setTitle(String title)       { this.title = title; }

    public boolean isAvailable() { return quantity > 0; }

    public void reduceStock(int amount) {
        if (amount > quantity)
            throw new IllegalArgumentException("Insufficient stock for: " + title);
        this.quantity -= amount;
    }

    public void addStock(int amount) { this.quantity += amount; }

    @Override
    public String toString() {
        return String.format("[%s] '%s' by %s | Genre: %s | Price: $%.2f | Stock: %d",
                bookId, title, author, genre, price, quantity);
    }
}