package com.stayswift.stayswift_backend.controller;

import com.stayswift.stayswift_backend.dto.RegisterRequest;
import com.stayswift.stayswift_backend.dto.UserResponse;
import com.stayswift.stayswift_backend.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.stayswift.stayswift_backend.dto.LoginRequest;
import com.stayswift.stayswift_backend.dto.LoginResponse;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}