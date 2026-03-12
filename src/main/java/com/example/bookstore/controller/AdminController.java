package com.example.bookstore.controller;


import com.example.bookstore.entity.Book;
import com.example.bookstore.entity.Category;
import com.example.bookstore.entity.Order;
import com.example.bookstore.entity.User;
import com.example.bookstore.repository.BookRepository;
import com.example.bookstore.repository.CategoryRepository;
import com.example.bookstore.repository.UserRepository;
import com.example.bookstore.repository.OrderRepository;
import com.example.bookstore.dto.AdminBookRequestDTO;
import com.example.bookstore.dto.RegisterRequestDTO;
import com.example.bookstore.dto.OrderResponseDTO;
import com.example.bookstore.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final OrderRepository orderRepository;
    private final UserService userService;
    private final BCryptPasswordEncoder passwordEncoder;

    public AdminController(BookRepository bookRepository,
                           UserRepository userRepository,
                           CategoryRepository categoryRepository,
                           OrderRepository orderRepository, UserService userService,
                           BCryptPasswordEncoder passwordEncoder) {
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.orderRepository = orderRepository;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;

    }

    // ─── BOOK ENDPOINTS ───────────────────────────────────────────────────────────

    @GetMapping("/books")
    public Page<Book> getAllBooks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        PageRequest pageable = PageRequest.of(page, size, sort);

        if (search != null && !search.isBlank() && categoryId != null) {
            List<Book> filtered = bookRepository
                    .findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(search, search)
                    .stream()
                    .filter(b -> b.getCategory() != null && b.getCategory().getId().equals(categoryId))
                    .toList();
            int start = (int) pageable.getOffset();
            int end   = Math.min(start + pageable.getPageSize(), filtered.size());
            return new PageImpl<>(filtered.subList(start, end), pageable, filtered.size());
        }

        if (search != null && !search.isBlank()) {
            List<Book> results = bookRepository
                    .findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(search, search);
            int start = (int) pageable.getOffset();
            int end   = Math.min(start + pageable.getPageSize(), results.size());
            return new PageImpl<>(results.subList(start, end), pageable, results.size());
        }

        if (categoryId != null) {
            return bookRepository.findByCategoryId(categoryId, pageable);
        }

        return bookRepository.findAll(pageable);
    }

    @PostMapping("/books")
    public ResponseEntity<?> addBook(@RequestBody AdminBookRequestDTO request) {
        Book book = new Book();
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setPrice(request.getPrice());
        book.setDescription(request.getDescription());
        book.setCoverURL(request.getCoverURL());

        if (request.getCategoryId() != null) {
            categoryRepository.findById(request.getCategoryId())
                    .ifPresent(book::setCategory);
        }

        return ResponseEntity.ok(bookRepository.save(book));
    }

    @PutMapping("/books/{id}")
    public ResponseEntity<?> updateBook(@PathVariable Long id, @RequestBody AdminBookRequestDTO request) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setPrice(request.getPrice());
        book.setDescription(request.getDescription());
        book.setCoverURL(request.getCoverURL());

        if (request.getCategoryId() != null) {
            categoryRepository.findById(request.getCategoryId())
                    .ifPresent(book::setCategory);
        }

        return ResponseEntity.ok(bookRepository.save(book));
    }

    @DeleteMapping("/books/{id}")
    public ResponseEntity<?> deleteBook(@PathVariable Long id) {
        if (!bookRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        bookRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Book deleted successfully"));
    }

    // ─── CATEGORY ENDPOINTS ───────────────────────────────────────────────────────

    @GetMapping("/categories")
    public Page<Category> getAllCategories(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        return categoryRepository.findAll(pageable);
    }

    @PostMapping("/categories")
    public ResponseEntity<?> addCategory(@RequestBody Map<String, String> body) {
        String name = body.get("name");
        if (name == null || name.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Category name cannot be empty."));
        }
        if (categoryRepository.findByNameIgnoreCase(name).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Category already exists."));
        }
        Category category = new Category();
        category.setName(name.trim());
        return ResponseEntity.ok(categoryRepository.save(category));
    }

    @PutMapping("/categories/{id}")
    public ResponseEntity<?> updateCategory(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        String name = body.get("name");
        if (name == null || name.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Category name cannot be empty."));
        }
        if (categoryRepository.findByNameIgnoreCase(name).filter(c -> !c.getId().equals(id)).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Category name already exists."));
        }

        category.setName(name.trim());
        return ResponseEntity.ok(categoryRepository.save(category));
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<?> deleteCategory(@PathVariable Long id) {
        if (!categoryRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        if (bookRepository.existsByCategoryId(id)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Cannot delete category with existing books."));
        }
        categoryRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Category deleted successfully"));
    }

    // ─── USER ENDPOINTS ───────────────────────────────────────────────────────────

    @GetMapping("/users")
    public Page<User> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        PageRequest pageable = PageRequest.of(page, size, sort);

        if (search != null && !search.isBlank()) {
            return userRepository
                    .findByUsernameContainingIgnoreCaseOrFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
                            search, search, search, pageable);
        }

        return userRepository.findAll(pageable);
    }

    @PostMapping("/users")
    public ResponseEntity<?> addUser(@RequestBody RegisterRequestDTO request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Username already exists."));
        }

        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole() != null ? request.getRole() : "user");

        return ResponseEntity.ok(userRepository.save(user));
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody Map<String, String> body) {
        try {
            return ResponseEntity.ok(userService.updateUser(id, body));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        }
    }

    @PatchMapping("/users/{id}/toggle-active")
    public ResponseEntity<?> toggleUserActive(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getId() == 1) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "This account cannot be deactivated."));
        }

        user.setActive(!user.isActive());
        userRepository.save(user);
        String status = user.isActive() ? "activated" : "deactivated";
        return ResponseEntity.ok(Map.of("message", "User " + status + " successfully", "active", user.isActive()));
    }

    // ─── ORDER ENDPOINTS ──────────────────────────────────────────────────────────

    @GetMapping("/orders")
    public Page<OrderResponseDTO> getAllOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search
    ) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("orderDate").descending());

        Page<Order> orderPage = (search != null && !search.isBlank())
                ? orderRepository.findByUsernameContainingIgnoreCase(search, pageable)
                : orderRepository.findAll(pageable);

        return orderPage.map(order -> {
            List<OrderResponseDTO.OrderItemDTO> items = order.getOrder_items().stream()
                    .map(oi -> new OrderResponseDTO.OrderItemDTO(
                            oi.getBook().getId(),
                            oi.getBook().getTitle(),
                            oi.getQuantity(),
                            oi.getPrice(),
                            oi.getBook().getCoverURL()
                    ))
                    .toList();
            return new OrderResponseDTO(
                    order.getId(),
                    items,
                    order.getTotalPrice(),
                    order.getOrderDate(),
                    order.getUser().getUsername()
            );
        });
    }
}