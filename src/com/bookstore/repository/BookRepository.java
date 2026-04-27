package com.bookstore.repository;

import com.bookstore.exception.BookNotFoundException;
import com.bookstore.model.Book;
import java.util.*;
import java.util.stream.Collectors;

public class BookRepository {
    private final Map<String, Book> books = new HashMap<>();

    public void save(Book book)          { books.put(book.getBookId(), book); }

    public Book findById(String bookId) {
        Book book = books.get(bookId);
        if (book == null) throw new BookNotFoundException(bookId);
        return book;
    }

    public List<Book> findAll()          { return new ArrayList<>(books.values()); }

    public List<Book> searchByTitle(String keyword) {
        String lower = keyword.toLowerCase();
        return books.values().stream()
                .filter(b -> b.getTitle().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    public List<Book> searchByAuthor(String author) {
        String lower = author.toLowerCase();
        return books.values().stream()
                .filter(b -> b.getAuthor().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    public List<Book> findByGenre(String genre) {
        return books.values().stream()
                .filter(b -> b.getGenre().equalsIgnoreCase(genre))
                .collect(Collectors.toList());
    }

    public List<Book> findAvailable() {
        return books.values().stream()
                .filter(Book::isAvailable)
                .collect(Collectors.toList());
    }

    public boolean delete(String bookId) { return books.remove(bookId) != null; }
    public int count()                   { return books.size(); }
}