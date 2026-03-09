package com.example.bookstore.controller;


import com.example.bookstore.dto.CartRequestDTO;
import com.example.bookstore.dto.CartResponseDTO;
import com.example.bookstore.entity.Cart;
import com.example.bookstore.entity.CartItems;
import com.example.bookstore.entity.User;
import com.example.bookstore.repository.UserRepository;
import com.example.bookstore.service.CartService;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;
    private final UserRepository userRepository;

    public CartController(CartService cartService, UserRepository userRepository) {
        this.cartService = cartService;
        this.userRepository = userRepository;
    }

    @PostMapping("/add")
    public CartResponseDTO.CartItemDTO addToCart(
            @RequestBody CartRequestDTO request,
            Principal principal
    ) {
        String username = principal.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        CartItems cartItem = cartService.addToCart(user.getId(), request.getBookId(), request.getQuantity());

        return new CartResponseDTO.CartItemDTO(
                cartItem.getBook().getId(),
                cartItem.getBook().getTitle(),
                cartItem.getQuantity()
        );
    }
}