// src/main/java/com/example/library/controller/WebController.java
package com.example.library.controller;

import com.example.library.dto.BookRequest;
import com.example.library.service.BookService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class WebController {
    private final BookService service;

    public WebController(BookService service) {
        this.service = service;
    }

    @GetMapping({"/", "/books"})
    public String booksPage(@RequestParam(value = "search", required = false) String q, Model model) {
        model.addAttribute("bookRequest", new BookRequest());
        model.addAttribute("books", service.search(q));
        model.addAttribute("search", q == null ? "" : q);
        return "books";
    }

    @PostMapping("/books")
    public String addBook(@Valid @ModelAttribute("bookRequest") BookRequest req,
                          BindingResult result,
                          Model model) {
        if (result.hasErrors()) {
            model.addAttribute("books", service.listAll());
            return "books";
        }
        try {
            service.addBook(req);
            return "redirect:/books";
        } catch (IllegalArgumentException ex) {
            result.rejectValue("isbn", "isbn.invalid", ex.getMessage());
            model.addAttribute("books", service.listAll());
            return "books";
        }
    }
}