package com.example.bookstore.service;

import com.example.bookstore.entity.Book;
import com.example.bookstore.repository.BookRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository){
        this.bookRepository = bookRepository;
    }

    //Get all books
    public List<Book> getAllBooks(){
        return bookRepository.findAll();
    }

    //Get book by id
    public Optional<Book> getBookById(Long id){
        return bookRepository.findById(id);
    }

    public List<Book> searchBooks(String query) {
        return bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(query, query);
    }

    // Search books by category
    public List<Book> searchBooksByCategory(Long categoryId) {
        return bookRepository.findByCategoryId(categoryId);
    }
}
