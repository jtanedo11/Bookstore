package com.example.bookstore.controller;

import com.example.bookstore.dto.LoginResponseDTO;
import com.example.bookstore.dto.LoginRequestDTO;
import com.example.bookstore.dto.RegisterResponseDTO;
import com.example.bookstore.dto.RegisterRequestDTO;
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
    public LoginResponseDTO login(@RequestBody LoginRequestDTO request){
        return authService.loginUser(request);
    }

    @PostMapping("/register")
    public RegisterResponseDTO register(@RequestBody RegisterRequestDTO request){
        return userService.registerUser(request);
    }
}
