// src/main/java/com/example/library/service/BookService.java
package com.example.library.service;

import com.example.library.domain.Book;
import com.example.library.dto.BookRequest;
import com.example.library.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class BookService {
    private final BookRepository repo;

    public BookService(BookRepository repo) {
        this.repo = repo;
    }

    public Book addBook(BookRequest req) {
        if (req == null || !StringUtils.hasText(req.getTitle())) {
            throw new IllegalArgumentException("Title is required");
        }

        String trimmedTitle = req.getTitle().trim();
        if (trimmedTitle.length() < 3) {
            throw new IllegalArgumentException("Title must be at least 3 characters");
        }

        if (StringUtils.hasText(req.getIsbn()) && !isValidIsbn(req.getIsbn())) {
            throw new IllegalArgumentException("Invalid ISBN format");
        }
        Book b = new Book(req.getTitle().trim(), safeTrim(req.getAuthor()), safeTrim(req.getIsbn()));
        return repo.save(b);
    }

    public List<Book> listAll() {
        return repo.findAll();
    }

    public List<Book> search(String q) {
        if (!StringUtils.hasText(q)) {
            return listAll();
        }
        return repo.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(q, q);
    }

    // Very simple ISBN format check (digits with optional X; 10 or 13 chars after stripping hyphens/spaces)
    public boolean isValidIsbn(String raw) {
        String normalized = raw.replaceAll("[^0-9Xx]", "");
        return normalized.matches("\\d{13}|\\d{10}|\\d{9}[Xx]");
    }

    private String safeTrim(String s) {
        return s == null ? null : s.trim();
    }
}