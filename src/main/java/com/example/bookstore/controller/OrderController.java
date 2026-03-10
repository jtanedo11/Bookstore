package com.example.bookstore.controller;

import com.example.bookstore.dto.OrderResponseDTO;
import com.example.bookstore.entity.Order;
import com.example.bookstore.entity.User;
import com.example.bookstore.repository.OrderRepository;
import com.example.bookstore.repository.UserRepository;
import com.example.bookstore.service.OrderService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/order")
public class OrderController {

    private final OrderService orderService;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public OrderController(OrderService orderService, UserRepository userRepository, OrderRepository orderRepository){
        this.orderService = orderService;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    @GetMapping("/my-orders")
    public List<OrderResponseDTO> getOrdersForUser(Principal principal) {
        // Get logged-in user
        User user = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Fetch orders for this user, most recent first
        List<Order> orders = orderRepository.findByUserOrderByOrderDateDesc(user);

        // Convert each order to DTO
        return orders.stream().map(order -> {
            List<OrderResponseDTO.OrderItemDTO> items = order.getOrder_items().stream()
                    .map(oi -> new OrderResponseDTO.OrderItemDTO(
                            oi.getBook().getId(),
                            oi.getBook().getTitle(),
                            oi.getQuantity(),
                            oi.getPrice()
                    ))
                    .toList();

            return new OrderResponseDTO(order.getId(), items, order.getTotalPrice(), order.getOrderDate());
        }).toList();
    }

    @PostMapping("/checkout")
    public OrderResponseDTO checkout(Principal principal) {
        // Get logged-in user
        User user = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Convert cart into order
        Order order = orderService.checkoutCart(user);

        // Convert OrderItems into DTOs
        List<OrderResponseDTO.OrderItemDTO> items = order.getOrder_items().stream()
                .map(oi -> new OrderResponseDTO.OrderItemDTO(
                        oi.getBook().getId(),
                        oi.getBook().getTitle(),
                        oi.getQuantity(),
                        oi.getPrice()
                ))
                .toList();

        // Return DTO
        return new OrderResponseDTO(order.getId(), items, order.getTotalPrice(), order.getOrderDate());
    }

}
