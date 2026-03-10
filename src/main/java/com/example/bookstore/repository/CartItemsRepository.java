package com.example.bookstore.repository;

import com.example.bookstore.entity.CartItems;
import com.example.bookstore.entity.Cart;
import com.example.bookstore.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartItemsRepository extends JpaRepository<CartItems, Long> {

    Optional<CartItems> findByCartAndBook(Cart cart, Book book);

    List<CartItems> findByCart(Cart cart);
}