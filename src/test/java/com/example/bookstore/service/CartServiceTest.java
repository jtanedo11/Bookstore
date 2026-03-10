package com.example.bookstore.service;

import com.example.bookstore.dto.CartResponseDTO;
import com.example.bookstore.entity.*;
import com.example.bookstore.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock private CartRepository cartRepository;
    @Mock private CartItemsRepository cartItemsRepository;
    @Mock private BookRepository bookRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private CartService cartService;

    private User user;
    private Book book;
    private Cart cart;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setUsername("testUser");

        book = new Book();
        book.setId(1L);
        book.setTitle("Test Book");
        book.setIsbn("1234567890");
        book.setPrice(99.99);

        cart = new Cart();
        cart.setId(1L);
        cart.setUser(user);
        cart.setTotalPrice(0.0);
        cart.setCartItems(new ArrayList<>());
    }

    // ─── addToCart ───────────────────────────────────────────────────────────────

    @Test
    void addToCart_NewItem_CreatesCartItemAndReturnsDTO() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(cartItemsRepository.findByCartAndBook(cart, book)).thenReturn(Optional.empty());
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);

        CartResponseDTO result = cartService.addToCart(1L, 1L, 2);

        assertNotNull(result);
        assertEquals(1, result.getItems().size());
        assertEquals("Test Book", result.getItems().get(0).getBookTitle());
        assertEquals(2, result.getItems().get(0).getQuantity());
        verify(cartRepository, times(1)).save(any(Cart.class));
    }

    @Test
    void addToCart_ExistingItem_IncreasesQuantity() {
        CartItems existingItem = new CartItems();
        existingItem.setBook(book);
        existingItem.setCart(cart);
        existingItem.setQuantity(1);
        cart.getCartItems().add(existingItem);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(cartItemsRepository.findByCartAndBook(cart, book)).thenReturn(Optional.of(existingItem));
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);

        CartResponseDTO result = cartService.addToCart(1L, 1L, 2);

        assertEquals(3, result.getItems().get(0).getQuantity()); // 1 existing + 2 added
        verify(cartItemsRepository, times(1)).save(existingItem);
    }

    @Test
    void addToCart_NoExistingCart_CreatesNewCart() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(cartRepository.findByUser(user)).thenReturn(Optional.empty());
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);
        when(cartItemsRepository.findByCartAndBook(any(), any())).thenReturn(Optional.empty());

        CartResponseDTO result = cartService.addToCart(1L, 1L, 1);

        assertNotNull(result);
        verify(cartRepository, atLeast(1)).save(any(Cart.class));
    }

    @Test
    void addToCart_CalculatesTotalPriceCorrectly() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(cartItemsRepository.findByCartAndBook(cart, book)).thenReturn(Optional.empty());
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);

        CartResponseDTO result = cartService.addToCart(1L, 1L, 3);

        // 3 x 99.99 = 299.97
        assertEquals(299.97, result.getTotalPrice(), 0.01);
    }

    // ─── updateCartItemQuantity ───────────────────────────────────────────────────

    @Test
    void updateCartItemQuantity_ValidQuantity_UpdatesItem() {
        CartItems cartItem = new CartItems();
        cartItem.setBook(book);
        cartItem.setCart(cart);
        cartItem.setQuantity(2);
        cart.getCartItems().add(cartItem);

        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(cartItemsRepository.findByCartAndBook(cart, book)).thenReturn(Optional.of(cartItem));
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);

        CartResponseDTO result = cartService.updateCartItemQuantity(user, 1L, 5);

        assertEquals(5, result.getItems().get(0).getQuantity());
        verify(cartItemsRepository, times(1)).save(cartItem);
    }

    @Test
    void updateCartItemQuantity_ZeroQuantity_RemovesItem() {
        CartItems cartItem = new CartItems();
        cartItem.setBook(book);
        cartItem.setCart(cart);
        cartItem.setQuantity(2);
        cart.getCartItems().add(cartItem);

        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(cartItemsRepository.findByCartAndBook(cart, book)).thenReturn(Optional.of(cartItem));
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);

        CartResponseDTO result = cartService.updateCartItemQuantity(user, 1L, 0);

        verify(cartItemsRepository, times(1)).delete(cartItem);
        assertTrue(result.getItems().isEmpty());
    }

    @Test
    void updateCartItemQuantity_CartNotFound_ThrowsException() {
        when(cartRepository.findByUser(user)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                cartService.updateCartItemQuantity(user, 1L, 2)
        );
    }

    // ─── removeItemFromCart ───────────────────────────────────────────────────────

    @Test
    void removeItemFromCart_ExistingItem_RemovesSuccessfully() {
        CartItems cartItem = new CartItems();
        cartItem.setBook(book);
        cartItem.setCart(cart);
        cartItem.setQuantity(1);
        cart.getCartItems().add(cartItem);

        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(cartItemsRepository.findByCartAndBook(cart, book)).thenReturn(Optional.of(cartItem));

        cartService.removeItemFromCart(user, 1L);

        verify(cartItemsRepository, times(1)).delete(cartItem);
    }

    @Test
    void removeItemFromCart_ItemNotInCart_ThrowsException() {
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(cartItemsRepository.findByCartAndBook(cart, book)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                cartService.removeItemFromCart(user, 1L)
        );
    }
}