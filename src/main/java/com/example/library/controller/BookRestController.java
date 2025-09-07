// src/main/java/com/example/library/controller/BookRestController.java
package com.example.library.controller;

import com.example.library.domain.Book;
import com.example.library.dto.BookRequest;
import com.example.library.service.BookService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookRestController {
    private final BookService service;

    public BookRestController(BookService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Book> create(@Valid @RequestBody BookRequest req) {
        Book saved = service.addBook(req);
        return ResponseEntity.created(URI.create("/api/books/" + saved.getId())).body(saved);
    }

    @GetMapping
    public List<Book> list(@RequestParam(value = "search", required = false) String q) {
        return service.search(q);
    }
}