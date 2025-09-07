package com.example.library.service;

import com.example.library.domain.Book;
import com.example.library.dto.BookRequest;
import com.example.library.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookServiceTest {

    private final BookRepository repo = mock(BookRepository.class);
    private final BookService service = new BookService(repo);

    @Test
    void addBook_shouldRejectTooShortTitle() {
        BookRequest req = new BookRequest("Hi", "Anon", "9780132350884"); // only 2 chars
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.addBook(req));
        assertTrue(ex.getMessage().toLowerCase().contains("title"),
                "Expected message to mention 'title'");
        verify(repo, never()).save(any());
    }

    @Test
    void addBook_shouldAcceptTitleWithThreeChars() {
        BookRequest req = new BookRequest("Abc", "Anon", "9780132350884");
        when(repo.save(any(Book.class))).thenAnswer(inv -> {
            Book b = inv.getArgument(0);
            b.setId(42L);
            return b;
        });

        Book saved = service.addBook(req);

        assertNotNull(saved.getId());
        assertEquals("Abc", saved.getTitle());
        verify(repo, times(1)).save(any(Book.class));
    }

    // Optional but recommended: keep an invalid ISBN test too
    @Test
    void addBook_shouldRejectInvalidIsbn() {
        BookRequest req = new BookRequest("Some Title", "Anon", "123"); // invalid
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.addBook(req));
        assertEquals("Invalid ISBN format", ex.getMessage());
        verify(repo, never()).save(any());
    }

    @Test
    void addBook_shouldSaveValidBook() {
        BookRequest req = new BookRequest("Clean Code", "Robert C. Martin", "978-0132350884");
        when(repo.save(any(Book.class))).thenAnswer(inv -> {
            Book b = inv.getArgument(0);
            b.setId(1L);
            return b;
        });

        Book saved = service.addBook(req);

        assertNotNull(saved.getId());
        ArgumentCaptor<Book> captor = ArgumentCaptor.forClass(Book.class);
        verify(repo, times(1)).save(captor.capture());
        Book persisted = captor.getValue();
        assertEquals("Clean Code", persisted.getTitle());
        assertEquals("Robert C. Martin", persisted.getAuthor());
        assertEquals("978-0132350884", persisted.getIsbn());
    }

    @Test
    void search_shouldReturnAllWhenQueryBlank() {
        when(repo.findAll()).thenReturn(Collections.emptyList());
        assertEquals(0, service.search("").size());
    }
}