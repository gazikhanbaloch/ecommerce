package com.bookstore.service;

import com.bookstore.auth.AuthService;
import com.bookstore.model.Book;
import com.bookstore.repository.BookRepository;
import java.util.List;
import java.util.UUID;

public class BookService {
    private final BookRepository bookRepository;
    private final AuthService    authService;

    public BookService(BookRepository bookRepository, AuthService authService) {
        this.bookRepository = bookRepository;
        this.authService    = authService;
    }

    private String generateId() {
        return "BK-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    public Book addBook(String title, String author, String genre,
                        double price, int quantity, String isbn) {
        authService.requireAdmin();
        if (price < 0)    throw new IllegalArgumentException("Price cannot be negative.");
        if (quantity < 0) throw new IllegalArgumentException("Quantity cannot be negative.");
        Book book = new Book(generateId(), title, author, genre, price, quantity, isbn);
        bookRepository.save(book);
        System.out.println("Book added: " + book);
        return book;
    }

    public void updatePrice(String bookId, double newPrice) {
        authService.requireAdmin();
        Book book = bookRepository.findById(bookId);
        book.setPrice(newPrice);
        System.out.println("Price updated for: " + book.getTitle());
    }

    public void restockBook(String bookId, int amount) {
        authService.requireAdmin();
        Book book = bookRepository.findById(bookId);
        book.addStock(amount);
        System.out.printf("Restocked '%s'. New stock: %d%n", book.getTitle(), book.getQuantity());
    }

    public boolean removeBook(String bookId) {
        authService.requireAdmin();
        boolean removed = bookRepository.delete(bookId);
        if (removed) System.out.println("Book removed: " + bookId);
        return removed;
    }

    public List<Book> getAllBooks()               { return bookRepository.findAll(); }
    public Book       getBookById(String id)      { return bookRepository.findById(id); }
    public List<Book> searchByTitle(String kw)    { return bookRepository.searchByTitle(kw); }
    public List<Book> searchByAuthor(String auth) { return bookRepository.searchByAuthor(auth); }
    public List<Book> getByGenre(String genre)    { return bookRepository.findByGenre(genre); }
    public List<Book> getAvailableBooks()         { return bookRepository.findAvailable(); }

    public void printInventoryReport() {
        authService.requireAdmin();
        List<Book> all = bookRepository.findAll();
        System.out.println("\n========== INVENTORY REPORT ==========");
        System.out.printf("Total titles: %d%n", all.size());
        long lowStock = all.stream().filter(b -> b.getQuantity() < 5).count();
        System.out.printf("Low stock (< 5): %d%n", lowStock);
        all.stream()
                .sorted((a, b) -> Integer.compare(a.getQuantity(), b.getQuantity()))
                .forEach(System.out::println);
        System.out.println("======================================\n");
    }
}