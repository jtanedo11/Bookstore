package com.example.bookstore.controller;


import com.example.bookstore.dto.CartRequestDTO;
import com.example.bookstore.dto.CartResponseDTO;
import com.example.bookstore.entity.Cart;
import com.example.bookstore.entity.CartItems;
import com.example.bookstore.entity.User;
import com.example.bookstore.repository.CartRepository;
import com.example.bookstore.repository.UserRepository;
import com.example.bookstore.service.CartService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;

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
    public CartResponseDTO getMyCart(Principal principal) {

        String username = principal.getName();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart = cartRepository.findByUser(user).orElse(null);

        if (cart == null) {
            return new CartResponseDTO(null, user.getId(), 0.0, List.of());
        }

        List<CartResponseDTO.CartItemDTO> items = cart.getCartItems().stream()
                .map(ci -> new CartResponseDTO.CartItemDTO(
                        ci.getBook().getId(),
                        ci.getBook().getTitle(),
                        ci.getBook().getIsbn(),
                        ci.getBook().getPrice(),
                        ci.getQuantity()
                ))
                .toList();

        return new CartResponseDTO(
                cart.getId(),
                cart.getUser().getId(),
                cart.getTotalPrice(),
                items
        );
    }

    @PostMapping("/items")
    public CartResponseDTO addToCart(@RequestBody CartRequestDTO request, Principal principal) {

        User user = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        return cartService.addToCart(user.getId(), request.getBookId(), request.getQuantity());

    }

    @PutMapping("/my-cart/{bookId}")
    public CartResponseDTO updateCartItem(@PathVariable Long bookId, @RequestParam int quantity, Principal principal) {

        User user = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        return cartService.updateCartItemQuantity(user, bookId, quantity);

    }

    @DeleteMapping("/my-cart/{bookId}")
    public ResponseEntity<?> removeItem(@PathVariable Long bookId,Principal principal) {

        User user = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        cartService.removeItemFromCart(user, bookId);

        return ResponseEntity.ok("Item removed from the cart");
    }

}