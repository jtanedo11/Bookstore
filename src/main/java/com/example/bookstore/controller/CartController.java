package com.example.bookstore.controller;

import com.example.bookstore.dto.CartRequestDTO;
import com.example.bookstore.dto.CartResponseDTO;
import com.example.bookstore.entity.Cart;
import com.example.bookstore.entity.User;
import com.example.bookstore.repository.CartRepository;
import com.example.bookstore.repository.UserRepository;
import com.example.bookstore.service.CartService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;
    private final UserRepository userRepository;
    private final CartRepository cartRepository;

    public CartController(CartService cartService, UserRepository userRepository, CartRepository cartRepository) {
        this.cartService = cartService;
        this.userRepository = userRepository;
        this.cartRepository = cartRepository;
    }

    @GetMapping
    public ResponseEntity<?> getMyCart(Principal principal) {
        try {
            String username = principal.getName();

            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Cart cart = cartRepository.findByUser(user).orElse(null);

            if (cart == null) {
                return ResponseEntity.ok(new CartResponseDTO(null, user.getId(), 0.0, List.of()));
            }

            List<CartResponseDTO.CartItemDTO> items = cart.getCartItems().stream()
                    .map(ci -> new CartResponseDTO.CartItemDTO(
                            ci.getBook().getId(),
                            ci.getBook().getTitle(),
                            ci.getBook().getCoverURL(),
                            ci.getBook().getPrice(),
                            ci.getQuantity()
                    ))
                    .toList();

            return ResponseEntity.ok(new CartResponseDTO(
                    cart.getId(),
                    cart.getUser().getId(),
                    cart.getTotalPrice(),
                    items
            ));
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", ex.getMessage()));
        }
    }

    @PostMapping("/items")
    public ResponseEntity<?> addToCart(@RequestBody CartRequestDTO request, Principal principal) {
        try {
            User user = userRepository.findByUsername(principal.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            CartResponseDTO result = cartService.addToCart(user.getId(), request.getBookId(), request.getQuantity());
            return ResponseEntity.ok(result);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", ex.getMessage()));
        }
    }

    @PutMapping("/my-cart/{bookId}")
    public ResponseEntity<?> updateCartItem(@PathVariable Long bookId, @RequestParam int quantity, Principal principal) {
        try {
            User user = userRepository.findByUsername(principal.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            CartResponseDTO result = cartService.updateCartItemQuantity(user, bookId, quantity);
            return ResponseEntity.ok(result);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", ex.getMessage()));
        }
    }

    @DeleteMapping("/my-cart/{bookId}")
    public ResponseEntity<?> removeItem(@PathVariable Long bookId, Principal principal) {
        try {
            User user = userRepository.findByUsername(principal.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            cartService.removeItemFromCart(user, bookId);
            return ResponseEntity.ok(Map.of("message", "Item removed from cart"));
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", ex.getMessage()));
        }
    }
}