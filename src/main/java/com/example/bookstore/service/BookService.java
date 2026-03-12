package com.example.bookstore.service;

import com.example.bookstore.entity.Book;
import com.example.bookstore.repository.BookRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    // Get all books (paginated)
    public Page<Book> getAllBooks(Pageable pageable) {
        return bookRepository.findAll(pageable);
    }

    // Get book by id
    public Optional<Book> getBookById(Long id) {
        return bookRepository.findById(id);
    }

    // Search by title or author (no pagination — used internally)
    public List<Book> searchBooks(String query) {
        return bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(query, query);
    }

    // Filter by category (paginated)
    public Page<Book> searchBooksByCategory(Long categoryId, Pageable pageable) {
        return bookRepository.findByCategoryId(categoryId, pageable);
    }

    // Combined search + optional category filter (paginated)
    public Page<Book> searchBooks(String query, Long categoryId, Pageable pageable) {
        List<Book> results = bookRepository
                .findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(query, query);

        if (categoryId != null) {
            results = results.stream()
                    .filter(b -> b.getCategory() != null && b.getCategory().getId().equals(categoryId))
                    .toList();
        }

        int start = (int) pageable.getOffset();
        int end   = Math.min(start + pageable.getPageSize(), results.size());
        return new PageImpl<>(results.subList(start, end), pageable, results.size());
    }
}