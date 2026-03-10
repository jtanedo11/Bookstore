package com.example.bookstore.service;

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
class OrderServiceTest {

    @Mock private CartRepository cartRepository;
    @Mock private OrderRepository orderRepository;
    @Mock private CartItemsRepository cartItemsRepository;

    @InjectMocks
    private OrderService orderService;

    private User user;
    private Book book1;
    private Book book2;
    private Cart cart;
    private CartItems cartItem1;
    private CartItems cartItem2;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setUsername("testUser");

        book1 = new Book();
        book1.setId(1L);
        book1.setTitle("Book One");
        book1.setPrice(99.99);

        book2 = new Book();
        book2.setId(2L);
        book2.setTitle("Book Two");
        book2.setPrice(49.99);

        cart = new Cart();
        cart.setId(1L);
        cart.setUser(user);
        cart.setTotalPrice(0.0);
        cart.setCartItems(new ArrayList<>());

        cartItem1 = new CartItems();
        cartItem1.setBook(book1);
        cartItem1.setCart(cart);
        cartItem1.setQuantity(2);

        cartItem2 = new CartItems();
        cartItem2.setBook(book2);
        cartItem2.setCart(cart);
        cartItem2.setQuantity(1);
    }

    // ─── checkoutCart ─────────────────────────────────────────────────────────────

    @Test
    void checkoutCart_ValidCart_CreatesOrder() {
        cart.getCartItems().add(cartItem1);

        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArgument(0));

        Order order = orderService.checkoutCart(user);

        assertNotNull(order);
        assertEquals(1, order.getOrder_items().size());
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void checkoutCart_ValidCart_CalculatesTotalPriceCorrectly() {
        cart.getCartItems().add(cartItem1); // 2 x 99.99 = 199.98
        cart.getCartItems().add(cartItem2); // 1 x 49.99 = 49.99

        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArgument(0));

        Order order = orderService.checkoutCart(user);

        assertEquals(249.97, order.getTotalPrice(), 0.01); // 199.98 + 49.99
    }

    @Test
    void checkoutCart_ValidCart_MapsCartItemsToOrderItems() {
        cart.getCartItems().add(cartItem1);
        cart.getCartItems().add(cartItem2);

        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArgument(0));

        Order order = orderService.checkoutCart(user);

        assertEquals(2, order.getOrder_items().size());
        assertEquals("Book One", order.getOrder_items().get(0).getBook().getTitle());
        assertEquals("Book Two", order.getOrder_items().get(1).getBook().getTitle());
        assertEquals(2, order.getOrder_items().get(0).getQuantity());
        assertEquals(1, order.getOrder_items().get(1).getQuantity());
    }

    @Test
    void checkoutCart_ValidCart_ClearsCartAfterCheckout() {
        cart.getCartItems().add(cartItem1);

        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArgument(0));

        orderService.checkoutCart(user);

        // Cart items should be deleted
        verify(cartItemsRepository, times(1)).delete(cartItem1);

        // Cart total should be reset to 0
        assertEquals(0.0, cart.getTotalPrice());

        // Cart items list should be empty
        assertTrue(cart.getCartItems().isEmpty());

        // Cart should be saved with empty state
        verify(cartRepository, times(1)).save(cart);
    }

    @Test
    void checkoutCart_ValidCart_SetsCorrectPricePerOrderItem() {
        cart.getCartItems().add(cartItem1);

        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArgument(0));

        Order order = orderService.checkoutCart(user);

        // Price per item should match book price
        assertEquals(99.99, order.getOrder_items().get(0).getPrice(), 0.01);
    }

    @Test
    void checkoutCart_CartNotFound_ThrowsException() {
        when(cartRepository.findByUser(user)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                orderService.checkoutCart(user)
        );

        assertEquals("Cart is empty", ex.getMessage());
    }

    @Test
    void checkoutCart_EmptyCart_ThrowsException() {
        // Cart exists but has no items
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                orderService.checkoutCart(user)
        );

        assertEquals("Cart is empty", ex.getMessage());
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void checkoutCart_ValidCart_SetsUserOnOrder() {
        cart.getCartItems().add(cartItem1);

        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArgument(0));

        Order order = orderService.checkoutCart(user);

        assertEquals(user, order.getUser());
    }
}