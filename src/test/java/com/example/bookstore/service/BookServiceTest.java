package com.example.bookstore.service;

import com.example.bookstore.entity.Book;
import com.example.bookstore.entity.Category;
import com.example.bookstore.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    private Book book1;
    private Book book2;
    private Book book3;
    private Category category1;
    private Category category2;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        category1 = new Category();
        category1.setId(1L);
        category1.setName("Fantasy");

        category2 = new Category();
        category2.setId(2L);
        category2.setName("Thriller");

        book1 = new Book();
        book1.setId(1L);
        book1.setTitle("The Lord of the Rings");
        book1.setAuthor("J. R. R. Tolkien");
        book1.setPrice(2367.00);
        book1.setCategory(category1);

        book2 = new Book();
        book2.setId(2L);
        book2.setTitle("The Hobbit");
        book2.setAuthor("J. R. R. Tolkien");
        book2.setPrice(1500.00);
        book2.setCategory(category1);

        book3 = new Book();
        book3.setId(3L);
        book3.setTitle("Gone Girl");
        book3.setAuthor("Gillian Flynn");
        book3.setPrice(650.00);
        book3.setCategory(category2);

        pageable = PageRequest.of(0, 10);
    }

    // ─── getAllBooks ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("Should return paginated list of all books")
    void getAllBooks_returnsPageOfBooks() {
        Page<Book> mockPage = new PageImpl<>(List.of(book1, book2, book3));
        when(bookRepository.findAll(pageable)).thenReturn(mockPage);

        Page<Book> result = bookService.getAllBooks(pageable);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(3);
        verify(bookRepository, times(1)).findAll(pageable);
    }

    @Test
    @DisplayName("Should return empty page when no books exist")
    void getAllBooks_noBooks_returnsEmptyPage() {
        Page<Book> emptyPage = new PageImpl<>(List.of());
        when(bookRepository.findAll(pageable)).thenReturn(emptyPage);

        Page<Book> result = bookService.getAllBooks(pageable);

        assertThat(result.getContent()).isEmpty();
    }

    // ─── getBookById ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("Should return book when found by id")
    void getBookById_existingId_returnsBook() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book1));

        Optional<Book> result = bookService.getBookById(1L);

        assertThat(result).isPresent();
        assertThat(result.get().getTitle()).isEqualTo("The Lord of the Rings");
    }

    @Test
    @DisplayName("Should return empty when book not found by id")
    void getBookById_nonExistingId_returnsEmpty() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Book> result = bookService.getBookById(99L);

        assertThat(result).isEmpty();
    }

    // ─── searchBooks (no pagination) ─────────────────────────────────────────

    @Test
    @DisplayName("Should return books matching title query")
    void searchBooks_matchingTitle_returnsBooks() {
        when(bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase("hobbit", "hobbit"))
                .thenReturn(List.of(book2));

        List<Book> result = bookService.searchBooks("hobbit");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("The Hobbit");
    }

    @Test
    @DisplayName("Should return books matching author query")
    void searchBooks_matchingAuthor_returnsBooks() {
        when(bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase("tolkien", "tolkien"))
                .thenReturn(List.of(book1, book2));

        List<Book> result = bookService.searchBooks("tolkien");

        assertThat(result).hasSize(2);
    }

    @Test
    @DisplayName("Should return empty list when no books match query")
    void searchBooks_noMatch_returnsEmptyList() {
        when(bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase("xyz", "xyz"))
                .thenReturn(List.of());

        List<Book> result = bookService.searchBooks("xyz");

        assertThat(result).isEmpty();
    }

    // ─── searchBooksByCategory ────────────────────────────────────────────────

    @Test
    @DisplayName("Should return books filtered by category")
    void searchBooksByCategory_validCategory_returnsBooks() {
        Page<Book> mockPage = new PageImpl<>(List.of(book1, book2));
        when(bookRepository.findByCategoryId(1L, pageable)).thenReturn(mockPage);

        Page<Book> result = bookService.searchBooksByCategory(1L, pageable);

        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent()).allMatch(b -> b.getCategory().getId().equals(1L));
    }

    @Test
    @DisplayName("Should return empty page when no books in category")
    void searchBooksByCategory_emptyCategory_returnsEmptyPage() {
        Page<Book> emptyPage = new PageImpl<>(List.of());
        when(bookRepository.findByCategoryId(99L, pageable)).thenReturn(emptyPage);

        Page<Book> result = bookService.searchBooksByCategory(99L, pageable);

        assertThat(result.getContent()).isEmpty();
    }

    // ─── searchBooks (query + optional category, paginated) ──────────────────

    @Test
    @DisplayName("Should return paginated results for query without category filter")
    void searchBooks_queryNoCategoryFilter_returnsPagedResults() {
        when(bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase("tolkien", "tolkien"))
                .thenReturn(List.of(book1, book2));

        Page<Book> result = bookService.searchBooks("tolkien", null, pageable);

        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(2);
    }

    @Test
    @DisplayName("Should filter by category when categoryId is provided")
    void searchBooks_queryWithCategoryFilter_returnsFilteredResults() {
        when(bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase("tolkien", "tolkien"))
                .thenReturn(List.of(book1, book2));

        Page<Book> result = bookService.searchBooks("tolkien", 1L, pageable);

        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent()).allMatch(b -> b.getCategory().getId().equals(1L));
    }

    @Test
    @DisplayName("Should return empty page when query matches but category does not")
    void searchBooks_queryMatchesCategoryDoesNot_returnsEmptyPage() {
        when(bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase("tolkien", "tolkien"))
                .thenReturn(List.of(book1, book2));

        Page<Book> result = bookService.searchBooks("tolkien", 2L, pageable);

        assertThat(result.getContent()).isEmpty();
    }

    @Test
    @DisplayName("Should handle pagination offset correctly")
    void searchBooks_secondPage_returnsCorrectSlice() {
        Pageable secondPage = PageRequest.of(1, 1);
        when(bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase("tolkien", "tolkien"))
                .thenReturn(List.of(book1, book2));

        Page<Book> result = bookService.searchBooks("tolkien", null, secondPage);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getTitle()).isEqualTo("The Hobbit");
        assertThat(result.getTotalElements()).isEqualTo(2);
    }

    @Test
    @DisplayName("Should return empty page when query returns no results")
    void searchBooks_noMatchingBooks_returnsEmptyPage() {
        when(bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase("xyz", "xyz"))
                .thenReturn(List.of());

        Page<Book> result = bookService.searchBooks("xyz", null, pageable);

        assertThat(result.getContent()).isEmpty();
        assertThat(result.getTotalElements()).isEqualTo(0);
    }
}