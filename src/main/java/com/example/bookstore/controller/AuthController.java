package com.example.bookstore.controller;

import com.example.bookstore.entity.User;
import com.example.bookstore.service.AuthService;
import com.example.bookstore.service.UserService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    public AuthController(AuthService authService, UserService userService) {
        this.userService = userService;
        this.authService = authService;
    }

    @PostMapping("/login")
    public User login(@RequestBody User user){
        return authService.loginUser(user);
    }

    @PostMapping("/register")
    public User register(@RequestBody User user){
        return userService.registerUser(user);
    }
}
