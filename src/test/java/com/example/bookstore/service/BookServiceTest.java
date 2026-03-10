package com.example.bookstore.service;

import com.example.bookstore.entity.Book;
import com.example.bookstore.entity.Category;
import com.example.bookstore.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    private Book book1;
    private Book book2;
    private Category category;

    @BeforeEach
    void setUp() {
        category = new Category();
        category.setId(1L);
        category.setName("Fiction");

        book1 = new Book();
        book1.setId(1L);
        book1.setTitle("The Great Gatsby");
        book1.setAuthor("F. Scott Fitzgerald");
        book1.setPrice(299.99);
        book1.setCategory(category);

        book2 = new Book();
        book2.setId(2L);
        book2.setTitle("Clean Code");
        book2.setAuthor("Robert Martin");
        book2.setPrice(499.99);
        book2.setCategory(category);
    }

    // ─── getAllBooks ──────────────────────────────────────────────────────────────

    @Test
    void getAllBooks_ReturnsAllBooks() {
        when(bookRepository.findAll()).thenReturn(List.of(book1, book2));

        List<Book> result = bookService.getAllBooks();

        assertEquals(2, result.size());
        verify(bookRepository, times(1)).findAll();
    }

    @Test
    void getAllBooks_EmptyList_ReturnsEmptyList() {
        when(bookRepository.findAll()).thenReturn(List.of());

        List<Book> result = bookService.getAllBooks();

        assertTrue(result.isEmpty());
        verify(bookRepository, times(1)).findAll();
    }

    // ─── getBookById ──────────────────────────────────────────────────────────────

    @Test
    void getBookById_ExistingId_ReturnsBook() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book1));

        Optional<Book> result = bookService.getBookById(1L);

        assertTrue(result.isPresent());
        assertEquals("The Great Gatsby", result.get().getTitle());
        verify(bookRepository, times(1)).findById(1L);
    }

    @Test
    void getBookById_NonExistingId_ReturnsEmpty() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Book> result = bookService.getBookById(99L);

        assertFalse(result.isPresent());
        verify(bookRepository, times(1)).findById(99L);
    }

    // ─── searchBooks ──────────────────────────────────────────────────────────────

    @Test
    void searchBooks_MatchingTitle_ReturnsBooks() {
        when(bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase("gatsby", "gatsby"))
                .thenReturn(List.of(book1));

        List<Book> result = bookService.searchBooks("gatsby");

        assertEquals(1, result.size());
        assertEquals("The Great Gatsby", result.get(0).getTitle());
    }

    @Test
    void searchBooks_MatchingAuthor_ReturnsBooks() {
        when(bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase("martin", "martin"))
                .thenReturn(List.of(book2));

        List<Book> result = bookService.searchBooks("martin");

        assertEquals(1, result.size());
        assertEquals("Robert Martin", result.get(0).getAuthor());
    }

    @Test
    void searchBooks_NoMatch_ReturnsEmptyList() {
        when(bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase("xyz", "xyz"))
                .thenReturn(List.of());

        List<Book> result = bookService.searchBooks("xyz");

        assertTrue(result.isEmpty());
    }

    @Test
    void searchBooks_CaseInsensitive_ReturnsBooks() {
        when(bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase("GATSBY", "GATSBY"))
                .thenReturn(List.of(book1));

        List<Book> result = bookService.searchBooks("GATSBY");

        assertEquals(1, result.size());
        assertEquals("The Great Gatsby", result.get(0).getTitle());
    }

    // ─── searchBooksByCategory ────────────────────────────────────────────────────

    @Test
    void searchBooksByCategory_ValidCategory_ReturnsBooks() {
        when(bookRepository.findByCategoryId(1L)).thenReturn(List.of(book1, book2));

        List<Book> result = bookService.searchBooksByCategory(1L);

        assertEquals(2, result.size());
        verify(bookRepository, times(1)).findByCategoryId(1L);
    }

    @Test
    void searchBooksByCategory_NoBooks_ReturnsEmptyList() {
        when(bookRepository.findByCategoryId(99L)).thenReturn(List.of());

        List<Book> result = bookService.searchBooksByCategory(99L);

        assertTrue(result.isEmpty());
        verify(bookRepository, times(1)).findByCategoryId(99L);
    }
}