package com.example.bookstore.controller;

import com.example.bookstore.entity.User;
import com.example.bookstore.service.AuthService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // --- Register ---
    @PostMapping("/register")
    public User register(@RequestBody User user) {
        return authService.registerUser(user);
    }
}
