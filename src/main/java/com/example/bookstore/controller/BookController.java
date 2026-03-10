package com.example.bookstore.controller;


import com.example.bookstore.entity.Book;
import com.example.bookstore.service.BookService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService){
        this.bookService = bookService;
    }

    //Get all books
    @GetMapping
    public List<Book> getBooks(){
        return bookService.getAllBooks();
    }

    //Get book by id
    @GetMapping("/{id}")
    public ResponseEntity<Book> getBookById(@PathVariable Long id) {
        return bookService.getBookById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    //Search for books
    @GetMapping("/search")
    public List<Book> searchBooks(@RequestParam("q") String query) {
        return bookService.searchBooks(query);
    }

    //Filter books by category
    @GetMapping("/filter")
    public List<Book> filterBooksByCategory(@RequestParam("categoryId") Long categoryId) {
        return bookService.searchBooksByCategory(categoryId);
    }
}
